package shop.collector.comptes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/** Service comptes : comptes, rôle vendeur, centres d'intérêt et préférences de notification */
@SpringBootApplication
@ConfigurationPropertiesScan
public class ComptesApplication {

    public static void main(String[] args) {
        SpringApplication.run(ComptesApplication.class, args);
    }
}
