package medicalconsultation;

import data.HealthCardID;
import exceptions.IncorrectParametersException;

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
                        throws IncorrectParametersException { /* . . . */ }
        // Makes some inicialization

        // ???   // the getters and setters for some of the class members
}
