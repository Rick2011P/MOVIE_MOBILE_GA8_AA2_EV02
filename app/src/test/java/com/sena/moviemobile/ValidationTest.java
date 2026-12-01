package com.sena.moviemobile;
import org.junit.Test;
import static org.junit.Assert.*;

public class ValidationTest {
    @Test public void urlAcceptsLocalEmulatorAndHttps() {
        assertTrue(Validation.validUrl("http://10.0.2.2:8000"));
        assertTrue(Validation.validUrl("https://api.example.com"));
    }
    @Test public void urlRejectsEmptyAndCredentials() {
        assertFalse(Validation.validUrl(""));
        assertFalse(Validation.validUrl("http://user:pass@host"));
    }
    @Test public void emailValidation() {
        assertTrue(Validation.validEmail("estudiante@example.com"));
        assertFalse(Validation.validEmail("correo-invalido"));
    }
    @Test public void passwordBoundaries() {
        assertFalse(Validation.validPassword("1234567"));
        assertTrue(Validation.validPassword("12345678"));
        assertFalse(Validation.validPassword("a".repeat(73)));
    }
    @Test public void movieIdMustBePositive() {
        assertFalse(Validation.validMovieId(0));
        assertFalse(Validation.validMovieId(-1));
        assertTrue(Validation.validMovieId(1));
    }
}
