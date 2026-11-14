package app.project_fin_d_etude.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.keycloak.admin.client.Keycloak;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

class KeycloakUserAdminServiceTest {

    private KeycloakUserAdminService service;
    private Keycloak keycloak;

    @BeforeEach
    void setUp() {
        service = new KeycloakUserAdminService();
        keycloak = mock(Keycloak.class);
        ReflectionTestUtils.setField(service, "keycloak", keycloak);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "regular-user",
                        "n/a",
                        List.of(new SimpleGrantedAuthority("ROLE_USER"))));
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void rejectsListingUsersForNonAdmin() {
        assertThrows(SecurityException.class, () -> service.listAllUsers());
        verifyNoInteractions(keycloak);
    }

    @Test
    void rejectsCreatingUsersForNonAdmin() {
        assertThrows(SecurityException.class,
                () -> service.createUser("new-user", "new-user@example.test", "password", true));
        verifyNoInteractions(keycloak);
    }

    @Test
    void rejectsUpdatingUsersForNonAdmin() {
        assertThrows(SecurityException.class,
                () -> service.updateUser("user-id", "user", "user@example.test", true));
        verifyNoInteractions(keycloak);
    }

    @Test
    void rejectsPasswordChangesForNonAdmin() {
        assertThrows(SecurityException.class, () -> service.updatePassword("user-id", "new-password"));
        verifyNoInteractions(keycloak);
    }

    @Test
    void rejectsDeletingUsersForNonAdmin() {
        assertThrows(SecurityException.class, () -> service.deleteUser("user-id"));
        verifyNoInteractions(keycloak);
    }
}
