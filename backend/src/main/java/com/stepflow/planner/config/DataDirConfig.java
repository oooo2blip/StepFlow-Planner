package com.stepflow.planner.config;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 数据目录配置类
 * 
 * 负责：
 * 1. 解析数据目录路径
 * 2. 应用启动时自动创建数据目录
 * 3. 确保数据库路径的一致性和可靠性
 * 
 * 数据目录优先级：
 * 1. 环境变量 APP_DATA_DIR
 * 2. 配置文件 app.data.dir
 * 3. 默认值：${user.home}/.stepflow/data
 */
@Slf4j
@Getter
@Configuration
public class DataDirConfig {
    
    /**
     * 数据目录路径
     * 优先级：环境变量 APP_DATA_DIR > 配置文件 > 默认值
     */
    @Value("${app.data.dir:}")
    private String dataDir;
    
    /**
     * 用户主目录
     */
    @Value("${user.home}")
    private String userHome;
    
    /**
     * 解析后的实际数据目录路径
     */
    private Path resolvedDataDir;
    
    /**
     * 数据库文件完整路径
     */
    private String databasePath;
    
    /**
     * 初始化数据目录
     * 在应用启动时自动执行
     */
    @PostConstruct
    public void init() {
        resolveDataDir();
        createDataDir();
        logDatabaseConfig();
    }
    
    /**
     * 解析数据目录路径
     */
    private void resolveDataDir() {
        // 1. 检查环境变量
        String envDataDir = System.getenv("APP_DATA_DIR");
        
        // 2. 优先级：环境变量 > 配置文件 > 默认值
        if (envDataDir != null && !envDataDir.trim().isEmpty()) {
            resolvedDataDir = Paths.get(envDataDir).toAbsolutePath().normalize();
            log.info("使用环境变量 APP_DATA_DIR 定义的数据目录: {}", resolvedDataDir);
        } else if (dataDir != null && !dataDir.trim().isEmpty()) {
            resolvedDataDir = Paths.get(dataDir).toAbsolutePath().normalize();
            log.info("使用配置文件定义的数据目录: {}", resolvedDataDir);
        } else {
            // 默认使用用户主目录下的 .stepflow/data
            resolvedDataDir = Paths.get(userHome, ".stepflow", "data").toAbsolutePath().normalize();
            log.info("使用默认数据目录: {}", resolvedDataDir);
        }
        
        // 构建数据库完整路径
        databasePath = resolvedDataDir.resolve("stepflow.db").toString();
    }
    
    /**
     * 创建数据目录（如果不存在）
     */
    private void createDataDir() {
        try {
            if (!Files.exists(resolvedDataDir)) {
                Files.createDirectories(resolvedDataDir);
                log.info("数据目录已创建: {}", resolvedDataDir);
            } else {
                log.debug("数据目录已存在: {}", resolvedDataDir);
            }
        } catch (IOException e) {
            log.error("创建数据目录失败: {}", resolvedDataDir, e);
            throw new RuntimeException("无法创建数据目录: " + resolvedDataDir, e);
        }
    }
    
    /**
     * 记录数据库配置信息
     */
    private void logDatabaseConfig() {
        log.info("========================================");
        log.info("数据库配置信息:");
        log.info("  数据目录: {}", resolvedDataDir);
        log.info("  数据库文件: {}", databasePath);
        log.info("  用户主目录: {}", userHome);
        log.info("========================================");
    }
    
    /**
     * 获取数据库连接 URL
     */
    public String getJdbcUrl() {
        return "jdbc:sqlite:" + databasePath;
    }
}