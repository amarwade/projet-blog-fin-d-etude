package app.project_fin_d_etude;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.scheduling.annotation.EnableAsync;

// @Theme(value = "project-fin-d-etude") // Supprimé, déplacé dans AppShellConfig

@SpringBootApplication
@EntityScan(basePackages = "app.project_fin_d_etude.model")
@EnableAsync
public class ProjectFinDEtudeApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProjectFinDEtudeApplication.class, args);
    }
}
