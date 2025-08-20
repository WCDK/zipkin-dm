/*
 * Copyright The OpenZipkin Authors
 * SPDX-License-Identifier: Apache-2.0
 */
//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package org.jooq;

import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;
import java.util.regex.Pattern;

import jdk.jfr.Experimental;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
//import org.jetbrains.annotations.ApiStatus.Experimental;

public enum SQLDialect {
  DEFAULT("", false, false),
  /** @deprecated */
  @Deprecated(
    forRemoval = true,
    since = "3.13"
  )
  CUBRID("CUBRID", false, true, SQLDialectCategory.MYSQL),
  DERBY("Derby", false, true),
  @Experimental
  DUCKDB("DuckDB", false, true),
  FIREBIRD("Firebird", false, true, new RequiredVersion(4, (Integer)null, (Integer)null)),
  H2("H2", false, true, new RequiredVersion(2, 2, 220)),
  HSQLDB("HSQLDB", false, true),
  /** @deprecated */
  @Deprecated(
    forRemoval = true,
    since = "3.16"
  )
  IGNITE("Ignite", false, true),
  MARIADB("MariaDB", false, true, new RequiredVersion(10, 7, (Integer)null), SQLDialectCategory.MYSQL),
  MYSQL("MySQL", false, true, new RequiredVersion(8, 0, 31), SQLDialectCategory.MYSQL),
  DM("DM", false, true, new RequiredVersion(15, (Integer)null, (Integer)null), SQLDialectCategory.DM),
  POSTGRES("Postgres", false, true, new RequiredVersion(15, (Integer)null, (Integer)null), SQLDialectCategory.POSTGRES),
  SQLITE("SQLite", false, true, new RequiredVersion(3, 40, (Integer)null)),
  TRINO("Trino", false, true),
  YUGABYTEDB("YugabyteDB", false, true, new RequiredVersion(2, 9, (Integer)null), SQLDialectCategory.POSTGRES);

  private static final SQLDialect[] FAMILIES;
  private final String name;
  private final boolean commercial;
  private final boolean supported;
  private final RequiredVersion requiredVersion;
  private final SQLDialect family;
  private final SQLDialectCategory category;
  private SQLDialect predecessor;
  private transient EnumSet<SQLDialect> predecessors;
  private final ThirdParty thirdParty;
  private static final Pattern P_PATCH_VERSION_MYSQL;

  public static final @NotNull SQLDialect[] families() {
    return (SQLDialect[])FAMILIES.clone();
  }

  public static final @NotNull Set<SQLDialect> predecessors(SQLDialect... dialects) {
    EnumSet<SQLDialect> result = EnumSet.noneOf(SQLDialect.class);

    for(SQLDialect dialect : dialects) {
      result.addAll(dialect.predecessors());
    }

    return result;
  }

  public static final @NotNull Set<SQLDialect> supportedUntil(SQLDialect dialect) {
    return predecessors(dialect);
  }

  public static final @NotNull Set<SQLDialect> supportedUntil(SQLDialect... dialects) {
    return predecessors(dialects);
  }

  public static final @NotNull Set<SQLDialect> supportedBy(SQLDialect dialect) {
    EnumSet<SQLDialect> result = EnumSet.noneOf(SQLDialect.class);
    addSupportedBy(dialect, result);
    return result;
  }

  public static final @NotNull Set<SQLDialect> supportedBy(SQLDialect... dialects) {
    EnumSet<SQLDialect> result = EnumSet.noneOf(SQLDialect.class);

    for(SQLDialect dialect : dialects) {
      addSupportedBy(dialect, result);
    }

    return result;
  }

  private static final void addSupportedBy(SQLDialect dialect, EnumSet<SQLDialect> supported) {
    supported.add(dialect);
    if (dialect.isFamily()) {
      supported.addAll(dialect.predecessors());
    } else {
      for(SQLDialect candidate = dialect.family(); candidate != dialect; candidate = candidate.predecessor()) {
        supported.add(candidate);
      }
    }

  }

  private SQLDialect(String name, boolean commercial, boolean supported) {
    this(name, commercial, supported, (RequiredVersion)null);
  }

  private SQLDialect(String name, boolean commercial, boolean supported, SQLDialectCategory category) {
    this(name, commercial, supported, (RequiredVersion)null, (SQLDialectCategory)category);
  }

  private SQLDialect(String name, boolean commercial, boolean supported, RequiredVersion requiredVersion) {
    this(name, commercial, supported, requiredVersion, SQLDialectCategory.OTHER, (SQLDialect)null, (SQLDialect)null);
  }

  private SQLDialect(String name, boolean commercial, boolean supported, RequiredVersion requiredVersion, SQLDialectCategory category) {
    this(name, commercial, supported, requiredVersion, category, (SQLDialect)null, (SQLDialect)null);
  }

  private SQLDialect(String name, boolean commercial, boolean supported, RequiredVersion requiredVersion, SQLDialect family) {
    this(name, commercial, supported, requiredVersion, family, (SQLDialect)null);
  }

  private SQLDialect(String name, boolean commercial, boolean supported, RequiredVersion requiredVersion, SQLDialect family, SQLDialect predecessor) {
    this(name, commercial, supported, requiredVersion, family.category(), family, predecessor);
  }

  private SQLDialect(String name, boolean commercial, boolean supported, RequiredVersion requiredVersion, SQLDialectCategory category, SQLDialect family, SQLDialect predecessor) {
    this.name = name;
    this.commercial = commercial;
    this.supported = supported;
    this.requiredVersion = requiredVersion;
    this.family = family == null ? this : family;
    this.category = category == null ? this.family.category() : category;
    this.predecessor = predecessor == null ? this : predecessor;
    if (family != null) {
      family.predecessor = this;
    }

    this.thirdParty = new ThirdParty();
  }

