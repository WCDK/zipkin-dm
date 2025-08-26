/*
 * Copyright The OpenZipkin Authors
 * SPDX-License-Identifier: Apache-2.0
 */
package zipkin2.storage.dm;

import org.jooq.*;
import org.jooq.Record;
import org.jooq.impl.DSL;
import zipkin2.Call;
import zipkin2.Endpoint;
import zipkin2.Span;
import zipkin2.internal.Nullable;
import zipkin2.storage.SpanConsumer;
import zipkin2.v1.V1Annotation;
import zipkin2.v1.V1BinaryAnnotation;
import zipkin2.v1.V1Span;
import zipkin2.v1.V2SpanConverter;

import javax.sql.DataSource;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static zipkin2.storage.dm.internal.generated.tables.ZipkinAnnotations.ZIPKIN_ANNOTATIONS;
import static zipkin2.storage.dm.internal.generated.tables.ZipkinSpans.ZIPKIN_SPANS;

final class DmSpanConsumer implements SpanConsumer {
  static final byte[] ONE = {1};

  final DataSourceCall.Factory dataSourceCallFactory;
  final Schema schema;
  final DataSource dataSource;
  DmSpanConsumer(DataSourceCall.Factory dataSourceCallFactory, Schema schema, DataSource dataSource) {
    this.dataSourceCallFactory = dataSourceCallFactory;
    this.schema = schema;
    this.dataSource = dataSource;
  }

  @Override
  public Call<Void> accept(List<Span> spans) {
    if (spans.isEmpty()) return Call.create(null);
    return dataSourceCallFactory.create(new BatchInsertSpans(spans, schema,dataSource));
  }

  static final class BatchInsertSpans implements Function<DSLContext, Void> {
    final List<Span> spans;
    final Schema schema;
    final DataSource dataSource;

    BatchInsertSpans(List<Span> spans, Schema schema, DataSource dataSource) {
      this.spans = spans;
      this.schema = schema;
      this.dataSource = dataSource;
    }

