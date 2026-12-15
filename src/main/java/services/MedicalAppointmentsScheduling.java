package services; // Package for involved services

import data.HealthCardID;
import exceptions.BadMedicalAppointmentException;

import java.net.ConnectException;
import java.time.LocalTime;
import java.util.Date;

public interface MedicalAppointmentsScheduling {

    void getCurrentMedicalScheduling() throws ConnectException;

    void setNextRevision (Date d, LocalTime h, int mShN, HealthCardID cip,
        String illness) throws ConnectException, BadMedicalAppointmentException;
}