  public final boolean commercial() {
    return this.commercial;
  }

  public final boolean supported() {
    return this.supported;
  }

  public final @NotNull SQLDialect family() {
    return this.family;
  }

  public final @NotNull SQLDialectCategory category() {
    return this.category;
  }

  public final boolean isFamily() {
    return this == this.family;
  }

  public final boolean isVersioned() {
    return this.requiredVersion != null;
  }

  public final @NotNull SQLDialect predecessor() {
    return this.predecessor;
  }

  public final @NotNull Set<SQLDialect> predecessors() {
    if (this.predecessors == null) {
      SQLDialect curr = this;
      EnumSet<SQLDialect> result = EnumSet.of(this);

      while(true) {
        SQLDialect pred = curr.predecessor();
        result.add(pred);
        if (curr == pred) {
          this.predecessors = result;
          break;
        }

        curr = pred;
      }
    }

    return Collections.unmodifiableSet(this.predecessors);
  }

  public final boolean precedes(SQLDialect other) {
    return this.family != other.family ? false : other.predecessors().contains(this);
  }

  public final boolean precedesStrictly(SQLDialect other) {
    return this.precedes(other) && this != other;
  }

  public final boolean supports(SQLDialect other) {
    if (this.family != other.family) {
      return false;
    } else {
      return !this.isFamily() && !other.isFamily() ? other.precedes(this) : true;
    }
  }

  /** @deprecated */
  @Deprecated(
    forRemoval = true,
    since = "3.14"
  )
  public final boolean supports(Collection<SQLDialect> other) {
    if (other.contains(this.family)) {
      return true;
    } else {
      SQLDialect candidate = this.family.predecessor();
      boolean successor = this == this.family;

      do {
        successor = successor || this == candidate;
        if (other.contains(candidate)) {
          return successor;
        }
      } while(candidate != (candidate = candidate.predecessor()));

      return false;
    }
  }

  public final boolean supportsDatabaseVersion(int majorVersion, int minorVersion, String productVersion) {
    return this.requiredVersion == null || this.requiredVersion.major == null || this.requiredVersion.major < majorVersion || this.requiredVersion.major == majorVersion && (this.requiredVersion.minor == null || this.requiredVersion.minor < minorVersion || this.requiredVersion.minor == minorVersion && (this.requiredVersion.patch == null || this.requiredVersion.patch <= this.patchVersion(productVersion)));
  }

  private final int patchVersion(String productVersion) {
    if (productVersion == null) {
      return Integer.MAX_VALUE;
    } else {
      switch (this.family().ordinal()) {
        case 5 -> {
          return Integer.parseInt(productVersion.split(" ")[0].split("\\.")[2]);
        }
        case 9 -> {
          return Integer.parseInt(P_PATCH_VERSION_MYSQL.matcher(productVersion).replaceFirst("$1"));
        }
        default -> {
          return Integer.MAX_VALUE;
        }
      }
    }
  }

  public final @NotNull String getName() {
    return this.name;
  }

  public final @NotNull String getNameLC() {
    return this.name.toLowerCase();
  }

  public final @NotNull String getNameUC() {
    return this.name.toUpperCase();
  }

  @NotNull
  public final ThirdParty thirdParty() {
    return this.thirdParty;
  }

  static {
    Set<SQLDialect> set = EnumSet.noneOf(SQLDialect.class);

    for(SQLDialect dialect : values()) {
      set.add(dialect.family());
    }

    FAMILIES = (SQLDialect[])set.toArray(new SQLDialect[0]);
    P_PATCH_VERSION_MYSQL = Pattern.compile("^\\d+\\.\\d+\\.(\\d+).*$");
  }

  public final class ThirdParty {
    public final @NotNull String driver() {
      try {
        Class<?> utils = Class.forName("org.jooq.tools.jdbc.JDBCUtils");
        return (String)utils.getMethod("driver", SQLDialect.class).invoke(utils, SQLDialect.this);
      } catch (Exception e) {
        throw new RuntimeException(e);
      }
    }

    public final @Nullable String springDbName() {
      switch (SQLDialect.this.family.ordinal()) {
        case 2:
          return "Derby";
        case 3:
        case 4:
        case 7:
        case 11:
        case 12:
        default:
          return null;
        case 5:
          return "H2";
        case 6:
          return "HSQL";
        case 8:
        case 9:
          return "MySQL";
        case 10:
        case 13:
          return "PostgreSQL";
      }
    }

    public final @Nullable String hibernateDialect() {
      switch (SQLDialect.this.family().ordinal()) {
        case 1:
          return "org.hibernate.dialect.CUBRIDDialect";
        case 2:
          return "org.hibernate.dialect.DerbyTenSevenDialect";
        case 3:
        case 7:
        case 12:
        default:
          return null;
        case 4:
          return "org.hibernate.dialect.FirebirdDialect";
        case 5:
          return "org.hibernate.dialect.H2Dialect";
        case 6:
          return "org.hibernate.dialect.HSQLDialect";
        case 8:
        case 9:
          return "org.hibernate.dialect.MySQL5Dialect";
        case 10:
          return "org.hibernate.dialect.PostgreSQL94Dialect";
        case 11:
          return null;
        case 13:
          return "org.hibernate.dialect.PostgreSQL94Dialect";
      }
    }
  }

  static record RequiredVersion(Integer major, Integer minor, Integer patch) {
  }
}
