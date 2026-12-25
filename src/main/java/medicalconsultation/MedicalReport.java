package medicalconsultation;

import data.HealthCardID;
import exceptions.IncorrectParametersException;

import java.awt.Graphics;

public class MedicalReport {  // A class that represents a medical report

    private final HealthCardID cip;  // the healthcard ID of the patient

    private String nameTech;  // The name of the technician who realize the test

    private final int membShipNumb;  // the membership number of the family
                                     // doctor who asked for the diagnostic test

    private final String illness;    // illness associated

    private String resultsAssesm; // laboratory technician's textual assessments

    private Graphics resultsGraphic; // Graphic information regarding the medical
                                     // test, to be added optionally
    private String otherObserv;      // Other proper observations

    public MedicalReport (HealthCardID cip, int mSHn, String ill)
                        throws IncorrectParametersException {
        if (cip == null) throw new IncorrectParametersException("cip is null");
        if (mSHn <= 0) throw new IncorrectParametersException("membership number must be positive");
        if (ill == null || ill.isBlank()) throw new IncorrectParametersException("illness is empty");
        this.cip = cip;
        this.membShipNumb = mSHn;
        this.illness = ill;
    }

    // Getters and setters
    public HealthCardID getCip() { return cip; }
    public int getMembShipNumb() { return membShipNumb; }
    public String getIllness() { return illness; }
    public String getNameTech() { return nameTech; }
    public String getResultsAssesm() { return resultsAssesm; }
    public Graphics getResultsGraphic() { return resultsGraphic; }
    public String getOtherObserv() { return otherObserv; }

    public void setNameTech(String nameTech) { this.nameTech = nameTech; }
    public void setResultsAssesm(String resultsAssesm) { this.resultsAssesm = resultsAssesm; }
    public void setResultsGraphic(Graphics resultsGraphic) { this.resultsGraphic = resultsGraphic; }
    public void setOtherObserv(String otherObserv) { this.otherObserv = otherObserv; }

    @Override
    public String toString() {
        return "MedicalReport{cip=" + cip + ", illness='" + illness + "', technician='" + nameTech
                + "', results='" + resultsAssesm + "', observations='" + otherObserv + "'}";
    }
}
