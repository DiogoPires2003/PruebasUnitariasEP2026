package medicalconsultation;

import data.DigitalSignature;
import data.HealthCardID;
import data.ProductID;
import data.ePrescripCode;
import exceptions.IncorrectParametersException;
import exceptions.IncorrectTakingGuidelinesException;
import exceptions.ProductAlreadyInPrescriptionException;
import exceptions.ProductNotInPrescriptionException;

import java.util.Date;

public class MedicalPrescription {// A class that represents medical prescription

    private final HealthCardID cip;  // the healthcard ID of the patient

    private final int membShipNumb;  // the membership number of the family doctor

    private final String illness;    // illness associated

    private ePrescripCode prescCode; // the prescription code

    private Date prescDate;          // the current date

    private Date endDate;            // the ending date for the new treatment

    private DigitalSignature eSign;  // the eSignature of the doctor

    // ???      // Its components, that is, the set of medical prescription lines

    public MedicalPrescription (HealthCardID cip, int mSHn, String ill)
                        throws IncorrectParametersException { /* . . . */ }
        // Makes some inicialization
    public void addLine(ProductID prodID, String[] instruct, int qt)
                        throws ProductAlreadyInPrescriptionException,
            IncorrectTakingGuidelinesException { /* . . . */ }
    public void modifyDoseInLine(ProductID prodID, float newDose)
                        throws ProductNotInPrescriptionException { /* . . . */ }
    public void removeLine(ProductID prodID)
                        throws ProductNotInPrescriptionException { /* . . . */ }

    // ???    // the getters and setters for some of the class members
}
