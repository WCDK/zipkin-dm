/*
 * Copyright The OpenZipkin Authors
 * SPDX-License-Identifier: Apache-2.0
 */
//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package org.jooq;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;
import org.jetbrains.annotations.NotNull;

public enum SQLDialectCategory {
  OTHER,
  MYSQL,
  DM,
  POSTGRES;

  private EnumSet<SQLDialect> dialects;
  private EnumSet<SQLDialect> families;

  public final @NotNull Set<SQLDialect> dialects() {
    if (this.dialects == null) {
      this.dialects = this.filter(SQLDialect.values());
    }

    return Collections.unmodifiableSet(this.dialects);
  }

  public final @NotNull Set<SQLDialect> families() {
    if (this.families == null) {
      this.families = this.filter(SQLDialect.families());
    }

    return Collections.unmodifiableSet(this.families);
  }

  private final EnumSet<SQLDialect> filter(SQLDialect[] values) {
    EnumSet<SQLDialect> set = EnumSet.noneOf(SQLDialect.class);

    for(SQLDialect family : values) {
      if (family.category() == this) {
        set.add(family);
      }
    }

    return set;
  }
}
