package daotests;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration Spring pour les tests unitaires.
 * N'inclut PAS le package "config" pour éviter PropertyDrivenConfig
 * qui créerait un conflit de noms avec les beans DAO.
 */
@Configuration
@ComponentScan(basePackages = {"dao", "metier"})
public class TestConfig {
    // Configuration minimale pour les tests
}

