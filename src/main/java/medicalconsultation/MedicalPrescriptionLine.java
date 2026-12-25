package medicalconsultation;

import data.ProductID;

/** A line of a medical prescription: a medicine, its taking guidelines and the quantity */
public class MedicalPrescriptionLine {

    private final ProductID prodID;

    private final TakingGuideline guideline;

    private final int quantity;  // number of packages to buy at the pharmacy

    public MedicalPrescriptionLine(ProductID prodID, TakingGuideline guideline, int quantity) {
        this.prodID = prodID;
        this.guideline = guideline;
        this.quantity = quantity;
    }

    public ProductID getProdID() { return prodID; }
    public TakingGuideline getGuideline() { return guideline; }
    public int getQuantity() { return quantity; }

    @Override
    public String toString() {
        return "Line{" + prodID + ", " + guideline + ", qt=" + quantity + "}";
    }
}
