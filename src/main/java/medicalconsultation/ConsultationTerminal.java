package medicalconsultation;

import data.DigitalSignature;
import data.HealthCardID;
import data.ProductID;
import exceptions.*;
import services.HealthNationalService;
import services.MedicalAppointmentsScheduling;

import java.net.ConnectException;
import java.time.LocalTime;
import java.util.Date;

public class ConsultationTerminal {

    /** Minimum length of a new treatment period, in days */
    public static final int MIN_TREATMENT_DAYS = 7;

    private static final long DAY_MILLIS = 24L * 60 * 60 * 1000;

    /** Steps of the use case, used to check the preconditions of each input event */
    private enum State {
        IDLE, IN_REVISION, EDITING_PRESCRIPTION, PRESCRIPTION_EDITED,
        SIGNED, VALIDATED, SCHEDULING, SCHEDULED
    }

    // Class members
    private final DigitalSignature doctorSignature;

    private HealthNationalService hns;
    private MedicalAppointmentsScheduling scheduling;
    private MedicalReportProvider reportProvider;

    private State state = State.IDLE;
    private HealthCardID cip;
    private String illness;
    private MedicalHistory hce;
    private MedicalPrescription mPresc;
    private MedicalReport mReport;
    private ProductID pendingRemoval;
    private boolean treatmentPeriodSet;

    // The constructor
    public ConsultationTerminal(DigitalSignature doctorSignature) {
        this.doctorSignature = doctorSignature;
    }

    // Input events

    public void initRevision(HealthCardID cip, String illness)
                throws ConnectException, HealthCardIDException,
            AnyCurrentPrescriptionException {
        MedicalHistory history = hns.getMedicalHistory(cip);
        MedicalPrescription prescription = hns.getMedicalPrescription(cip, illness);
        this.cip = cip;
        this.illness = illness;
        this.hce = history;
        this.mPresc = prescription;
        this.mReport = null;
        this.pendingRemoval = null;
        this.treatmentPeriodSet = false;
        this.state = State.IN_REVISION;
        System.out.println(hce);
        System.out.println(mPresc);
    }

    public void getLastDiagnTest() throws MedicalReportCorruptedException, ProceduralException {
        checkState(State.IN_REVISION, "No revision in progress");
        mReport = reportProvider.getLastMedicalReport(hce, illness);
        System.out.println(mReport);
    }

    public void enterDiagnTestAssess(String assessTest) throws ProceduralException {
        checkState(State.IN_REVISION, "No revision in progress");
        if (mReport == null) throw new ProceduralException("No diagnostic test report opened");
        hce.addMedicalHistoryAnnotations(assessTest);
        System.out.println(hce);
    }

    // Allowed before and during the prescription edition (the contract asks for the latter)
    public void enterMedicalAssessInHistory(String assess) throws ProceduralException {
        if (state != State.IN_REVISION && state != State.EDITING_PRESCRIPTION)
            throw new ProceduralException("No revision in progress");
        hce.addMedicalHistoryAnnotations(assess);
        System.out.println(hce);
    }

    public void initMedicalPrescriptionEdition() throws ProceduralException {
        checkState(State.IN_REVISION, "No revision in progress");
        state = State.EDITING_PRESCRIPTION;
    }

    public void enterMedicineWithGuidelines(ProductID prodID, String[] instruct,
                int qt) throws ProductAlreadyInPrescriptionException,
            IncorrectTakingGuidelinesException, ProceduralException {
        checkEditing();
        createMedPrescriptionLine(prodID, instruct, qt);
        System.out.println(mPresc.getLine(prodID));
    }

    public void modifyDoseInLine(ProductID prodID, float newDose)
                throws ProductNotInPrescriptionException, ProceduralException {
        checkEditing();
        mPresc.modifyDoseInLine(prodID, newDose);
        System.out.println(mPresc.getLine(prodID));
    }

    public void removeLine(ProductID prodID) throws
                ProductNotInPrescriptionException, ProceduralException {
        checkEditing();
        if (!mPresc.containsLine(prodID))
            throw new ProductNotInPrescriptionException(prodID + " not in prescription");
        pendingRemoval = prodID;
        System.out.println("Remove " + prodID + "? (y/n)");
    }

    public void confirmDecision(char y) throws ProceduralException {
        checkEditing();
        if (pendingRemoval == null) return;
        if (y == 'y' || y == 'Y') {
            try {
                mPresc.removeLine(pendingRemoval);
            } catch (ProductNotInPrescriptionException e) {
                throw new IllegalStateException(e);  // checked in removeLine
            }
        }
        pendingRemoval = null;
        System.out.println(mPresc);
    }

