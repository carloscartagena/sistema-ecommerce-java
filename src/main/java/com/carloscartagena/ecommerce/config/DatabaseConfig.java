package com.carloscartagena.ecommerce.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Configuración de base de datos con HikariCP (Singleton).
 * Gestiona el pool de conexiones para toda la aplicación.
 */
public class DatabaseConfig {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseConfig.class);
    private static DatabaseConfig instance;
    private HikariDataSource dataSource;

    private DatabaseConfig() {
        initializeDataSource();
    }

    public static synchronized DatabaseConfig getInstance() {
        if (instance == null) {
            instance = new DatabaseConfig();
        }
        return instance;
    }

    private void initializeDataSource() {
        try {
            Properties props = loadProperties();
            HikariConfig config = new HikariConfig();

            config.setJdbcUrl(props.getProperty("db.url"));
            config.setUsername(props.getProperty("db.username"));
            config.setPassword(props.getProperty("db.password"));

            // Pool configuration
            config.setMaximumPoolSize(Integer.parseInt(
                    props.getProperty("db.pool.size", "10")));
            config.setMinimumIdle(Integer.parseInt(
                    props.getProperty("db.pool.min.idle", "5")));
            config.setConnectionTimeout(Long.parseLong(
                    props.getProperty("db.pool.timeout", "30000")));
            config.setIdleTimeout(Long.parseLong(
                    props.getProperty("db.pool.idle.timeout", "600000")));
            config.setMaxLifetime(Long.parseLong(
                    props.getProperty("db.pool.max.lifetime", "1800000")));

            // Performance optimizations
            config.addDataSourceProperty("cachePrepStmts", "true");
            config.addDataSourceProperty("prepStmtCacheSize", "250");
            config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
            config.addDataSourceProperty("useServerPrepStmts", "true");

            config.setPoolName("EcommercePool");

            dataSource = new HikariDataSource(config);
            logger.info("✅ Pool de conexiones HikariCP inicializado correctamente");

        } catch (Exception e) {
            logger.error("❌ Error al inicializar el pool de conexiones: {}", e.getMessage());
            throw new RuntimeException("No se pudo inicializar la conexión a la base de datos", e);
        }
    }

    private Properties loadProperties() throws IOException {
        Properties props = new Properties();
        try (InputStream is = getClass().getClassLoader()
                .getResourceAsStream("database.properties")) {
            if (is == null) {
                throw new IOException("No se encontró el archivo database.properties");
            }
            props.load(is);
        }
        return props;
    }

    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    public void closePool() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            logger.info("🔒 Pool de conexiones cerrado correctamente");
        }
    }

    public boolean isPoolActive() {
        return dataSource != null && !dataSource.isClosed();
    }

    public String getPoolStats() {
        if (dataSource != null) {
            return String.format("Conexiones activas: %d | Inactivas: %d | En espera: %d",
                    dataSource.getHikariPoolMXBean().getActiveConnections(),
                    dataSource.getHikariPoolMXBean().getIdleConnections(),
                    dataSource.getHikariPoolMXBean().getThreadsAwaitingConnection());
        }
        return "Pool no inicializado";
    }
}
