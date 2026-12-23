package medicalconsultation;

/**
 * Package for the classes involved in the use case Supervise treatment
 */

public class Posology {  // A class that represents the posology of a medicine

    private float dose;

    private float freq;

    private FqUnit freqUnit;

    public Posology (float d, float f, FqUnit u) { // Initializes attributes
        this.dose = d;
        this.freq = f;
        this.freqUnit = u;
    }

    public float getDose() { return dose; }
    public float getFreq() { return freq; }
    public FqUnit getFreqUnit() { return freqUnit; }

    public void setDose(float dose) { this.dose = dose; }
    public void setFreq(float freq) { this.freq = freq; }
    public void setFreqUnit(FqUnit freqUnit) { this.freqUnit = freqUnit; }

    @Override
    public String toString() {
        return "Posology{dose=" + dose + ", freq=" + freq + " " + freqUnit + "}";
    }
}
