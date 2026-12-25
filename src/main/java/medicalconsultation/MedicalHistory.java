package medicalconsultation;

import data.HealthCardID;
import exceptions.IncorrectParametersException;

public class MedicalHistory {// A class that represents a medical history

    private final HealthCardID cip;  // the CIP of the patient

    private int membShipNumb;  // the membership number of the family doctor

    private String history;   // the diverse annotations in the patient's HCE

    public MedicalHistory (HealthCardID cip, int memberShipNum)
                            throws IncorrectParametersException {
        if (cip == null) throw new IncorrectParametersException("cip is null");
        if (memberShipNum <= 0)
            throw new IncorrectParametersException("membership number must be positive");
        this.cip = cip;
        this.membShipNumb = memberShipNum;
        this.history = "";
    }

    public void addMedicalHistoryAnnotations (String annot) {
        if (annot == null || annot.isBlank()) return;
        history = history.isEmpty() ? annot : history + "\n" + annot;
    }

    public void setNewDoctor (int mshN) { this.membShipNumb = mshN; }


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

    @Override
    public String toString() {
        return "MedicalHistory{cip=" + cip + ", doctor=" + membShipNumb
                + ", history='" + history + "'}";
    }
}
