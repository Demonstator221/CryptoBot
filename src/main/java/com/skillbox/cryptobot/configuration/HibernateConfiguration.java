package com.skillbox.cryptobot.configuration;

import com.skillbox.cryptobot.entity.Subscriber;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.SessionFactory;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Создаёт {@link SessionFactory} Hibernate по параметрам подключения из application.yml.
 *
 * <p>Схема таблицы {@code subscribers} создаётся и обновляется автоматически
 * ({@code hibernate.hbm2ddl.auto = update}), диалект PostgreSQL определяется Hibernate
 * по метаданным JDBC.
 */
@Configuration
@Slf4j
public class HibernateConfiguration {

    private static final String SCHEMA_UPDATE = "update";
    private static final String CONNECTION_POOL_SIZE = "5";

    @Bean
    public SessionFactory sessionFactory(
            @Value("${db.driver.name}") String driverClassName,
            @Value("${db.url}") String url,
            @Value("${db.user}") String username,
            @Value("${db.password}") String password) {
        Map<String, Object> settings = Map.of(
                "hibernate.connection.driver_class", driverClassName,
                "hibernate.connection.url", url,
                "hibernate.connection.username", username,
                "hibernate.connection.password", password,
                "hibernate.connection.pool_size", CONNECTION_POOL_SIZE,
                "hibernate.hbm2ddl.auto", SCHEMA_UPDATE,
                "hibernate.show_sql", "false");
        StandardServiceRegistry registry = new StandardServiceRegistryBuilder()
                .applySettings(settings)
                .build();
        try {
            return new MetadataSources(registry)
                    .addAnnotatedClass(Subscriber.class)
                    .buildMetadata()
                    .buildSessionFactory();
        } catch (RuntimeException e) {
            StandardServiceRegistryBuilder.destroy(registry);
            log.error("Не удалось создать SessionFactory", e);
            throw e;
        }
    }
}
