package services;
import data.*;
import exceptions.*;
import medicalconsultation.MedicalHistory;
import medicalconsultation.MedicalPrescription;
import java.net.ConnectException;
import java.time.LocalTime;
import java.util.Date;

public interface MedicalAppointmentsScheduling {
    void getCurrentMedicalScheduling() throws ConnectException;
    void setNextRevision(Date d, LocalTime h, int mSHn, HealthCardID cip, String illness) throws ConnectException, BadMedicalAppointmentException;
}