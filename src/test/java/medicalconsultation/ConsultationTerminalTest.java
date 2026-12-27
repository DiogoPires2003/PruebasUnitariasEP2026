package medicalconsultation;

import data.DigitalSignature;
import data.HealthCardID;
import data.ProductID;
import data.ePrescripCode;
import exceptions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import services.HNSDoubles;
import services.SchedulingDoubles;

import java.net.ConnectException;
import java.time.LocalTime;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Each input event is tested preceded by the events that go before it in the use case.
 */
class ConsultationTerminalTest {

    private static final String ILLNESS = "diabetes";
    private static final int DOCTOR = 1234;
    private static final String[] GUIDELINES = {"AFTERBREAKFAST", "30", "1", "24", "HOUR"};

    private HealthCardID cip;
    private ProductID insulin;
    private ProductID metformin;
    private DigitalSignature signature;
    private MedicalHistory hce;
    private MedicalPrescription presc;
    private MedicalPrescription registered;
    private HNSDoubles.OK hns;
    private SchedulingDoubles.OK scheduling;
    private ConsultationTerminal ct;

    @BeforeEach
    void setUp() throws Exception {
        cip = new HealthCardID("ABCDEFGH12345678");
        insulin = new ProductID("123456789012");
        metformin = new ProductID("210987654321");
        signature = new DigitalSignature(new byte[]{1, 2, 3});
        hce = new MedicalHistory(cip, DOCTOR);
        presc = new MedicalPrescription(cip, DOCTOR, ILLNESS);
        presc.addLine(insulin, GUIDELINES, 2);
        registered = new MedicalPrescription(cip, DOCTOR, ILLNESS);
        registered.setPrescCode(new ePrescripCode("1234567890123456"));

        hns = new HNSDoubles.OK(hce, presc, registered);
        scheduling = new SchedulingDoubles.OK();
        ct = new ConsultationTerminal(signature);
        ct.setHealthNationalService(hns);
        ct.setMedicalAppointmentsScheduling(scheduling);
        ct.setMedicalReportProvider(new ReportProviderDoubles.OK());
    }

    // ---------- Helpers: advance the use case up to a given step ----------

    private static Date daysFromNow(int days) {
        return new Date(System.currentTimeMillis() + days * 24L * 60 * 60 * 1000);
    }

    private void startRevision() throws Exception {
        ct.initRevision(cip, ILLNESS);
    }

    private void startEdition() throws Exception {
        startRevision();
        ct.getLastDiagnTest();
        ct.enterDiagnTestAssess("Results show a slight improvement");
        ct.enterMedicalAssessInHistory("Patient feels better");
        ct.initMedicalPrescriptionEdition();
    }

    private void finishEdition() throws Exception {
        startEdition();
        ct.enterTreatmentEndingDate(daysFromNow(30));
        ct.finishMedicalPrescriptionEdition();
    }

    private void sign() throws Exception {
        finishEdition();
        ct.stampeeSignature();
    }

    private void send() throws Exception {
        sign();
        ct.sendHistoryAndPrescription();
    }

    private void accessScheduling() throws Exception {
        send();
        ct.accessMedicalScheduling();
    }

    // ---------- initRevision ----------

    @Nested
    class InitRevision {
        @Test
        void downloadsHistoryAndPrescription() throws Exception {
            startRevision();
            assertSame(hce, ct.getMedicalHistory());
            assertSame(presc, ct.getMedicalPrescription());
        }

        @Test
        void historyConnectFails() {
            ct.setHealthNationalService(new HNSDoubles.HistoryConnectFails());
            assertThrows(ConnectException.class, () -> ct.initRevision(cip, ILLNESS));
        }

        @Test
        void historyUnknownCip() {
            ct.setHealthNationalService(new HNSDoubles.HistoryUnknownCip());
            assertThrows(HealthCardIDException.class, () -> ct.initRevision(cip, ILLNESS));
        }

