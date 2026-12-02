package pe.utp.autodev.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/** Pruebas de la validacion de RUC (RF06). */
class ValidadorRucTest {

    @ParameterizedTest
    @ValueSource(strings = {"20512345678", "10428917355", "15123456789", "20100047218"})
    void aceptaRucsDeOnceDigitosConPrefijoValido(String ruc) {
        assertTrue(ValidadorRuc.esValido(ruc));
    }

    @ParameterizedTest
    @ValueSource(strings = {"2051234567", "205123456789", "2051234567A", "30512345678", " 2051234567"})
    void rechazaLongitudLetrasOPrefijoInvalido(String ruc) {
        assertFalse(ValidadorRuc.esValido(ruc));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void rechazaVacios(String ruc) {
        assertFalse(ValidadorRuc.esValido(ruc));
    }
}
