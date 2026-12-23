package medicalconsultation;

import exceptions.MedicalReportCorruptedException;

/** Gives access to the file with the results of the last diagnostic test linked to a HCE */
public interface MedicalReportProvider {

    MedicalReport getLastMedicalReport(MedicalHistory hce, String illness)
            throws MedicalReportCorruptedException;
}
