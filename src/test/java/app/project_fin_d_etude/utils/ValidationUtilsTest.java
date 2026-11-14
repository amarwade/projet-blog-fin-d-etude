package app.project_fin_d_etude.utils;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ValidationUtilsTest {

    @Test
    void acceptsTitlesUpToTheDatabaseLimit() {
        assertTrue(ValidationUtils.isValidTitle("a".repeat(200)));
        assertFalse(ValidationUtils.isValidTitle("a".repeat(201)));
    }
}
