package com.stepflow.planner.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;

/**
 * 数据源配置类
 * 
 * 使用 DataDirConfig 中解析的路径配置 SQLite 数据源
 * 确保无论从哪个目录启动应用，都使用同一个数据库
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class DataSourceConfig {
    
    private final DataDirConfig dataDirConfig;
    
    /**
     * 配置 SQLite 数据源
     * 使用 DataDirConfig 解析的可靠路径
     */
    @Bean
    @Primary
    public DataSource dataSource() {
        String jdbcUrl = dataDirConfig.getJdbcUrl();
        
        log.info("配置数据源，JDBC URL: {}", jdbcUrl);
        
        return DataSourceBuilder.create()
                .driverClassName("org.sqlite.JDBC")
                .url(jdbcUrl)
                .build();
    }
}