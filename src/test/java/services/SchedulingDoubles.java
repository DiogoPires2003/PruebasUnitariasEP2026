package services;

import data.HealthCardID;
import exceptions.BadMedicalAppointmentException;

import java.net.ConnectException;
import java.time.LocalTime;
import java.util.Date;

/**
 * Test doubles for MedicalAppointmentsScheduling.
 * OK is a spy for the success scenario; each failure has its own double.
 */
public final class SchedulingDoubles {

    private SchedulingDoubles() { }

    /** Success scenario: records the calls received. */
    public static class OK implements MedicalAppointmentsScheduling {
        public boolean schedulingAccessed = false;
        public Date date;
        public LocalTime hour;
        public int membShipNumb;
        public HealthCardID cip;
        public String illness;

        @Override
        public void getCurrentMedicalScheduling() throws ConnectException {
            schedulingAccessed = true;
        }

        @Override
        public void setNextRevision(Date d, LocalTime h, int mShN, HealthCardID cip,
                                    String illness)
                throws ConnectException, BadMedicalAppointmentException {
            this.date = d;
            this.hour = h;
            this.membShipNumb = mShN;
            this.cip = cip;
            this.illness = illness;
        }
    }

    /** The network fails in every operation. */
    public static class ConnectFails implements MedicalAppointmentsScheduling {
        @Override
        public void getCurrentMedicalScheduling() throws ConnectException {
            throw new ConnectException("Network failure");
        }

        @Override
        public void setNextRevision(Date d, LocalTime h, int mShN, HealthCardID cip,
                                    String illness) throws ConnectException {
            throw new ConnectException("Network failure");
        }
    }

    /** The agenda is reachable, but the appointment is rejected. */
    public static class BadAppointment extends OK {
        @Override
        public void setNextRevision(Date d, LocalTime h, int mShN, HealthCardID cip,
                                    String illness) throws BadMedicalAppointmentException {
            throw new BadMedicalAppointmentException("Appointment not available");
        }
    }
}
