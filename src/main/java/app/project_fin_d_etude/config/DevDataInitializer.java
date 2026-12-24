package app.project_fin_d_etude.config;

import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import app.project_fin_d_etude.model.Post;
import app.project_fin_d_etude.repository.PostRepository;

@Component
@Profile("dev")
public class DevDataInitializer implements ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(DevDataInitializer.class);

    private final PostRepository postRepository;

    public DevDataInitializer(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (postRepository.count() > 0) {
            return;
        }

        Post firstPost = new Post();
        firstPost.setTitre("Premier article de test");
        firstPost.setContenu("Ceci est le contenu du premier article de test. Il contient du texte pour tester l'affichage des articles sur la page d'accueil.");
        firstPost.setAuteurNom("Admin Test");
        firstPost.setAuteurEmail("admin@test.com");
        firstPost.setDatePublication(LocalDateTime.now().minusDays(1));

        Post secondPost = new Post();
        secondPost.setTitre("Deuxième article de test");
        secondPost.setContenu("Ceci est le contenu du deuxième article de test. Il permet de vérifier que plusieurs articles s'affichent correctement.");
        secondPost.setAuteurNom("Utilisateur Test");
        secondPost.setAuteurEmail("user@test.com");
        secondPost.setDatePublication(LocalDateTime.now().minusHours(6));

        postRepository.saveAll(List.of(firstPost, secondPost));
        logger.info("Données de démonstration créées pour le profil dev");
    }
}