        @Test
        void prescriptionConnectFails() {
            ct.setHealthNationalService(new HNSDoubles.PrescriptionConnectFails(hce));
            assertThrows(ConnectException.class, () -> ct.initRevision(cip, ILLNESS));
        }

        @Test
        void prescriptionUnknownCip() {
            ct.setHealthNationalService(new HNSDoubles.PrescriptionUnknownCip(hce));
            assertThrows(HealthCardIDException.class, () -> ct.initRevision(cip, ILLNESS));
        }

        @Test
        void noCurrentPrescription() {
            ct.setHealthNationalService(new HNSDoubles.NoCurrentPrescription(hce));
            assertThrows(AnyCurrentPrescriptionException.class, () -> ct.initRevision(cip, ILLNESS));
        }

        @Test
        void failedInitLeavesNoRevision() {
            ct.setHealthNationalService(new HNSDoubles.NoCurrentPrescription(hce));
            assertThrows(AnyCurrentPrescriptionException.class, () -> ct.initRevision(cip, ILLNESS));
            assertNull(ct.getMedicalHistory());
            assertThrows(ProceduralException.class, () -> ct.getLastDiagnTest());
        }
    }

    // ---------- getLastDiagnTest and enterDiagnTestAssess ----------

    @Nested
    class DiagnosticTest {
        @Test
        void getLastDiagnTestWithoutRevision() {
            assertThrows(ProceduralException.class, () -> ct.getLastDiagnTest());
        }

        @Test
        void getLastDiagnTestLoadsReport() throws Exception {
            startRevision();
            ct.getLastDiagnTest();
            assertNotNull(ct.getMedicalReport());
            assertEquals(cip, ct.getMedicalReport().getCip());
        }

        @Test
        void getLastDiagnTestCorrupted() throws Exception {
            ct.setMedicalReportProvider(new ReportProviderDoubles.Corrupted());
            startRevision();
            assertThrows(MedicalReportCorruptedException.class, () -> ct.getLastDiagnTest());
        }

        @Test
        void assessWithoutRevision() {
            assertThrows(ProceduralException.class, () -> ct.enterDiagnTestAssess("assess"));
        }

        @Test
        void assessWithoutOpeningReport() throws Exception {
            startRevision();
            ct.enterDiagnTestAssess("Results reviewed");
            assertEquals("Results reviewed", hce.getHistory());
        }

        @Test
        void assessAddedToHistory() throws Exception {
            startRevision();
            ct.getLastDiagnTest();
            ct.enterDiagnTestAssess("Results show a slight improvement");
            assertEquals("Results show a slight improvement", hce.getHistory());
        }

        @Test
        void diagnTestDuringEdition() throws Exception {
            startEdition();
            assertThrows(ProceduralException.class, () -> ct.getLastDiagnTest());
            assertThrows(ProceduralException.class, () -> ct.enterDiagnTestAssess("assess"));
        }
    }

    // ---------- enterMedicalAssessInHistory ----------

    @Nested
    class MedicalAssess {
        @Test
        void withoutRevision() {
            assertThrows(ProceduralException.class, () -> ct.enterMedicalAssessInHistory("assess"));
        }

        @Test
        void addedBeforeEdition() throws Exception {
            startRevision();
            ct.enterMedicalAssessInHistory("Patient feels better");
            assertEquals("Patient feels better", hce.getHistory());
        }

        @Test
        void addedInEdition() throws Exception {
            startRevision();
            ct.initMedicalPrescriptionEdition();
            ct.enterMedicalAssessInHistory("Patient feels better");
            assertEquals("Patient feels better", hce.getHistory());
        }

        @Test
        void addedDuringEdition() throws Exception {
            startEdition();
            ct.enterMedicalAssessInHistory("Second annotation");
            assertTrue(hce.getHistory().endsWith("\nSecond annotation"));
        }

        @Test
        void afterEditionFinished() throws Exception {
            finishEdition();
            assertThrows(ProceduralException.class, () -> ct.enterMedicalAssessInHistory("assess"));
        }
    }

    // ---------- Prescription edition ----------

