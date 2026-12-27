package services;

import data.HealthCardID;
import data.ePrescripCode;
import exceptions.AnyCurrentPrescriptionException;
import exceptions.HealthCardIDException;
import exceptions.IncorrectMedicalPrescriptionException;
import medicalconsultation.MedicalHistory;
import medicalconsultation.MedicalPrescription;

import java.net.ConnectException;

/**
 * Test doubles for HealthNationalService.
 * OK is a stub + spy for the success scenario; every other double extends it and
 * makes a single operation fail, so each failure scenario has its own double.
 */
public final class HNSDoubles {

    private HNSDoubles() { }

    /** Success scenario: returns the preset history/prescription and records what was sent. */
    public static class OK implements HealthNationalService {
        /** Treatment code assigned when no registered prescription is given */
        public static final String TREATMENT_CODE = "9999000011112222";

        private final MedicalHistory history;
        private final MedicalPrescription prescription;
        private final MedicalPrescription registeredPrescription;

        // Spy data
        public HealthCardID sentCip;
        public MedicalHistory sentHistory;
        public String sentIllness;
        public MedicalPrescription sentPrescription;

        /**
         * @param registeredPrescription the prescription returned by the HNS once
         *        the treatment code has been generated (null: the one sent, with
         *        TREATMENT_CODE assigned)
         */
        public OK(MedicalHistory history, MedicalPrescription prescription,
                  MedicalPrescription registeredPrescription) {
            this.history = history;
            this.prescription = prescription;
            this.registeredPrescription = registeredPrescription;
        }

        public OK(MedicalHistory history, MedicalPrescription prescription) {
            this(history, prescription, null);
        }

        @Override
        public MedicalHistory getMedicalHistory(HealthCardID cip)
                throws ConnectException, HealthCardIDException {
            return history;
        }

        @Override
        public MedicalPrescription getMedicalPrescription(HealthCardID cip, String illness)
                throws ConnectException, HealthCardIDException,
                AnyCurrentPrescriptionException {
            return prescription;
        }

        @Override
        public MedicalPrescription sendHistoryAndPrescription(HealthCardID cip,
                MedicalHistory hce, String illness, MedicalPrescription mPresc)
                throws IncorrectMedicalPrescriptionException, HealthCardIDException,
                AnyCurrentPrescriptionException, ConnectException {
            sentCip = cip;
            sentHistory = hce;
            sentIllness = illness;
            sentPrescription = mPresc;
            return generateTreatmCodeAndRegister(mPresc);
        }

        @Override
        public MedicalPrescription generateTreatmCodeAndRegister(MedicalPrescription ePresc)
                throws IncorrectMedicalPrescriptionException, HealthCardIDException,
                AnyCurrentPrescriptionException, ConnectException {
            if (registeredPrescription != null) return registeredPrescription;
            try {
                ePresc.setPrescCode(new ePrescripCode(TREATMENT_CODE));
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
            return ePresc;
        }
    }

    // ---------- Failures while downloading (initRevision) ----------

    public static class HistoryConnectFails extends OK {
        public HistoryConnectFails() { super(null, null); }
        @Override
        public MedicalHistory getMedicalHistory(HealthCardID cip) throws ConnectException {
            throw new ConnectException("Network failure");
        }
    }

    public static class HistoryUnknownCip extends OK {
        public HistoryUnknownCip() { super(null, null); }
        @Override
        public MedicalHistory getMedicalHistory(HealthCardID cip) throws HealthCardIDException {
            throw new HealthCardIDException("Patient not registered in the HNS");
        }
    }

    public static class PrescriptionConnectFails extends OK {
        public PrescriptionConnectFails(MedicalHistory history) { super(history, null); }
        @Override
        public MedicalPrescription getMedicalPrescription(HealthCardID cip, String illness)
                throws ConnectException {
            throw new ConnectException("Network failure");
        }
    }

    public static class PrescriptionUnknownCip extends OK {
        public PrescriptionUnknownCip(MedicalHistory history) { super(history, null); }
        @Override
        public MedicalPrescription getMedicalPrescription(HealthCardID cip, String illness)
                throws HealthCardIDException {
            throw new HealthCardIDException("Patient not registered in the HNS");
        }
    }

    public static class NoCurrentPrescription extends OK {
        public NoCurrentPrescription(MedicalHistory history) { super(history, null); }
        @Override
        public MedicalPrescription getMedicalPrescription(HealthCardID cip, String illness)
                throws AnyCurrentPrescriptionException {
            throw new AnyCurrentPrescriptionException("No active prescription for " + illness);
        }
    }

    // ---------- Failures while sending (sendHistoryAndPrescription) ----------

    public static class SendConnectFails extends OK {
        public SendConnectFails(MedicalHistory h, MedicalPrescription p) { super(h, p); }
        @Override
        public MedicalPrescription sendHistoryAndPrescription(HealthCardID cip,
                MedicalHistory hce, String illness, MedicalPrescription mPresc)
                throws ConnectException {
            throw new ConnectException("Network failure");
        }
    }

    public static class SendUnknownCip extends OK {
        public SendUnknownCip(MedicalHistory h, MedicalPrescription p) { super(h, p); }
        @Override
        public MedicalPrescription sendHistoryAndPrescription(HealthCardID cip,
                MedicalHistory hce, String illness, MedicalPrescription mPresc)
                throws HealthCardIDException {
            throw new HealthCardIDException("Patient not registered in the HNS");
        }
    }

    public static class SendNoCurrentPrescription extends OK {
        public SendNoCurrentPrescription(MedicalHistory h, MedicalPrescription p) { super(h, p); }
        @Override
        public MedicalPrescription sendHistoryAndPrescription(HealthCardID cip,
                MedicalHistory hce, String illness, MedicalPrescription mPresc)
                throws AnyCurrentPrescriptionException {
            throw new AnyCurrentPrescriptionException("No active prescription for " + illness);
        }
    }

    public static class SendIncorrectPrescription extends OK {
        public SendIncorrectPrescription(MedicalHistory h, MedicalPrescription p) { super(h, p); }
        @Override
        public MedicalPrescription generateTreatmCodeAndRegister(MedicalPrescription ePresc)
                throws IncorrectMedicalPrescriptionException {
            throw new IncorrectMedicalPrescriptionException("The HNS cannot validate the prescription");
        }
    }
}
