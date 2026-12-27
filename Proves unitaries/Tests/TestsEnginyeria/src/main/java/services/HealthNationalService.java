package services;
import data.*;
import exceptions.*;
import medicalconsultation.MedicalHistory;
import medicalconsultation.MedicalPrescription;
import java.net.ConnectException;
import java.time.LocalTime;
import java.util.Date;

public interface HealthNationalService {
    MedicalHistory getMedicalHistory(HealthCardID cip) throws ConnectException, HealthCardIDException;
    MedicalPrescription getMedicalPrescription(HealthCardID cip, String illness) throws ConnectException, HealthCardIDException, AnyCurrentPrescriptionException;
    MedicalPrescription sendHistoryAndPrescription(HealthCardID cip, MedicalHistory hce, String illness, MedicalPrescription mPresc) throws IncorrectMedicalPrescriptionException, HealthCardIDException, AnyCurrentPrescriptionException, ConnectException;
    MedicalPrescription generateTreatmCodeAndRegister(MedicalPrescription ePresc) throws IncorrectMedicalPrescriptionException, HealthCardIDException, AnyCurrentPrescriptionException, ConnectException;
}