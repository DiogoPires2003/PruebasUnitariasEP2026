package medicalconsultation;

import data.HealthCardID;
import data.ProductID;
import exceptions.*;

import java.net.ConnectException;
import java.time.LocalTime;
import java.util.Date;

public class ConsultationTerminal {

    // ??? // Class members

    // ??? // The constructor/s

    // Input events

    public void initRevision(HealthCardID cip, String illness)
                throws ConnectException, HealthCardIDException,
            AnyCurrentPrescriptionException { /* . . . */ }

    // En el enunciado aparece como: getLastDiagnTest(){ . . . } throws MedicalReportCorruptedException;
    public void getLastDiagnTest() throws MedicalReportCorruptedException { /* . . . */ }

    public void enterDiagnTestAssess(String assessTest) { /* . . . */ };

    public void enterMedicalAssessInHistory(String assess) { /* . . . */ };

    public void initMedicalPrescriptionEdition() { /* . . . */ };

    public void enterMedicineWithGuidelines(ProductID prodID, String[] instruct,
                int qt) throws ProductAlreadyInPrescriptionException,
            IncorrectTakingGuidelinesException { /* . . . */ }

    public void modifyDoseInLine(ProductID prodID, float newDose)
                throws ProductNotInPrescriptionException { /* . . . */ }

    public void removeLine(ProductID prodID) throws
                ProductNotInPrescriptionException { /* . . . */ }

    public void confirmDecision(char y) { /* . . . */ }

    public void enterTreatmentEndingDate(Date date) throws
                IncorrectEndingDateException { /* . . . */ }

    public void finishMedicalPrescriptionEdition() { /* . . . */ }

    public void stampeeSignature()throws eSignatureException { /* . . . */ }

    public MedicalPrescription sendHistoryAndPrescription()
                throws ConnectException, HealthCardIDException,
                AnyCurrentPrescriptionException,
                IncorrectMedicalPrescriptionException { /* . . . */ }

    public void printMedicalPrescrip()throws printingException { /* . . . */ }

    public void accessMedicalScheduling()throws ConnectException { /* . . . */ }

    public void setNextRevision(Date d, LocalTime h, int mSHn,
                HealthCardID cip, String ill)
                throws ConnectException,
                BadMedicalAppointmentException { /* . . . */ }

    public void finishRevision() { /* . . . */ }

        // internal operations

    private void createMedPrescriptionLine(ProductID prodID,
            String[] instruct, int qt)
            throws ProductAlreadyInPrescriptionException,
            IncorrectTakingGuidelinesException { /* . . . */ }

    private void setPrescDateAndEndDate(Date date)
            throws IncorrectEndingDateException { /* . . . */ }

    // (. . .) // Setter methods for injecting dependences

}
