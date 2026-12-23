package medicalconsultation;

import data.HealthCardID;
import exceptions.IncorrectParametersException;

public class MedicalHistory {// A class that represents a medical history

    private final HealthCardID cip;  // the CIP of the patient

    private int membShipNumb;  // the membership number of the family doctor

    private String history;   // the diverse annotations in the patient's HCE

    public MedicalHistory (HealthCardID cip, int memberShipNum)
                            throws IncorrectParametersException { /* . . . */ }
        // Makes some inicialization

    public void addMedicalHistoryAnnotations (String annot) { /* . . . */ }
                                // Adds new annotations to the patient history

    public void setNewDoctor (int mshN) { /* . . . */ } // Modifies the family doctor for patient


    //Getters
    public HealthCardID getCip() {
        return cip;
    }
    public int getMembShipNumb() {
        return membShipNumb;
    }
    public String getHistory() {
        return history;
    }
}
