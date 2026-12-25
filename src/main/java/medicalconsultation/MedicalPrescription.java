package medicalconsultation;

import data.DigitalSignature;
import data.HealthCardID;
import data.ProductID;
import data.ePrescripCode;
import exceptions.IncorrectParametersException;
import exceptions.IncorrectTakingGuidelinesException;
import exceptions.ProductAlreadyInPrescriptionException;
import exceptions.ProductNotInPrescriptionException;

import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class MedicalPrescription {// A class that represents medical prescription

    private final HealthCardID cip;  // the healthcard ID of the patient

    private final int membShipNumb;  // the membership number of the family doctor

    private final String illness;    // illness associated

    private ePrescripCode prescCode; // the prescription code

    private Date prescDate;          // the current date

    private Date endDate;            // the ending date for the new treatment

    private DigitalSignature eSign;  // the eSignature of the doctor

    // Its components: indexed by product, so lines are found directly when modifying/removing
    private final Map<ProductID, MedicalPrescriptionLine> lines = new HashMap<>();

    public MedicalPrescription (HealthCardID cip, int mSHn, String ill)
                        throws IncorrectParametersException {
        if (cip == null) throw new IncorrectParametersException("cip is null");
        if (mSHn <= 0) throw new IncorrectParametersException("membership number must be positive");
        if (ill == null || ill.isBlank()) throw new IncorrectParametersException("illness is empty");
        this.cip = cip;
        this.membShipNumb = mSHn;
        this.illness = ill;
    }

    /**
     * @param instruct {dayMoment, duration, dose, freq, freqUnit[, instructions]}
     */
    public void addLine(ProductID prodID, String[] instruct, int qt)
                        throws ProductAlreadyInPrescriptionException,
            IncorrectTakingGuidelinesException {
        if (prodID == null) throw new IncorrectTakingGuidelinesException("product is null");
        if (lines.containsKey(prodID))
            throw new ProductAlreadyInPrescriptionException(prodID + " already in prescription");
        if (qt <= 0) throw new IncorrectTakingGuidelinesException("quantity must be positive");
        lines.put(prodID, new MedicalPrescriptionLine(prodID, parseGuideline(instruct), qt));
    }

    public void modifyDoseInLine(ProductID prodID, float newDose)
                        throws ProductNotInPrescriptionException {
        findLine(prodID).getGuideline().getPosology().setDose(newDose);
    }

    public void removeLine(ProductID prodID)
                        throws ProductNotInPrescriptionException {
        findLine(prodID);
        lines.remove(prodID);
    }

    private MedicalPrescriptionLine findLine(ProductID prodID)
                        throws ProductNotInPrescriptionException {
        MedicalPrescriptionLine line = lines.get(prodID);
        if (line == null)
            throw new ProductNotInPrescriptionException(prodID + " not in prescription");
        return line;
    }

    private static TakingGuideline parseGuideline(String[] instruct)
                        throws IncorrectTakingGuidelinesException {
        if (instruct == null || instruct.length < 5 || instruct.length > 6)
            throw new IncorrectTakingGuidelinesException("incomplete taking guidelines");
        try {
            dayMoment moment = dayMoment.valueOf(instruct[0].trim().toUpperCase());
            float duration = Float.parseFloat(instruct[1].trim());
            float dose = Float.parseFloat(instruct[2].trim());
            float freq = Float.parseFloat(instruct[3].trim());
            FqUnit unit = FqUnit.valueOf(instruct[4].trim().toUpperCase());
            if (duration <= 0 || dose <= 0 || freq <= 0)
                throw new IncorrectTakingGuidelinesException("values must be positive");
            String instructions = instruct.length == 6 ? instruct[5] : null;
            return new TakingGuideline(moment, duration, dose, freq, unit, instructions);
        } catch (IllegalArgumentException | NullPointerException e) {
            // NumberFormatException is an IllegalArgumentException
            throw new IncorrectTakingGuidelinesException("wrong taking guidelines format");
        }
    }

    // Getters and setters
    public HealthCardID getCip() { return cip; }
    public int getMembShipNumb() { return membShipNumb; }
    public String getIllness() { return illness; }
    public ePrescripCode getPrescCode() { return prescCode; }
    public Date getPrescDate() { return prescDate; }
    public Date getEndDate() { return endDate; }
    public DigitalSignature geteSign() { return eSign; }

    public void setPrescCode(ePrescripCode prescCode) { this.prescCode = prescCode; }
    public void setPrescDate(Date prescDate) { this.prescDate = prescDate; }
    public void setEndDate(Date endDate) { this.endDate = endDate; }
    public void seteSign(DigitalSignature eSign) { this.eSign = eSign; }

    public MedicalPrescriptionLine getLine(ProductID prodID) { return lines.get(prodID); }
    public boolean containsLine(ProductID prodID) { return lines.containsKey(prodID); }
    public Collection<MedicalPrescriptionLine> getLines() {
        return Collections.unmodifiableCollection(lines.values());
    }

    @Override
    public String toString() {
        return "MedicalPrescription{cip=" + cip + ", illness='" + illness + "', code=" + prescCode
                + ", from=" + prescDate + ", to=" + endDate + ", lines=" + lines.values() + "}";
    }
}