    @Nested
    class PrescriptionEdition {
        @Test
        void initEditionWithoutRevision() {
            assertThrows(ProceduralException.class, () -> ct.initMedicalPrescriptionEdition());
        }

        @Test
        void initEditionTwice() throws Exception {
            startEdition();
            assertThrows(ProceduralException.class, () -> ct.initMedicalPrescriptionEdition());
        }

        @Test
        void eventsWithoutEdition() throws Exception {
            startRevision();
            assertThrows(ProceduralException.class,
                    () -> ct.enterMedicineWithGuidelines(metformin, GUIDELINES, 1));
            assertThrows(ProceduralException.class, () -> ct.modifyDoseInLine(insulin, 2));
            assertThrows(ProceduralException.class, () -> ct.removeLine(insulin));
            assertThrows(ProceduralException.class, () -> ct.confirmDecision('y'));
            assertThrows(ProceduralException.class, () -> ct.enterTreatmentEndingDate(daysFromNow(30)));
            assertThrows(ProceduralException.class, () -> ct.finishMedicalPrescriptionEdition());
        }

        @Test
        void enterMedicine() throws Exception {
            startEdition();
            ct.enterMedicineWithGuidelines(metformin,
                    new String[]{"duringlunch", "15", "0.5", "1", "day", "With water"}, 3);
            MedicalPrescriptionLine line = presc.getLine(metformin);
            assertEquals(3, line.getQuantity());
            TakingGuideline g = line.getGuideline();
            assertEquals(dayMoment.DURINGLUNCH, g.getdMoment());
            assertEquals(15, g.getDuration());
            assertEquals("With water", g.getInstructions());
            assertEquals(0.5f, g.getPosology().getDose());
            assertEquals(1, g.getPosology().getFreq());
            assertEquals(FqUnit.DAY, g.getPosology().getFreqUnit());
        }

        @Test
        void enterMedicineAlreadyInPrescription() throws Exception {
            startEdition();
            assertThrows(ProductAlreadyInPrescriptionException.class,
                    () -> ct.enterMedicineWithGuidelines(insulin, GUIDELINES, 1));
        }

        @Test
        void enterMedicineIncorrectGuidelines() throws Exception {
            startEdition();
            String[][] wrong = {
                    null,
                    {"AFTERBREAKFAST", "30", "1", "24"},                        // incomplete
                    {"AFTERBREAKFAST", "30", "1", "24", "HOUR", "i", "extra"},  // too long
                    {"NOON", "30", "1", "24", "HOUR"},                          // bad day moment
                    {"AFTERBREAKFAST", "thirty", "1", "24", "HOUR"},            // bad number
                    {"AFTERBREAKFAST", "30", "1", "24", "YEAR"},                // bad unit
                    {"AFTERBREAKFAST", "30", "-1", "24", "HOUR"},               // negative dose
                    {"AFTERBREAKFAST", "0", "1", "24", "HOUR"},                 // no duration
                    {"AFTERBREAKFAST", "30", null, "24", "HOUR"},               // missing value
            };
            for (String[] instruct : wrong)
                assertThrows(IncorrectTakingGuidelinesException.class,
                        () -> ct.enterMedicineWithGuidelines(metformin, instruct, 1));
            assertThrows(IncorrectTakingGuidelinesException.class,
                    () -> ct.enterMedicineWithGuidelines(metformin, GUIDELINES, 0));
            assertFalse(presc.containsLine(metformin));
        }

        @Test
        void modifyDose() throws Exception {
            startEdition();
            ct.modifyDoseInLine(insulin, 2.5f);
            assertEquals(2.5f, presc.getLine(insulin).getGuideline().getPosology().getDose());
        }

        @Test
        void modifyDoseNotInPrescription() throws Exception {
            startEdition();
            assertThrows(ProductNotInPrescriptionException.class,
                    () -> ct.modifyDoseInLine(metformin, 2));
        }

        @Test
        void removeLineConfirmed() throws Exception {
            startEdition();
            ct.removeLine(insulin);
            assertTrue(presc.containsLine(insulin));  // waits for confirmation
            ct.confirmDecision('y');
            assertFalse(presc.containsLine(insulin));
        }

