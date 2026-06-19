package pt.educando;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Educando ERP — Ponto de entrada da aplicação.
 *
 * <p>Plataforma SaaS multi-tenant para entidades educativas.</p>
 */
@SpringBootApplication
@EnableJpaAuditing
@EnableAsync
@EnableScheduling
@ConfigurationPropertiesScan("pt.educando.config")
public class EduApp {

    public static void main(String[] args) {
        SpringApplication.run(EduApp.class, args);
    }
}
