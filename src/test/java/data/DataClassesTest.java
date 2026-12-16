package data;

import exceptions.MalformedCodeException;
import exceptions.NullArgumentException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DataClassesTest {

    @Test void healthCardID_null() {
        assertThrows(NullArgumentException.class, () -> new HealthCardID(null));
    }

    @Test void healthCardID_tooShort() {
        assertThrows(MalformedCodeException.class, () -> new HealthCardID("ABC123"));
    }

    @Test void healthCardID_badChars() {
        assertThrows(MalformedCodeException.class, () -> new HealthCardID("ABCD-23456789012"));
    }

    @Test void healthCardID_ok() throws Exception {
        assertEquals(new HealthCardID("ABCD123456789012"), new HealthCardID("ABCD123456789012"));
    }

    @Test void productID_null() {
        assertThrows(NullArgumentException.class, () -> new ProductID(null));
    }

    @Test void productID_malformed() {
        assertThrows(MalformedCodeException.class, () -> new ProductID("12345"));
    }

    @Test void productID_letters() {
        assertThrows(MalformedCodeException.class, () -> new ProductID("12345678901A"));
    }

    @Test void productID_ok() throws Exception {
        assertEquals(new ProductID("123456789012"), new ProductID("123456789012"));
    }

    @Test void ePrescripCode_null() {
        assertThrows(NullArgumentException.class, () -> new ePrescripCode(null));
    }

    @Test void ePrescripCode_malformed() {
        assertThrows(MalformedCodeException.class, () -> new ePrescripCode("short"));
    }

    @Test void ePrescripCode_ok() throws Exception {
        assertEquals(new ePrescripCode("1234567890123456"), new ePrescripCode("1234567890123456"));
    }

    @Test void digitalSignature_null() {
        assertThrows(NullArgumentException.class, () -> new DigitalSignature(null));
    }

    @Test void digitalSignature_empty() {
        assertThrows(MalformedCodeException.class, () -> new DigitalSignature(new byte[0]));
    }

    // Comprova que modificar l'array original no canvia la signatura
    @Test void digitalSignature_ok_and_immutable() throws Exception {
        byte[] b = {1, 2, 3};
        DigitalSignature s = new DigitalSignature(b);
        b[0] = 9;
        assertEquals(new DigitalSignature(new byte[]{1, 2, 3}), s);
    }
}
