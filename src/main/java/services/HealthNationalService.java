package services; // Package for involved services

import data.HealthCardID;
import exceptions.AnyCurrentPrescriptionException;
import exceptions.HealthCardIDException;
import exceptions.IncorrectMedicalPrescriptionException;
import medicalconsultation.MedicalHistory;
import medicalconsultation.MedicalPrescription;

import java.net.ConnectException;

/**
 * External services for managing and storing ePrescriptions from population and the Agenda
 */
public interface HealthNationalService {

    MedicalHistory getMedicalHistory (HealthCardID cip)
            throws ConnectException, HealthCardIDException;

    MedicalPrescription getMedicalPrescription(HealthCardID cip, String illness)
            throws ConnectException, HealthCardIDException,
            AnyCurrentPrescriptionException;

    MedicalPrescription sendHistoryAndPrescription(HealthCardID cip,
            MedicalHistory hce, String illness, MedicalPrescription mPresc)
            throws IncorrectMedicalPrescriptionException,
            HealthCardIDException, AnyCurrentPrescriptionException,
            ConnectException;

    // Internal operation

    MedicalPrescription generateTreatmCodeAndRegister(MedicalPrescription ePresc)
            throws IncorrectMedicalPrescriptionException,
            HealthCardIDException, AnyCurrentPrescriptionException,
            ConnectException;
}
