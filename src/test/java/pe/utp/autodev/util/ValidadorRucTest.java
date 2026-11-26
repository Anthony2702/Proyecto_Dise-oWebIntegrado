package pe.utp.autodev.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class ValidadorRucTest {

    @ParameterizedTest
    @ValueSource(strings = {"20100047218", "20131312955", "10428917354", "20512345671"})
    void aceptaRucsConDigitoVerificadorCorrecto(String ruc) {
        assertTrue(ValidadorRuc.esValido(ruc));
    }

    @ParameterizedTest
    @ValueSource(strings = {"20100047219", "20512345678"})
    void rechazaRucsConDigitoVerificadorIncorrecto(String ruc) {
        assertFalse(ValidadorRuc.esValido(ruc));
    }

    @ParameterizedTest
    @ValueSource(strings = {"2010004721", "201000472180", "2010004721A", "30100047218", " 20100047218"})
    void rechazaLongitudCaracteresOPrefijoInvalidos(String ruc) {
        assertFalse(ValidadorRuc.esValido(ruc));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void rechazaVacios(String ruc) {
        assertFalse(ValidadorRuc.esValido(ruc));
    }
}
