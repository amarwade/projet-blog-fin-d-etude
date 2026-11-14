package app.project_fin_d_etude.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import org.junit.jupiter.api.Test;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

class UserProfileServiceTest {

    @Test
    void loadsProfileUsingExplicitAuthenticationWithoutThreadContext() {
        KeycloakUserAdminService keycloakUserAdminService = mock(KeycloakUserAdminService.class);
        Authentication authentication = mock(Authentication.class);
        OidcUser oidcUser = mock(OidcUser.class);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(oidcUser);
        when(oidcUser.getEmail()).thenReturn("profile@example.test");

        UserRepresentation user = new UserRepresentation();
        user.setEmail("profile@example.test");
        user.setFirstName("Test");
        user.setLastName("User");
        when(keycloakUserAdminService.findByEmail("profile@example.test"))
                .thenReturn(CompletableFuture.completedFuture(Optional.of(user)));

        SecurityContextHolder.clearContext();
        UserProfileService service = new UserProfileService(
                keycloakUserAdminService,
                mock(PostService.class),
                mock(CommentaireService.class));

        assertEquals("profile@example.test", service.getCurrentUserProfile(authentication).get("email"));
        assertTrue(SecurityContextHolder.getContext().getAuthentication() == null);
    }
}
