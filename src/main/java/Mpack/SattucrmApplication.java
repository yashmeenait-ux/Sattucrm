package Mpack;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(
        scanBasePackages = {
                "Mpack",
                "controller",
                "service",
                "security"
        }
)
@EnableJpaRepositories(
        basePackages = "repository"
)
@EntityScan(
        basePackages = "model"
)
public class SattucrmApplication {

    public static void main(String[] args) {

        SpringApplication.run(
                SattucrmApplication.class,
                args
        );
    }
}