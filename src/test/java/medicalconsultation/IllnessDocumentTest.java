package medicalconsultation;

import data.HealthCardID;
import exceptions.IncorrectParametersException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test interface for the patient documents that are also linked to an illness:
 * MedicalPrescription and MedicalReport.
 */
interface IllnessDocumentTest extends PatientDocumentTest {

    String ILLNESS = "diabetes";

    Object create(HealthCardID cip, int mSHn, String illness) throws IncorrectParametersException;

    @Override
    default Object create(HealthCardID cip, int mSHn) throws IncorrectParametersException {
        return create(cip, mSHn, ILLNESS);
    }

    @Test
    default void constructorWrongIllness() {
        assertThrows(IncorrectParametersException.class, () -> create(validCip(), DOCTOR, null));
        assertThrows(IncorrectParametersException.class, () -> create(validCip(), DOCTOR, ""));
        assertThrows(IncorrectParametersException.class, () -> create(validCip(), DOCTOR, "  "));
    }
}
