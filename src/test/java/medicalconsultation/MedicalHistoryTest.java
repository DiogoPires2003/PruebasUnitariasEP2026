package medicalconsultation;

import data.HealthCardID;
import exceptions.IncorrectParametersException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MedicalHistoryTest implements PatientDocumentTest {

    private HealthCardID cip;
    private MedicalHistory hce;

    @BeforeEach
    void setUp() throws Exception {
        cip = new HealthCardID("ABCDEFGH12345678");
        hce = new MedicalHistory(cip, 1234);
    }

    @Override
    public Object create(HealthCardID cip, int mSHn) throws IncorrectParametersException {
        return new MedicalHistory(cip, mSHn);
    }

    @Test
    void constructorInitializesAttributes() {
        assertEquals(cip, hce.getCip());
        assertEquals(1234, hce.getMembShipNumb());
        assertEquals("", hce.getHistory());
    }

    @Test
    void addFirstAnnotation() {
        hce.addMedicalHistoryAnnotations("Blood pressure stable");
        assertEquals("Blood pressure stable", hce.getHistory());
    }

    @Test
    void annotationsAreAppendedInOrder() {
        hce.addMedicalHistoryAnnotations("First visit");
        hce.addMedicalHistoryAnnotations("Second visit");
        assertEquals("First visit\nSecond visit", hce.getHistory());
    }

    @Test
    void emptyAnnotationsAreIgnored() {
        hce.addMedicalHistoryAnnotations("First visit");
        hce.addMedicalHistoryAnnotations(null);
        hce.addMedicalHistoryAnnotations("");
        hce.addMedicalHistoryAnnotations("   ");
        assertEquals("First visit", hce.getHistory());
    }

    @Test
    void setNewDoctor() {
        hce.setNewDoctor(5678);
        assertEquals(5678, hce.getMembShipNumb());
        assertEquals(cip, hce.getCip());
    }
}
