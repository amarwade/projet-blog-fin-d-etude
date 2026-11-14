package app.project_fin_d_etude;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;

import java.util.stream.StreamSupport;

import org.junit.jupiter.api.Test;
import org.springframework.boot.DefaultApplicationArguments;

import app.project_fin_d_etude.config.DevDataInitializer;
import app.project_fin_d_etude.repository.PostRepository;

class ProjectFinDEtudeApplicationTests {

    private final PostRepository postRepository = mock(PostRepository.class);

    @Test
    void createsDemoPostsWhenDatabaseIsEmpty() {
        when(postRepository.count()).thenReturn(0L);

        new DevDataInitializer(postRepository).run(new DefaultApplicationArguments());

        verify(postRepository).saveAll(argThat(posts -> {
            long count = StreamSupport.stream(posts.spliterator(), false).count();
            return count == 2;
        }));
    }

    @Test
    void doesNotChangeExistingPosts() {
        when(postRepository.count()).thenReturn(1L);

        new DevDataInitializer(postRepository).run(new DefaultApplicationArguments());

        verify(postRepository).count();
        verifyNoMoreInteractions(postRepository);
    }
}