        @Test
        void removeLineCancelled() throws Exception {
            startEdition();
            ct.removeLine(insulin);
            ct.confirmDecision('n');
            assertTrue(presc.containsLine(insulin));
            ct.confirmDecision('y');  // nothing pending any more
            assertTrue(presc.containsLine(insulin));
        }

        @Test
        void removeLineNotInPrescription() throws Exception {
            startEdition();
            assertThrows(ProductNotInPrescriptionException.class, () -> ct.removeLine(metformin));
        }
    }

    // ---------- enterTreatmentEndingDate ----------

    @Nested
    class TreatmentEndingDate {
        @Test
        void setsPrescriptionAndEndingDates() throws Exception {
            startEdition();
            Date end = daysFromNow(30);
            long before = System.currentTimeMillis();
            ct.enterTreatmentEndingDate(end);
            assertEquals(end, presc.getEndDate());
            assertTrue(presc.getPrescDate().getTime() >= before);
            assertTrue(presc.getPrescDate().getTime() <= System.currentTimeMillis());
        }

        @Test
        void incorrectDates() throws Exception {
            startEdition();
            assertThrows(IncorrectEndingDateException.class, () -> ct.enterTreatmentEndingDate(null));
            assertThrows(IncorrectEndingDateException.class, () -> ct.enterTreatmentEndingDate(daysFromNow(-5)));
            assertThrows(IncorrectEndingDateException.class, () -> ct.enterTreatmentEndingDate(new Date()));
            assertThrows(IncorrectEndingDateException.class,
                    () -> ct.enterTreatmentEndingDate(daysFromNow(EndingDatePolicy.MIN_TREATMENT_DAYS - 1)));
            assertNull(presc.getEndDate());
        }

        @Test
        void minimumPeriodAccepted() throws Exception {
            startEdition();
            ct.enterTreatmentEndingDate(daysFromNow(EndingDatePolicy.MIN_TREATMENT_DAYS + 1));
            assertNotNull(presc.getEndDate());
        }

        @Test
        void secondDateReplacesFirst() throws Exception {
            startEdition();
            ct.enterTreatmentEndingDate(daysFromNow(30));
            Date newDate = daysFromNow(60);
            ct.enterTreatmentEndingDate(newDate);
            assertEquals(newDate, presc.getEndDate());
        }

        @Test
        void wrongSecondDateKeepsFirst() throws Exception {
            startEdition();
            Date first = daysFromNow(30);
            ct.enterTreatmentEndingDate(first);
            assertThrows(IncorrectEndingDateException.class,
                    () -> ct.enterTreatmentEndingDate(daysFromNow(1)));
            assertEquals(first, presc.getEndDate());
        }
    }

    // ---------- stampeeSignature ----------

    @Nested
    class Signature {
        @Test
        void stampsDoctorSignature() throws Exception {
            sign();
            assertEquals(signature, presc.geteSign());
        }

        @Test
        void beforeFinishingEdition() throws Exception {
            startEdition();
            ct.enterTreatmentEndingDate(daysFromNow(30));
            assertThrows(ProceduralException.class, () -> ct.stampeeSignature());
        }

        @Test
        void withoutTreatmentPeriod() throws Exception {
            startEdition();
            ct.finishMedicalPrescriptionEdition();
            assertThrows(ProceduralException.class, () -> ct.stampeeSignature());
        }

        @Test
        void signatureNotAvailable() throws Exception {
            ct = new ConsultationTerminal(null);
            ct.setHealthNationalService(hns);
            ct.setMedicalReportProvider(new ReportProviderDoubles.OK());
            finishEdition();
            assertThrows(eSignatureException.class, () -> ct.stampeeSignature());
            assertNull(presc.geteSign());
        }

        @Test
        void signTwice() throws Exception {
            sign();
            assertThrows(ProceduralException.class, () -> ct.stampeeSignature());
        }
    }

