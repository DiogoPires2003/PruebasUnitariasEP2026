package medicalconsultation;

import data.HealthCardID;
import exceptions.IncorrectParametersException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test interface for the classes built from a patient (cip) and a family doctor
 * (membership number): MedicalHistory, MedicalPrescription and MedicalReport.
 */
interface PatientDocumentTest {

    int DOCTOR = 1234;

    Object create(HealthCardID cip, int mSHn) throws IncorrectParametersException;

    default HealthCardID validCip() {
        try {
            return new HealthCardID("ABCDEFGH12345678");
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    @Test
    default void createdWithValidParameters() throws IncorrectParametersException {
        assertNotNull(create(validCip(), DOCTOR));
    }

    @Test
    default void constructorNullCip() {
        assertThrows(IncorrectParametersException.class, () -> create(null, DOCTOR));
    }

    @Test
    default void constructorWrongMembershipNumber() {
        assertThrows(IncorrectParametersException.class, () -> create(validCip(), 0));
        assertThrows(IncorrectParametersException.class, () -> create(validCip(), -1));
    }
}
