/*
 * Copyright The OpenZipkin Authors
 * SPDX-License-Identifier:======= Apache-2.0
 */
package zipkin2.storage.dm;

import org.jetbrains.annotations.NotNull;
import org.jooq.*;
import org.jooq.conf.RenderNameCase;
import org.jooq.conf.RenderNameStyle;
import org.jooq.conf.RenderQuotedNames;
import org.jooq.conf.Settings;
import org.jooq.impl.DSL;
import org.jooq.impl.DefaultConfiguration;
import org.jooq.impl.DefaultExecuteListener;
import zipkin2.internal.Nullable;

import java.sql.Connection;

final class DSLContexts {
  private final Settings settings;
  private final ExecuteListenerProvider listenerProvider;

  DSLContexts(Settings settings, @Nullable ExecuteListenerProvider listenerProvider) {
    this.settings = settings;
    this.listenerProvider = listenerProvider;
  }

  DSLContext get(Connection conn) {
    return DSL.using(
        new DefaultConfiguration()
            .set(conn)
            .set(SQLDialect.POSTGRES)
            .set(new Settings()
              .withRenderNameStyle(RenderNameStyle.QUOTED)
              .withRenderQuotedNames(RenderQuotedNames.ALWAYS)
              .withRenderSchema(false)
              .withRenderNameCase(RenderNameCase.AS_IS)
            )
            .set(listenerProvider)
    );}
}