    // ---------- sendHistoryAndPrescription ----------

    @Nested
    class Send {
        @Test
        void returnsRegisteredPrescription() throws Exception {
            sign();
            MedicalPrescription result = ct.sendHistoryAndPrescription();
            assertSame(registered, result);
            assertSame(registered, ct.getMedicalPrescription());
            assertNotNull(result.getPrescCode());
            assertEquals(cip, hns.sentCip);
            assertSame(hce, hns.sentHistory);
            assertEquals(ILLNESS, hns.sentIllness);
            assertSame(presc, hns.sentPrescription);
        }

        @Test
        void treatmentCodeAssignedByHns() throws Exception {
            ct.setHealthNationalService(new HNSDoubles.OK(hce, presc));
            sign();
            MedicalPrescription result = ct.sendHistoryAndPrescription();
            assertEquals(new ePrescripCode(HNSDoubles.OK.TREATMENT_CODE), result.getPrescCode());
        }

        @Test
        void beforeSigning() throws Exception {
            finishEdition();
            assertThrows(ProceduralException.class, () -> ct.sendHistoryAndPrescription());
        }

        @Test
        void connectFails() throws Exception {
            ct.setHealthNationalService(new HNSDoubles.SendConnectFails(hce, presc));
            sign();
            assertThrows(ConnectException.class, () -> ct.sendHistoryAndPrescription());
        }

        @Test
        void unknownCip() throws Exception {
            ct.setHealthNationalService(new HNSDoubles.SendUnknownCip(hce, presc));
            sign();
            assertThrows(HealthCardIDException.class, () -> ct.sendHistoryAndPrescription());
        }

        @Test
        void noCurrentPrescription() throws Exception {
            ct.setHealthNationalService(new HNSDoubles.SendNoCurrentPrescription(hce, presc));
            sign();
            assertThrows(AnyCurrentPrescriptionException.class, () -> ct.sendHistoryAndPrescription());
        }

        @Test
        void incorrectPrescription() throws Exception {
            ct.setHealthNationalService(new HNSDoubles.SendIncorrectPrescription(hce, presc));
            sign();
            assertThrows(IncorrectMedicalPrescriptionException.class, () -> ct.sendHistoryAndPrescription());
            assertSame(presc, ct.getMedicalPrescription());
        }

        @Test
        void failedSendCanBeRetried() throws Exception {
            ct.setHealthNationalService(new HNSDoubles.SendConnectFails(hce, presc));
            sign();
            assertThrows(ConnectException.class, () -> ct.sendHistoryAndPrescription());
            ct.setHealthNationalService(hns);
            assertSame(registered, ct.sendHistoryAndPrescription());
        }
    }

    // ---------- accessMedicalScheduling and setNextRevision ----------

    @Nested
    class Scheduling {
        private final Date nextDay = daysFromNow(30);
        private final LocalTime hour = LocalTime.of(10, 30);

        @Test
        void accessBeforeValidation() throws Exception {
            sign();
            assertThrows(ProceduralException.class, () -> ct.accessMedicalScheduling());
        }

        @Test
        void accessesScheduling() throws Exception {
            accessScheduling();
            assertTrue(scheduling.schedulingAccessed);
        }

        @Test
        void accessConnectFails() throws Exception {
            ct.setMedicalAppointmentsScheduling(new SchedulingDoubles.ConnectFails());
            send();
            assertThrows(ConnectException.class, () -> ct.accessMedicalScheduling());
            assertThrows(ProceduralException.class,
                    () -> ct.setNextRevision(nextDay, hour, DOCTOR, cip, ILLNESS));
        }

        @Test
        void setNextRevisionBeforeAccess() throws Exception {
            send();
            assertThrows(ProceduralException.class,
                    () -> ct.setNextRevision(nextDay, hour, DOCTOR, cip, ILLNESS));
        }

