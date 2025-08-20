//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package org.jooq.impl;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.OffsetTime;
import java.time.Year;
import java.util.UUID;
import org.jooq.Configuration;
import org.jooq.DataType;
import org.jooq.Geography;
import org.jooq.Geometry;
import org.jooq.JSON;
import org.jooq.JSONB;
import org.jooq.Record;
import org.jooq.Result;
import org.jooq.RowId;
import org.jooq.SQLDialect;
import org.jooq.XML;
import org.jooq.types.DayToSecond;
import org.jooq.types.UByte;
import org.jooq.types.UInteger;
import org.jooq.types.ULong;
import org.jooq.types.UShort;
import org.jooq.types.YearToMonth;
import org.jooq.types.YearToSecond;
import zipkin2.storage.dm.DMBlob;

public final class SQLDataType {
  public static final DataType<String> VARCHAR = new BuiltInDataType(String.class, "varchar(l)");
  public static final DataType<String> CHAR = new BuiltInDataType(String.class, "char(l)");
  public static final DataType<String> LONGVARCHAR = new BuiltInDataType(String.class, "longvarchar(l)");
  public static final DataType<String> CLOB = new BuiltInDataType(String.class, "clob");
  public static final DataType<String> NVARCHAR = new BuiltInDataType(String.class, "nvarchar(l)");
  public static final DataType<String> NCHAR = new BuiltInDataType(String.class, "nchar(l)");
  public static final DataType<String> LONGNVARCHAR = new BuiltInDataType(String.class, "longnvarchar(l)");
  public static final DataType<String> NCLOB = new BuiltInDataType(String.class, "nclob");
  public static final DataType<Boolean> BOOLEAN = new BuiltInDataType(Boolean.class, "boolean");
  public static final DataType<Boolean> BIT = new BuiltInDataType(Boolean.class, "bit");
  public static final DataType<Byte> TINYINT = new BuiltInDataType(Byte.class, "tinyint");
  public static final DataType<Short> SMALLINT = new BuiltInDataType(Short.class, "smallint");
  public static final DataType<Integer> INTEGER = new BuiltInDataType(Integer.class, "integer");
  public static final DataType<Long> BIGINT = new BuiltInDataType(Long.class, "bigint");
  public static final DataType<BigInteger> DECIMAL_INTEGER = new BuiltInDataType(BigInteger.class, "decimal_integer");
  public static final DataType<UByte> TINYINTUNSIGNED = new BuiltInDataType(UByte.class, "tinyint unsigned");
  public static final DataType<UShort> SMALLINTUNSIGNED = new BuiltInDataType(UShort.class, "smallint unsigned");
  public static final DataType<UInteger> INTEGERUNSIGNED = new BuiltInDataType(UInteger.class, "integer unsigned");
  public static final DataType<ULong> BIGINTUNSIGNED = new BuiltInDataType(ULong.class, "bigint unsigned");
  public static final DataType<Double> DOUBLE = new BuiltInDataType(Double.class, "double");
  public static final DataType<Double> FLOAT = new BuiltInDataType(Double.class, "float");
  public static final DataType<Float> REAL = new BuiltInDataType(Float.class, "real");
  public static final DataType<BigDecimal> NUMERIC = new BuiltInDataType(BigDecimal.class, "numeric(p, s)");
  public static final DataType<BigDecimal> DECIMAL = new BuiltInDataType(BigDecimal.class, "decimal(p, s)");
  public static final DataType<Date> DATE = new BuiltInDataType(Date.class, "date");
  public static final DataType<Timestamp> TIMESTAMP = new BuiltInDataType(Timestamp.class, "timestamp(p)");
  public static final DataType<Time> TIME = new BuiltInDataType(Time.class, "time(p)");
  public static final DataType<YearToSecond> INTERVAL = new BuiltInDataType(YearToSecond.class, "interval");
  public static final DataType<YearToMonth> INTERVALYEARTOMONTH = new BuiltInDataType(YearToMonth.class, "interval year to month");
  public static final DataType<DayToSecond> INTERVALDAYTOSECOND = new BuiltInDataType(DayToSecond.class, "interval day to second");
  public static final DataType<LocalDate> LOCALDATE = new BuiltInDataType(LocalDate.class, "date");
  public static final DataType<LocalTime> LOCALTIME = new BuiltInDataType(LocalTime.class, "time(p)");
  public static final DataType<LocalDateTime> LOCALDATETIME = new BuiltInDataType(LocalDateTime.class, "timestamp(p)");
  public static final DataType<OffsetTime> OFFSETTIME = new BuiltInDataType(OffsetTime.class, "time(p) with time zone");
  public static final DataType<OffsetDateTime> OFFSETDATETIME = new BuiltInDataType(OffsetDateTime.class, "timestamp(p) with time zone");
  public static final DataType<OffsetTime> TIMEWITHTIMEZONE;
  public static final DataType<OffsetDateTime> TIMESTAMPWITHTIMEZONE;
  public static final DataType<Instant> INSTANT;
  public static final DataType<Year> YEAR;
  public static final DataType<byte[]> BINARY;
  public static final DataType<byte[]> VARBINARY;
  public static final DataType<byte[]> LONGVARBINARY;
  public static final DataType<byte[]> BLOB;
  public static final DataType<String> DMBLOB;
  public static final DataType<Object> OTHER;
  public static final DataType<RowId> ROWID;
  public static final DataType<Record> RECORD;
  public static final DataType<Result<Record>> RESULT;
  public static final DataType<UUID> UUID;
  public static final DataType<JSON> JSON;
  public static final DataType<JSONB> JSONB;
  public static final DataType<XML> XML;
  public static final DataType<Geography> GEOGRAPHY;
  public static final DataType<Geometry> GEOMETRY;

