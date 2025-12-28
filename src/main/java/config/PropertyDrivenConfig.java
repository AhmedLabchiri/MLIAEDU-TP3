package config;

import dao.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;

@Configuration
@PropertySource("classpath:app.properties")
public class PropertyDrivenConfig {

    @Value("${dao.target:dao2}")
    private String target;

    @Bean(name = "selectedDao")
    @Primary  // Important: ce bean est prioritaire pour l'injection IDao
    public IDao selectedDao() {
        // Crée directement les instances selon le target
        return switch (target) {
            case "dao" -> new DaoImpl();
            case "dao2" -> new DaoImpl2();
            case "daoFile" -> new DaoFile();
            case "daoApi" -> new DaoApi();
            default -> throw new IllegalArgumentException(
                "Implémentation inconnue: " + target + " (dao|dao2|daoFile|daoApi)"
            );
        };
    }

    // Résolution des placeholders @Value sans Spring Boot
    @Bean
    public static PropertySourcesPlaceholderConfigurer propertySourcesPlaceholderConfigurer() {
        return new PropertySourcesPlaceholderConfigurer();
    }
}