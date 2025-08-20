/*
 * Copyright The OpenZipkin Authors
 * SPDX-License-Identifier: Apache-2.0
 */
package zipkin2.server.internal.dameng;

import org.jooq.ExecuteListenerProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import zipkin2.storage.StorageComponent;
//import zipkin2.storage.dm.DmStorage;
import zipkin2.storage.dm.DmStorage;
//import zipkin2.storage.mysql.v1.MySQLStorage;

import javax.sql.DataSource;
import java.util.List;
import java.util.concurrent.Executor;

@ConditionalOnProperty(name = "zipkin.storage.type", havingValue = "dm")
@EnableConfigurationProperties(ZipkinDmStorageProperties.class)
@ConditionalOnClass(DmStorage.class)
@ConditionalOnMissingBean(StorageComponent.class)
@Import(ZipkinSelfTracingDmStorageConfiguration.class)
public class ZipkinDmStorageConfiguration {
  @Autowired(required = false)
  ZipkinDmStorageProperties dm;
  @Autowired(required = false)
  ExecuteListenerProvider dmListener;

  @Bean
  @ConditionalOnMissingBean
  Executor dmExecutor() {
    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
    executor.setThreadNamePrefix("ZipkinDmStorage-");
    executor.initialize();
    return executor;
  }

  @Bean
  @ConditionalOnMissingBean
  DataSource dataSource() {
    return dm.toDataSource();
  }

  @Bean
  StorageComponent storage(
    Executor dmExecutor,
    DataSource dataSource,
    @Value("${zipkin.storage.strict-trace-id:true}") boolean strictTraceId,
    @Value("${zipkin.storage.search-enabled:true}") boolean searchEnabled,
    @Value("${zipkin.storage.autocomplete-keys:}") List<String> autocompleteKeys) {
    return DmStorage.newBuilder()
      .strictTraceId(strictTraceId)
      .searchEnabled(searchEnabled)
      .autocompleteKeys(autocompleteKeys)
      .executor(dmExecutor)
      .datasource(dataSource)
      .listenerProvider(dmListener)
      .build();
  }
}
