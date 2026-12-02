package com.college.library.config;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class HibernateUtil {

    private static final Logger log = LoggerFactory.getLogger(HibernateUtil.class);
    private static final SessionFactory SESSION_FACTORY = buildSessionFactory();

    private HibernateUtil() {}

    private static SessionFactory buildSessionFactory() {
        try {
            Configuration cfg = new Configuration().configure();

            java.util.Properties props = new java.util.Properties();
            try (java.io.InputStream in = HibernateUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
                if (in != null) {
                    props.load(in);
                }
            } catch (Exception ignored) {}

            String envUrl = firstNonBlank(
                    System.getenv("dbUrl"),
                    System.getenv("jdbcUrl"),
                    System.getenv("JDBC_URL"),
                    System.getenv("DB_URL"),
                    props.getProperty("dbUrl"),
                    props.getProperty("db.url"),
                    System.getenv("neonDbUrl"),
                    System.getenv("NEON_DB_URL"),
                    props.getProperty("neonDbUrl")
            );

            String envHost = firstNonBlank(System.getenv("dbHost"), System.getenv("DB_HOST"));
            String envPort = firstNonBlank(System.getenv("dbPort"), System.getenv("DB_PORT"));
            String envName = firstNonBlank(System.getenv("dbName"), System.getenv("DB_NAME"));

            if (envUrl != null) {
                if (envUrl.startsWith("postgres://")) {
                    envUrl = "jdbc:postgresql://" + envUrl.substring(11);
                } else if (envUrl.startsWith("postgresql://")) {
                    envUrl = "jdbc:postgresql://" + envUrl.substring(13);
                }
                cfg.setProperty("hibernate.connection.url", envUrl);
                if (envUrl.contains("postgresql")) {
                    cfg.setProperty("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
                    cfg.setProperty("hibernate.connection.driver_class", "org.postgresql.Driver");
                }
            } else if (envHost != null) {
                String port = envPort != null ? envPort : "3306";
                String name = envName != null ? envName : "digital_library";
                cfg.setProperty("hibernate.connection.url", "jdbc:mysql://" + envHost + ":" + port + "/" + name + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
            }

            String envUser = System.getenv("dbUsername") != null ? System.getenv("dbUsername")
                    : (System.getenv("DB_USER") != null ? System.getenv("DB_USER")
                    : (System.getenv("DB_USERNAME") != null ? System.getenv("DB_USERNAME")
                    : props.getProperty("dbUsername", props.getProperty("db.username", null))));
            if (envUser != null && !envUser.isBlank()) {
                cfg.setProperty("hibernate.connection.username", envUser);
            }

            String envPass = System.getenv("dbPassword") != null ? System.getenv("dbPassword")
                    : (System.getenv("DB_PASS") != null ? System.getenv("DB_PASS")
                    : (System.getenv("DB_PASSWORD") != null ? System.getenv("DB_PASSWORD")
                    : props.getProperty("dbPassword", props.getProperty("db.password", null))));
            if (envPass != null && !envPass.isBlank()) {
                cfg.setProperty("hibernate.connection.password", envPass);
            }

            return cfg.buildSessionFactory();
        } catch (Exception e) {
            log.error("Failed to initialize Hibernate SessionFactory", e);
            throw new ExceptionInInitializerError(e);
        }
    }

    private static String firstNonBlank(String... values) {
        for (String v : values) {
            if (v != null && !v.isBlank()) {
                return v.trim();
            }
        }
        return null;
    }

    public static SessionFactory getSessionFactory() {
        return SESSION_FACTORY;
    }

    public static void shutdown() {
        if (SESSION_FACTORY != null && !SESSION_FACTORY.isClosed()) {
            SESSION_FACTORY.close();
        }
    }
}