  public static final DataType<String> VARCHAR(int length) {
    return VARCHAR.length(length);
  }

  public static final DataType<String> CHAR(int length) {
    return CHAR.length(length);
  }

  public static final DataType<String> LONGVARCHAR(int length) {
    return LONGVARCHAR.length(length);
  }

  public static final DataType<String> CLOB(int length) {
    return CLOB.length(length);
  }

  public static final DataType<String> NVARCHAR(int length) {
    return NVARCHAR.length(length);
  }

  public static final DataType<String> NCHAR(int length) {
    return NCHAR.length(length);
  }

  public static final DataType<String> LONGNVARCHAR(int length) {
    return LONGNVARCHAR.length(length);
  }

  public static final DataType<String> NCLOB(int length) {
    return NCLOB.length(length);
  }

  public static final DataType<BigInteger> DECIMAL_INTEGER(int precision) {
    return DECIMAL_INTEGER.precision(precision, 0);
  }

  public static final DataType<BigDecimal> NUMERIC(int precision) {
    return NUMERIC.precision(precision, 0);
  }

  public static final DataType<BigDecimal> NUMERIC(int precision, int scale) {
    return NUMERIC.precision(precision, scale);
  }

  public static final DataType<BigDecimal> DECIMAL(int precision) {
    return DECIMAL.precision(precision, 0);
  }

  public static final DataType<BigDecimal> DECIMAL(int precision, int scale) {
    return DECIMAL.precision(precision, scale);
  }

  public static final DataType<Timestamp> TIMESTAMP(int precision) {
    return TIMESTAMP.precision(precision);
  }

  public static final DataType<Time> TIME(int precision) {
    return TIME.precision(precision);
  }

  public static final DataType<LocalTime> LOCALTIME(int precision) {
    return LOCALTIME.precision(precision);
  }

  public static final DataType<LocalDateTime> LOCALDATETIME(int precision) {
    return LOCALDATETIME.precision(precision);
  }

  public static final DataType<OffsetTime> OFFSETTIME(int precision) {
    return OFFSETTIME.precision(precision);
  }

  public static final DataType<OffsetDateTime> OFFSETDATETIME(int precision) {
    return OFFSETDATETIME.precision(precision);
  }

  public static final DataType<OffsetTime> TIMEWITHTIMEZONE(int precision) {
    return TIMEWITHTIMEZONE.precision(precision);
  }

  public static final DataType<OffsetDateTime> TIMESTAMPWITHTIMEZONE(int precision) {
    return TIMESTAMPWITHTIMEZONE.precision(precision);
  }

  public static final DataType<Instant> INSTANT(int precision) {
    return INSTANT.precision(precision);
  }

  public static final DataType<byte[]> BINARY(int length) {
    return BINARY.length(length);
  }

  public static final DataType<byte[]> VARBINARY(int length) {
    return VARBINARY.length(length);
  }

  public static final DataType<byte[]> LONGVARBINARY(int length) {
    return LONGVARBINARY.length(length);
  }

  public static final DataType<byte[]> BLOB(int length) {
    return BLOB.length(length);
  }
  public static final DataType<String> DMBLOB(int length) {
    return DMBLOB.length(length);
  }

  private static final void initJSR310Types(SQLDialect family) {
    Configuration configuration = new DefaultConfiguration(family);
    new BuiltInDataType(family, LOCALDATE, DATE.getTypeName(configuration), DATE.getCastTypeName(configuration));
    new BuiltInDataType(family, LOCALTIME, TIME.getTypeName(configuration), TIME.getCastTypeName(configuration));
    new BuiltInDataType(family, LOCALDATETIME, TIMESTAMP.getTypeName(configuration), TIMESTAMP.getCastTypeName(configuration));
  }

  private SQLDataType() {
  }

  static {
    TIMEWITHTIMEZONE = OFFSETTIME;
    TIMESTAMPWITHTIMEZONE = OFFSETDATETIME;
    INSTANT = new BuiltInDataType(Instant.class, "instant");
    YEAR = new BuiltInDataType(Year.class, "year");
    BINARY = new BuiltInDataType(byte[].class, "binary(l)");
    VARBINARY = new BuiltInDataType(byte[].class, "varbinary(l)");
    LONGVARBINARY = new BuiltInDataType(byte[].class, "longvarbinary(l)");
    BLOB = new BuiltInDataType(byte[].class, "blob");
    DMBLOB = SQLDataType.BINARY.asConvertedDataType(new DMBlob());
    OTHER = new BuiltInDataType(Object.class, "other");
    ROWID = new BuiltInDataType(RowId.class, "rowid");
    RECORD = new BuiltInDataType(Record.class, "record");
    RESULT = new BuiltInDataType(Result.class, "result");
    UUID = new BuiltInDataType(UUID.class, "uuid");
    JSON = new BuiltInDataType(JSON.class, "json");
    JSONB = new BuiltInDataType(JSONB.class, "jsonb");
    XML = new BuiltInDataType(XML.class, "xml");
    GEOGRAPHY = new BuiltInDataType(Geography.class, "geography");
    GEOMETRY = new BuiltInDataType(Geometry.class, "geometry");


  }
}
