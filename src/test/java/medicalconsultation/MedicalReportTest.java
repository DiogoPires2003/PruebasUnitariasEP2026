package medicalconsultation;

import data.HealthCardID;
import exceptions.IncorrectParametersException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MedicalReportTest implements IllnessDocumentTest {

    private static final String ILLNESS = "diabetes";

    private HealthCardID cip;
    private MedicalReport report;

    @BeforeEach
    void setUp() throws Exception {
        cip = new HealthCardID("ABCDEFGH12345678");
        report = new MedicalReport(cip, 1234, ILLNESS);
    }

    @Override
    public Object create(HealthCardID cip, int mSHn, String illness)
            throws IncorrectParametersException {
        return new MedicalReport(cip, mSHn, illness);
    }

    @Test
    void constructorInitializesAttributes() {
        assertEquals(cip, report.getCip());
        assertEquals(1234, report.getMembShipNumb());
        assertEquals(ILLNESS, report.getIllness());
        assertNull(report.getNameTech());
        assertNull(report.getResultsAssesm());
        assertNull(report.getResultsGraphic());
        assertNull(report.getOtherObserv());
    }

    @Test
    void settersModifyTestResults() {
        report.setNameTech("Laura Puig");
        report.setResultsAssesm("HbA1c at 7.2%");
        report.setOtherObserv("Repeat in three months");
        assertEquals("Laura Puig", report.getNameTech());
        assertEquals("HbA1c at 7.2%", report.getResultsAssesm());
        assertEquals("Repeat in three months", report.getOtherObserv());
    }

    @Test
    void graphicIsOptional() {
        report.setResultsGraphic(null);
        assertNull(report.getResultsGraphic());
    }
}
