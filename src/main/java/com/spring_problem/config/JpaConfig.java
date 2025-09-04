package com.spring_problem.config;

import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableJpaRepositories(basePackages = "com.spring_problem")
@EnableJpaAuditing
@EnableTransactionManagement // Allow using @Transactional on service's methods
public class JpaConfig {
    @Bean
    @Primary
    @ConfigurationProperties("spring.datasource")
    public DataSourceProperties dataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    // This annotation tells Spring to look for properties in configuration files (like application.properties or application.yml)
    // that start with the specified prefix, and then automatically map those properties to fields in a Java class.
    @ConfigurationProperties("spring.datasource.configuration")
    public HikariDataSource dataSource(DataSourceProperties properties) {
        return properties.initializeDataSourceBuilder().type(HikariDataSource.class).build();
    }

    @Bean
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(DataSourceProperties properties) {
        HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
        // Explicitly tell Hibernate not to automatically generate the database schema (DDL) based on entity classes.
        // We should use Flyway or LiquidBase to manage database schema
        vendorAdapter.setGenerateDdl(false);
        LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(dataSource(properties));
        // This tells Spring to use Hibernate as the underlying JPA implementation.
        em.setJpaVendorAdapter(vendorAdapter);
        em.setPackagesToScan("com.spring_problem");
        return em;
    }

    // Explicitly configure TransactionManager for EntityManager
    // Doing this manually is useful when we use more than one database and transaction manager
    // Spring Boot autoconfigure EntityManager and TransactionManager for single database if not configured by user.
    @Bean
    public PlatformTransactionManager transactionManager(EntityManagerFactory entityManagerFactory) {
        // This is autoconfigured by spring-boot-starter-data-jpa dependency
        // for the EntityManagerFactory that is also created by Spring Boot's autoconfiguration.
        JpaTransactionManager transactionManager = new JpaTransactionManager();
        transactionManager.setEntityManagerFactory(entityManagerFactory);
        return transactionManager;
    }
}
