package medicalconsultation;

import exceptions.IncorrectParametersException;
import exceptions.MedicalReportCorruptedException;

/** Test doubles for MedicalReportProvider */
public final class ReportProviderDoubles {

    private ReportProviderDoubles() { }

    /** Returns a report for the patient of the HCE */
    public static class OK implements MedicalReportProvider {
        @Override
        public MedicalReport getLastMedicalReport(MedicalHistory hce, String illness) {
            try {
                MedicalReport report = new MedicalReport(hce.getCip(), hce.getMembShipNumb(), illness);
                report.setNameTech("Technician");
                report.setResultsAssesm("Glucose levels slightly high");
                return report;
            } catch (IncorrectParametersException e) {
                throw new IllegalStateException(e);
            }
        }
    }

    /** The report file cannot be opened */
    public static class Corrupted implements MedicalReportProvider {
        @Override
        public MedicalReport getLastMedicalReport(MedicalHistory hce, String illness)
                throws MedicalReportCorruptedException {
            throw new MedicalReportCorruptedException("Medical report corrupted");
        }
    }
}
