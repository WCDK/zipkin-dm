package zipkin2.storage.dm;

import org.jetbrains.annotations.NotNull;
import org.jooq.*;
import org.jooq.impl.DSL;
import org.jooq.impl.SQLDataType;

import java.io.UnsupportedEncodingException;
import java.sql.SQLException;
import java.util.HexFormat;


public class DMBlob<T> implements Binding<byte[], byte[]> {
  @NotNull
  @Override
  public Converter<byte[], byte[]> converter() {
    return Converters.identity(byte[].class);
  }

  @Override
  public void sql(BindingSQLContext<byte[]> bindingGetSQLInputContext) {
    byte[] value = bindingGetSQLInputContext.value();
//    bindingGetSQLInputContext.
    HexFormat hexFormat = HexFormat.of();
//    bindingGetSQLInputContext.render().visit(DSL.val("to_blob("+hexFormat.formatHex(value)+")"));
    bindingGetSQLInputContext.render().visit(DSL.function("to_blob",String.class,DSL.val(hexFormat.formatHex(value))));
//    bindingGetSQLInputContext.render().visit(DSL.val(value, SQLDataType.BLOB));
  }

  @Override
  public void register(BindingRegisterContext<byte[]> bindingRegisterContext) throws SQLException {
    bindingRegisterContext.statement().registerOutParameter(bindingRegisterContext.index(), -2);
  }

  @Override
  public void set(BindingSetStatementContext<byte[]> bindingSetStatementContext) throws SQLException {
    bindingSetStatementContext.statement().setBytes(bindingSetStatementContext.index(), (byte[])bindingSetStatementContext.value());
  }

  @Override
  public void set(BindingSetSQLOutputContext<byte[]> bindingSetSQLOutputContext) throws SQLException {
    bindingSetSQLOutputContext.output().writeBytes((byte[])bindingSetSQLOutputContext.value());
  }

  @Override
  public void get(BindingGetResultSetContext<byte[]> bindingGetResultSetContext) throws SQLException {
    bindingGetResultSetContext.value(bindingGetResultSetContext.resultSet().getBytes(bindingGetResultSetContext.index()));
  }

  @Override
  public void get(BindingGetStatementContext<byte[]> bindingGetStatementContext) throws SQLException {
    bindingGetStatementContext.value(bindingGetStatementContext.statement().getBytes(bindingGetStatementContext.index()));
  }

  @Override
  public void get(BindingGetSQLInputContext<byte[]> bindingGetSQLInputContext) throws SQLException {
    bindingGetSQLInputContext.value(bindingGetSQLInputContext.input().readBytes());
  }


}