    public void enterTreatmentEndingDate(Date date) throws
                IncorrectEndingDateException, ProceduralException {
        checkEditing();
        if (treatmentPeriodSet) throw new ProceduralException("Treatment period already set");
        setPrescDateAndEndDate(date);
        System.out.println(mPresc);
    }

    public void finishMedicalPrescriptionEdition() throws ProceduralException {
        checkEditing();
        pendingRemoval = null;
        state = State.PRESCRIPTION_EDITED;
    }

    public void stampeeSignature() throws eSignatureException, ProceduralException {
        checkState(State.PRESCRIPTION_EDITED, "Prescription not edited yet");
        if (!treatmentPeriodSet) throw new ProceduralException("Treatment period not set");
        if (doctorSignature == null) throw new eSignatureException("Doctor's eSignature not available");
        mPresc.seteSign(doctorSignature);
        state = State.SIGNED;
        System.out.println(mPresc);
    }

    public MedicalPrescription sendHistoryAndPrescription()
                throws ConnectException, HealthCardIDException,
                AnyCurrentPrescriptionException,
                IncorrectMedicalPrescriptionException, ProceduralException {
        checkState(State.SIGNED, "Prescription not signed yet");
        mPresc = hns.sendHistoryAndPrescription(cip, hce, illness, mPresc);
        state = State.VALIDATED;
        System.out.println(mPresc);
        return mPresc;
    }

    public void printMedicalPrescrip() { /* Not required */ }

    public void accessMedicalScheduling() throws ConnectException, ProceduralException {
        if (state != State.VALIDATED && state != State.SCHEDULING)
            throw new ProceduralException("Prescription not validated yet");
        scheduling.getCurrentMedicalScheduling();
        state = State.SCHEDULING;
    }

    public void setNextRevision(Date d, LocalTime h, int mSHn,
                HealthCardID cip, String ill)
                throws ConnectException,
                BadMedicalAppointmentException, ProceduralException {
        checkState(State.SCHEDULING, "Medical scheduling not accessed");
        scheduling.setNextRevision(d, h, mSHn, cip, ill);
        state = State.SCHEDULED;
        System.out.println("Next revision scheduled");
    }

    public void finishRevision() throws ProceduralException {
        checkRevisionInProgress();
        state = State.IDLE;
        cip = null;
        illness = null;
        hce = null;
        mPresc = null;
        mReport = null;
        pendingRemoval = null;
        treatmentPeriodSet = false;
    }

        // internal operations

    private void createMedPrescriptionLine(ProductID prodID,
            String[] instruct, int qt)
            throws ProductAlreadyInPrescriptionException,
            IncorrectTakingGuidelinesException {
        mPresc.addLine(prodID, instruct, qt);
    }

    private void setPrescDateAndEndDate(Date date)
            throws IncorrectEndingDateException {
        Date now = new Date();
        if (date == null) throw new IncorrectEndingDateException("Ending date is null");
        if (date.getTime() < now.getTime() + MIN_TREATMENT_DAYS * DAY_MILLIS)
            throw new IncorrectEndingDateException(
                    "Ending date must be at least " + MIN_TREATMENT_DAYS + " days from today");
        mPresc.setPrescDate(now);
        mPresc.setEndDate(date);
        treatmentPeriodSet = true;
    }

    private void checkState(State expected, String msg) throws ProceduralException {
        if (state != expected) throw new ProceduralException(msg);
    }

    private void checkEditing() throws ProceduralException {
        checkState(State.EDITING_PRESCRIPTION, "No prescription in edition");
    }

    private void checkRevisionInProgress() throws ProceduralException {
        if (state == State.IDLE) throw new ProceduralException("No revision in progress");
    }

    // Getters to observe the state from the tests
    public MedicalHistory getMedicalHistory() { return hce; }
    public MedicalPrescription getMedicalPrescription() { return mPresc; }
    public MedicalReport getMedicalReport() { return mReport; }

    // Setter methods for injecting dependences

    public void setHealthNationalService(HealthNationalService hns) { this.hns = hns; }

    public void setMedicalAppointmentsScheduling(MedicalAppointmentsScheduling scheduling) {
        this.scheduling = scheduling;
    }

    public void setMedicalReportProvider(MedicalReportProvider reportProvider) {
        this.reportProvider = reportProvider;
    }
}
