package medicalconsultation;

import data.DigitalSignature;
import data.HealthCardID;
import data.ProductID;
import data.ePrescripCode;
import exceptions.IncorrectParametersException;
import exceptions.IncorrectTakingGuidelinesException;
import exceptions.ProductAlreadyInPrescriptionException;
import exceptions.ProductNotInPrescriptionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class MedicalPrescriptionTest {

    private static final String ILLNESS = "hypertension";
    private static final String[] GUIDELINES = {"BEFOREBREAKFAST", "30", "1", "1", "DAY"};

    private HealthCardID cip;
    private ProductID enalapril;
    private ProductID aspirin;
    private MedicalPrescription presc;

    @BeforeEach
    void setUp() throws Exception {
        cip = new HealthCardID("ABCDEFGH12345678");
        enalapril = new ProductID("123456789012");
        aspirin = new ProductID("210987654321");
        presc = new MedicalPrescription(cip, 1234, ILLNESS);
    }

    @Nested
    class Constructor {
        @Test
        void initializesAttributes() {
            assertEquals(cip, presc.getCip());
            assertEquals(1234, presc.getMembShipNumb());
            assertEquals(ILLNESS, presc.getIllness());
            assertNull(presc.getPrescCode());
            assertNull(presc.getPrescDate());
            assertNull(presc.getEndDate());
            assertNull(presc.geteSign());
            assertTrue(presc.getLines().isEmpty());
        }

        @Test
        void nullCip() {
            assertThrows(IncorrectParametersException.class,
                    () -> new MedicalPrescription(null, 1234, ILLNESS));
        }

        @Test
        void wrongMembershipNumber() {
            assertThrows(IncorrectParametersException.class,
                    () -> new MedicalPrescription(cip, 0, ILLNESS));
            assertThrows(IncorrectParametersException.class,
                    () -> new MedicalPrescription(cip, -1, ILLNESS));
        }

        @Test
        void wrongIllness() {
            assertThrows(IncorrectParametersException.class,
                    () -> new MedicalPrescription(cip, 1234, null));
            assertThrows(IncorrectParametersException.class,
                    () -> new MedicalPrescription(cip, 1234, ""));
            assertThrows(IncorrectParametersException.class,
                    () -> new MedicalPrescription(cip, 1234, "  "));
        }
    }

    @Nested
    class AddLine {
        @Test
        void addsLineWithGuidelinesAndPosology() throws Exception {
            presc.addLine(enalapril, GUIDELINES, 2);
            MedicalPrescriptionLine line = presc.getLine(enalapril);
            assertEquals(enalapril, line.getProdID());
            assertEquals(2, line.getQuantity());
            TakingGuideline g = line.getGuideline();
            assertEquals(dayMoment.BEFOREBREAKFAST, g.getdMoment());
            assertEquals(30, g.getDuration());
            assertNull(g.getInstructions());
            assertEquals(1, g.getPosology().getDose());
            assertEquals(1, g.getPosology().getFreq());
            assertEquals(FqUnit.DAY, g.getPosology().getFreqUnit());
        }

        @Test
        void addsLineWithInstructions() throws Exception {
            presc.addLine(aspirin,
                    new String[]{"AFTERLUNCH", "10", "0.5", "12", "HOUR", "Dissolve in water"}, 1);
            assertEquals("Dissolve in water", presc.getLine(aspirin).getGuideline().getInstructions());
        }

        @Test
        void valuesAreTrimmedAndCaseInsensitive() throws Exception {
            presc.addLine(aspirin, new String[]{" afterLunch ", " 10 ", "0.5", "1", " week "}, 1);
            TakingGuideline g = presc.getLine(aspirin).getGuideline();
            assertEquals(dayMoment.AFTERLUNCH, g.getdMoment());
            assertEquals(FqUnit.WEEK, g.getPosology().getFreqUnit());
        }

        @Test
        void addsSeveralLines() throws Exception {
            presc.addLine(enalapril, GUIDELINES, 2);
            presc.addLine(aspirin, GUIDELINES, 1);
            assertEquals(2, presc.getLines().size());
            assertTrue(presc.containsLine(enalapril));
            assertTrue(presc.containsLine(aspirin));
        }

        @Test
        void productAlreadyInPrescription() throws Exception {
            presc.addLine(enalapril, GUIDELINES, 2);
            assertThrows(ProductAlreadyInPrescriptionException.class,
                    () -> presc.addLine(enalapril, GUIDELINES, 1));
            assertEquals(2, presc.getLine(enalapril).getQuantity());
        }

        @Test
        void nullProduct() {
            assertThrows(IncorrectTakingGuidelinesException.class,
                    () -> presc.addLine(null, GUIDELINES, 1));
        }

        @Test
        void wrongQuantity() {
            assertThrows(IncorrectTakingGuidelinesException.class,
                    () -> presc.addLine(enalapril, GUIDELINES, 0));
            assertThrows(IncorrectTakingGuidelinesException.class,
                    () -> presc.addLine(enalapril, GUIDELINES, -3));
            assertFalse(presc.containsLine(enalapril));
        }

        @Test
        void incompleteGuidelines() {
            assertThrows(IncorrectTakingGuidelinesException.class,
                    () -> presc.addLine(enalapril, null, 1));
            assertThrows(IncorrectTakingGuidelinesException.class,
                    () -> presc.addLine(enalapril, new String[]{}, 1));
            assertThrows(IncorrectTakingGuidelinesException.class,
                    () -> presc.addLine(enalapril, new String[]{"BEFOREBREAKFAST", "30", "1", "1"}, 1));
            assertThrows(IncorrectTakingGuidelinesException.class,
                    () -> presc.addLine(enalapril,
                            new String[]{"BEFOREBREAKFAST", "30", "1", "1", "DAY", "i", "extra"}, 1));
            assertThrows(IncorrectTakingGuidelinesException.class,
                    () -> presc.addLine(enalapril, new String[]{"BEFOREBREAKFAST", null, "1", "1", "DAY"}, 1));
        }

        @Test
        void wrongFormat() {
            String[][] wrong = {
                    {"MIDNIGHT", "30", "1", "1", "DAY"},          // unknown day moment
                    {"BEFOREBREAKFAST", "x", "1", "1", "DAY"},    // duration not a number
                    {"BEFOREBREAKFAST", "30", "one", "1", "DAY"}, // dose not a number
                    {"BEFOREBREAKFAST", "30", "1", "", "DAY"},    // empty frequency
                    {"BEFOREBREAKFAST", "30", "1", "1", "YEAR"},  // unknown frequency unit
            };
            for (String[] instruct : wrong)
                assertThrows(IncorrectTakingGuidelinesException.class,
                        () -> presc.addLine(enalapril, instruct, 1));
            assertFalse(presc.containsLine(enalapril));
        }

        @Test
        void nonPositiveValues() {
            String[][] wrong = {
                    {"BEFOREBREAKFAST", "0", "1", "1", "DAY"},
                    {"BEFOREBREAKFAST", "-30", "1", "1", "DAY"},
                    {"BEFOREBREAKFAST", "30", "0", "1", "DAY"},
                    {"BEFOREBREAKFAST", "30", "-1", "1", "DAY"},
                    {"BEFOREBREAKFAST", "30", "1", "0", "DAY"},
                    {"BEFOREBREAKFAST", "30", "1", "-8", "HOUR"},
            };
            for (String[] instruct : wrong)
                assertThrows(IncorrectTakingGuidelinesException.class,
                        () -> presc.addLine(enalapril, instruct, 1));
            assertFalse(presc.containsLine(enalapril));
        }
    }

    @Nested
    class ModifyAndRemove {
        @BeforeEach
        void addLines() throws Exception {
            presc.addLine(enalapril, GUIDELINES, 2);
            presc.addLine(aspirin, GUIDELINES, 1);
        }

        @Test
        void modifyDose() throws Exception {
            presc.modifyDoseInLine(enalapril, 2.5f);
            assertEquals(2.5f, presc.getLine(enalapril).getGuideline().getPosology().getDose());
            assertEquals(1, presc.getLine(aspirin).getGuideline().getPosology().getDose());
        }

        @Test
        void modifyDoseNotInPrescription() throws Exception {
            ProductID other = new ProductID("111111111111");
            assertThrows(ProductNotInPrescriptionException.class,
                    () -> presc.modifyDoseInLine(other, 2));
        }

        @Test
        void modifyDoseNullProduct() {
            assertThrows(ProductNotInPrescriptionException.class,
                    () -> presc.modifyDoseInLine(null, 2));
        }

        @Test
        void removeLine() throws Exception {
            presc.removeLine(enalapril);
            assertFalse(presc.containsLine(enalapril));
            assertNull(presc.getLine(enalapril));
            assertTrue(presc.containsLine(aspirin));
            assertEquals(1, presc.getLines().size());
        }

        @Test
        void removeLineTwice() throws Exception {
            presc.removeLine(enalapril);
            assertThrows(ProductNotInPrescriptionException.class, () -> presc.removeLine(enalapril));
        }

        @Test
        void removeLineNotInPrescription() throws Exception {
            ProductID other = new ProductID("111111111111");
            assertThrows(ProductNotInPrescriptionException.class, () -> presc.removeLine(other));
            assertEquals(2, presc.getLines().size());
        }

        @Test
        void removedProductCanBeAddedAgain() throws Exception {
            presc.removeLine(enalapril);
            presc.addLine(enalapril, GUIDELINES, 5);
            assertEquals(5, presc.getLine(enalapril).getQuantity());
        }

        @Test
        void linesCannotBeModifiedFromOutside() {
            assertThrows(UnsupportedOperationException.class, () -> presc.getLines().clear());
        }
    }

    @Nested
    class SettersAndGetters {
        @Test
        void prescriptionCode() throws Exception {
            ePrescripCode code = new ePrescripCode("1234567890123456");
            presc.setPrescCode(code);
            assertEquals(code, presc.getPrescCode());
        }

        @Test
        void dates() {
            Date now = new Date();
            Date end = new Date(now.getTime() + 30L * 24 * 60 * 60 * 1000);
            presc.setPrescDate(now);
            presc.setEndDate(end);
            assertEquals(now, presc.getPrescDate());
            assertEquals(end, presc.getEndDate());
        }

        @Test
        void eSignature() throws Exception {
            DigitalSignature sign = new DigitalSignature(new byte[]{4, 5, 6});
            presc.seteSign(sign);
            assertEquals(sign, presc.geteSign());
        }
    }
}
