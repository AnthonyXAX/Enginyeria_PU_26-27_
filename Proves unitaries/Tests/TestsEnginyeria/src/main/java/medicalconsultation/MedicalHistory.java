package medicalconsultation;
import data.*;
import exceptions.*;
import services.*;
import java.net.ConnectException;
import java.time.LocalTime;
import java.util.*;

public class MedicalHistory {
    private final HealthCardID cip;
    private int membShipNumb;
    private StringBuilder history;

    public MedicalHistory(HealthCardID cip, int memberShipNum) throws IncorrectParametersException {
        if (cip == null) throw new IncorrectParametersException("CIP null");
        this.cip = cip;
        this.membShipNumb = memberShipNum;
        this.history = new StringBuilder();
    }
    public void addMedicalHistoryAnnotations(String annot) { history.append(annot).append("\n"); }
    public void setNewDoctor(int mshN) { this.membShipNumb = mshN; }
    public HealthCardID getCip() { return cip; }
    public String getHistory() { return history.toString(); }
}