    @Override
    public Void apply(DSLContext create) {
      List<Query> inserts = new ArrayList<>();
      V2SpanConverter v2SpanConverter = V2SpanConverter.create();
      Map<Integer, Map<TableField<Record, ?>, Object>> upFields = new HashMap<>();
      AtomicInteger ii = new AtomicInteger(1);
      for (Span v2 : spans) {
        Endpoint ep = v2.localEndpoint();
        long timestamp = v2.timestampAsLong();

        V1Span v1Span = v2SpanConverter.convert(v2);

        long traceId, spanId;
        InsertSetMoreStep<Record> insertSpan =
            create
                .insertInto(ZIPKIN_SPANS)
                .set(ZIPKIN_SPANS.TRACE_ID, traceId = v1Span.traceId())
                .set(ZIPKIN_SPANS.ID, spanId = v1Span.id())
                .set(ZIPKIN_SPANS.NAME, v1Span.name())
              .set(ZIPKIN_SPANS.REMOTE_SERVICE_NAME,v2.remoteServiceName()==null?"":v2.remoteServiceName())
                .set(ZIPKIN_SPANS.DEBUG, v1Span.debug());

        Map<TableField<Record, ?>, Object> updateFields = new LinkedHashMap<>();
        if (timestamp != 0L) {
          // tentatively we can use even a shared timestamp
          insertSpan = insertSpan.set(ZIPKIN_SPANS.START_TS, timestamp);
          // replace any tentative timestamp with the authoritative one.
          if (!Boolean.TRUE.equals(v2.shared())) updateFields.put(ZIPKIN_SPANS.START_TS, timestamp);
        }
        insertSpan = updateName(v1Span.name(), ZIPKIN_SPANS.NAME, insertSpan, updateFields);
        if (schema.hasRemoteServiceName) {
          insertSpan = updateName(v2.remoteServiceName(), ZIPKIN_SPANS.REMOTE_SERVICE_NAME, insertSpan, updateFields);
        }

        long duration = v1Span.duration();
        if (duration != 0L) {
          insertSpan = insertSpan.set(ZIPKIN_SPANS.DURATION, duration);
          updateFields.put(ZIPKIN_SPANS.DURATION, duration);
        }

        if (v1Span.parentId() != 0) {
          insertSpan = insertSpan.set(ZIPKIN_SPANS.PARENT_ID, v1Span.parentId());
          updateFields.put(ZIPKIN_SPANS.PARENT_ID, v1Span.parentId());
        }

        long traceIdHigh = schema.hasTraceIdHigh ? v1Span.traceIdHigh() : 0L;
        if (traceIdHigh != 0L) {
          insertSpan = insertSpan.set(ZIPKIN_SPANS.TRACE_ID_HIGH, traceIdHigh);
        }
        upFields.put(ii.getAndIncrement(), updateFields);
        inserts.add(
            updateFields.isEmpty()
                ? insertSpan.onDuplicateKeyIgnore()
                : insertSpan.onDuplicateKeyUpdate().set(updateFields));
        int ipv4 =  ep != null && ep.ipv4Bytes() != null ? ByteBuffer.wrap(ep.ipv4Bytes()).getInt() : 0;
        for (V1Annotation a : v1Span.annotations()) {
          InsertSetMoreStep<Record> insert =
              create
                  .insertInto(ZIPKIN_ANNOTATIONS)
                  .set(ZIPKIN_ANNOTATIONS.TRACE_ID, traceId)
                  .set(ZIPKIN_ANNOTATIONS.SPAN_ID, spanId)
                  .set(ZIPKIN_ANNOTATIONS.A_KEY, a.value())
                  .set(ZIPKIN_ANNOTATIONS.A_TYPE, -1)
                  .set(ZIPKIN_ANNOTATIONS.A_TIMESTAMP, a.timestamp());
          if (traceIdHigh != 0L) {
            insert = insert.set(ZIPKIN_ANNOTATIONS.TRACE_ID_HIGH, traceIdHigh);
          }
          insert = addEndpoint(insert, ep, ipv4);
          inserts.add(insert.onDuplicateKeyIgnore());
        }

        for (V1BinaryAnnotation ba : v1Span.binaryAnnotations()) {
          InsertSetMoreStep<Record> insert =
              create
                  .insertInto(ZIPKIN_ANNOTATIONS)
                  .set(ZIPKIN_ANNOTATIONS.TRACE_ID, traceId)
                  .set(ZIPKIN_ANNOTATIONS.SPAN_ID, spanId)
                  .set(ZIPKIN_ANNOTATIONS.A_KEY, ba.key())
                  .set(ZIPKIN_ANNOTATIONS.A_TYPE, ba.type())
                  .set(ZIPKIN_ANNOTATIONS.A_TIMESTAMP, timestamp);
          if (traceIdHigh != 0) {
            insert = insert.set(ZIPKIN_ANNOTATIONS.TRACE_ID_HIGH, traceIdHigh);
          }
          if (ba.stringValue() != null) {
//            insert = insert.set(ZIPKIN_ANNOTATIONS.A_VALUE, ba.stringValue().getBytes(UTF_8));
            insert = insert.set(ZIPKIN_ANNOTATIONS.A_VALUE, ba.stringValue());

            insert = addEndpoint(insert, ep, ipv4);
          } else { // add the address annotation
//            insert = insert.set(ZIPKIN_ANNOTATIONS.A_VALUE, ONE);
            insert = insert.set(ZIPKIN_ANNOTATIONS.A_VALUE, new String(ONE));
            Endpoint nextEp = ba.endpoint();
            insert = addEndpoint(
                insert,
                nextEp,
                nextEp.ipv4Bytes() != null ? ByteBuffer.wrap(nextEp.ipv4Bytes()).getInt() : 0);
          }
          inserts.add(insert.onDuplicateKeyIgnore());
        }
      }
      // TODO: See if DSLContext.batchMerge() can be used to avoid some of the complexity
      // https://github.com/jOOQ/jOOQ/issues/3172
      AtomicInteger i2 = new AtomicInteger(1);
      inserts.forEach(insert->{
        try {
          Class<? extends Query> aClass = insert.getClass();
          Field into = aClass.getDeclaredField("into");
          into.setAccessible(true);
          Table table = (Table)into.get(insert);
          boolean siSpan = table.getName().toLowerCase(Locale.ROOT).contains("spans");
          Field fields = aClass.getDeclaredField("fields");
          fields.setAccessible(true);
          Object o = fields.get(insert);
          org.jooq.Field[] o1 = (org.jooq.Field[]) o;
          List<org.jooq.Field> list = Arrays.asList(o1);
          String sql = insert.getSQL();
          String pattern =  "\\(\".*\"\\).*values";
          Pattern r = Pattern.compile(pattern);
          Matcher m = r.matcher(sql);
          if (m.find()) {
            String group = m.group();
//            String s = group.replace("\"", "").replaceAll("^\\(|\\)$","").replaceAll("\s*","");
            String s =  group.replace("\"", "").replaceAll("^\\(|\\).*values","").replaceAll("\s*","");
            String[] split = s.split(",");
            List<String> list1 = Arrays.asList(split);
            org.jooq.Field[] collect = new org.jooq.Field[list1.size()];
            for (int i1 = 0; i1 < list1.size(); i1++) {
              String e = list1.get(i1);
              org.jooq.Field field = list.stream().filter(f -> f.$name().last().equals(e)).findAny().orElse(null);
              collect[i1] = field;
            }
            List<Object> bindValues = insert.getBindValues();
            Map<TableField<Record, ?>, Object> updateFields =  upFields.get(i2.getAndIncrement());
            if(siSpan && updateFields != null && !updateFields.isEmpty()){

              String spanSql = " MERGE INTO zipkin_spans t \n" +
                "    USING (SELECT \n" +
                "           ? AS trace_id_high, ? AS trace_id,? AS id,\n" +
                "    ? AS name, ? AS remote_service_name,? AS parent_id,\n" +
                "      ? AS debug,? AS start_ts,? AS duration" +
                "           FROM DUAL) s\n" +
                "    ON (t.id  = s.id) \n" +
                "    WHEN MATCHED THEN UPDATE SET\n" +
                "      t.start_ts  = s.start_ts, \n" +
                "      t.name  = s.name, \n" +
                "      t.duration  = s.duration, \n" +
                "      t.parent_id  = s.parent_id  \n" +
                "    WHEN NOT MATCHED THEN INSERT\n" +
                "    VALUES (   s.trace_id_high,s.trace_id, s.id, s.name, s.remote_service_name, s.parent_id, s.debug,s.start_ts, s.duration) ";
              List<Object> values = new  ArrayList<>(bindValues);
              List<String> cols = new ArrayList<>(Arrays.asList("trace_id_high", "trace_id", "id","name","remote_service_name","parent_id","debug","start_ts", "duration"));
              List<String> collect1 = Arrays.stream(collect).map(field -> field.$name().last()).collect(Collectors.toList());

              while (spanSql.indexOf("?") > 0){
                String s1 = cols.get(0);
                cols.remove(0);
                int i = collect1.indexOf(s1);
                if(i == -1){
                  spanSql = spanSql.replaceFirst("\\?","null");
                  continue;
                }
                  Object o2 = values.get(i);
                  String rep = String.valueOf(o2);
                  if(o2 instanceof String){
                    rep = "'"+rep+"'";
                  }
                  spanSql = spanSql.replaceFirst("\\?",rep);
                }
              create.execute(spanSql);
            }else {
             try{
               i2.decrementAndGet();
               create.insertInto((Table)table).columns(collect).values(bindValues).execute();
             }catch (Exception e){
               e.printStackTrace();
             }
            }
          }
        } catch (Exception e) {
          e.printStackTrace();
        }
      });
//      create.batch(inserts).execute();

      return null;
    }
    InsertSetMoreStep<Record> addEndpoint(InsertSetMoreStep<Record> insert, Endpoint ep, int ipv4) {
      if (ep == null) return insert;
      // old code wrote empty service names
      String serviceName = ep.serviceName() != null ? ep.serviceName() : "";
      insert = insert.set(ZIPKIN_ANNOTATIONS.ENDPOINT_SERVICE_NAME, serviceName);
      if (ipv4 != 0) {
        insert = insert.set(ZIPKIN_ANNOTATIONS.ENDPOINT_IPV4, ipv4);
      }
      if (ep.ipv6Bytes() != null && schema.hasIpv6) {
        insert = insert.set(ZIPKIN_ANNOTATIONS.ENDPOINT_IPV6, ep.ipv6Bytes());
      }
      if (ep.portAsInt() != 0) {
        insert = insert.set(ZIPKIN_ANNOTATIONS.ENDPOINT_PORT, (short) ep.portAsInt());
      }
      return insert;
    }

    @Override
    public String toString() {
      return "BatchInsertSpansAndAnnotations{spans=" + spans + "}";
    }
  }

  static InsertSetMoreStep<Record> updateName(@Nullable String name, TableField<Record, String> column,
    InsertSetMoreStep<Record> insertSpan, Map<TableField<Record, ?>, Object> updateFields) {
    if (name != null && !name.equals("unknown")) {
      updateFields.put(column, name);
      return insertSpan.set(column, name);
    } else {
      // old code wrote empty span name
      return insertSpan.set(column, "");
    }
  }
}