        @Test
        void setNextRevision() throws Exception {
            accessScheduling();
            ct.setNextRevision(nextDay, hour, DOCTOR, cip, ILLNESS);
            assertEquals(nextDay, scheduling.date);
            assertEquals(hour, scheduling.hour);
            assertEquals(DOCTOR, scheduling.membShipNumb);
            assertEquals(cip, scheduling.cip);
            assertEquals(ILLNESS, scheduling.illness);
        }

        @Test
        void setNextRevisionConnectFails() throws Exception {
            accessScheduling();
            ct.setMedicalAppointmentsScheduling(new SchedulingDoubles.ConnectFails());
            assertThrows(ConnectException.class,
                    () -> ct.setNextRevision(nextDay, hour, DOCTOR, cip, ILLNESS));
        }

        @Test
        void badAppointment() throws Exception {
            ct.setMedicalAppointmentsScheduling(new SchedulingDoubles.BadAppointment());
            accessScheduling();
            assertThrows(BadMedicalAppointmentException.class,
                    () -> ct.setNextRevision(daysFromNow(-1), hour, DOCTOR, cip, ILLNESS));
        }

        @Test
        void setNextRevisionTwice() throws Exception {
            accessScheduling();
            ct.setNextRevision(nextDay, hour, DOCTOR, cip, ILLNESS);
            assertThrows(ProceduralException.class,
                    () -> ct.setNextRevision(nextDay, hour, DOCTOR, cip, ILLNESS));
        }
    }

    // ---------- Whole use case in the order of the DSS ----------

    @Test
    void wholeUseCaseInDssOrder() throws Exception {
        ct.initRevision(cip, ILLNESS);                                      // 1
        ct.getLastDiagnTest();                                              // 7
        ct.enterDiagnTestAssess("Results show a slight improvement");       // 8
        ct.enterMedicalAssessInHistory("Patient feels better");             // 9
        ct.initMedicalPrescriptionEdition();                                // 10
        ct.enterMedicineWithGuidelines(metformin, GUIDELINES, 1);
        ct.removeLine(metformin);                                           // 11
        ct.confirmDecision('y');                                            // 12
        ct.modifyDoseInLine(insulin, 2);                                    // 13
        ct.enterMedicineWithGuidelines(metformin, GUIDELINES, 3);           // 14
        ct.enterTreatmentEndingDate(daysFromNow(30));                       // 15
        ct.finishMedicalPrescriptionEdition();                              // 16
        ct.stampeeSignature();                                              // 17
        MedicalPrescription validated = ct.sendHistoryAndPrescription();    // 18
        ct.accessMedicalScheduling();                                       // 22
        ct.setNextRevision(daysFromNow(30), LocalTime.of(9, 0), DOCTOR, cip, ILLNESS); // 25
        ct.finishRevision();                                                // 29

        assertEquals("Results show a slight improvement\nPatient feels better", hce.getHistory());
        assertEquals(2, presc.getLine(insulin).getGuideline().getPosology().getDose());
        assertEquals(3, presc.getLine(metformin).getQuantity());
        assertEquals(signature, presc.geteSign());
        assertSame(presc, hns.sentPrescription);
        assertSame(registered, validated);
        assertTrue(scheduling.schedulingAccessed);
        assertEquals(cip, scheduling.cip);
    }

    // ---------- finishRevision ----------

    @Nested
    class FinishRevision {
        @Test
        void withoutRevision() {
            assertThrows(ProceduralException.class, () -> ct.finishRevision());
        }

        @Test
        void completeUseCase() throws Exception {
            accessScheduling();
            ct.setNextRevision(daysFromNow(30), LocalTime.NOON, DOCTOR, cip, ILLNESS);
            ct.finishRevision();
            assertNull(ct.getMedicalHistory());
            assertNull(ct.getMedicalPrescription());
            assertThrows(ProceduralException.class, () -> ct.getLastDiagnTest());
        }

        @Test
        void newRevisionAfterFinishing() throws Exception {
            send();
            ct.finishRevision();
            ct.setHealthNationalService(new HNSDoubles.OK(hce, presc));
            startRevision();
            assertSame(presc, ct.getMedicalPrescription());
        }
    }
}
