package medicalconsultation;
import data.*;
import exceptions.*;
import services.*;
import java.net.ConnectException;
import java.time.LocalTime;
import java.util.*;

public class MedicalReport {
    private final HealthCardID cip;
    private String nameTech;
    private final int membShipNumb;
    private final String illness;
    private String resultsAssesm;
    private Object resultsGraphic; // Usat Object per evitar dependències de llibreries UI (Graphics)
    private String otherObserv;

    public MedicalReport(HealthCardID cip, int mSHn, String ill) throws IncorrectParametersException {
        if (cip == null || ill == null) throw new IncorrectParametersException("Paràmetres incorrectes");
        this.cip = cip; this.membShipNumb = mSHn; this.illness = ill;
    }
    public HealthCardID getCip() { return cip; }
    public String getNameTech() { return nameTech; }
    public void setNameTech(String nameTech) { this.nameTech = nameTech; }
    public int getMembShipNumb() { return membShipNumb; }
    public String getIllness() { return illness; }
    public String getResultsAssesm() { return resultsAssesm; }
    public void setResultsAssesm(String resultsAssesm) { this.resultsAssesm = resultsAssesm; }
    public Object getResultsGraphic() { return resultsGraphic; }
    public void setResultsGraphic(Object resultsGraphic) { this.resultsGraphic = resultsGraphic; }
    public String getOtherObserv() { return otherObserv; }
    public void setOtherObserv(String otherObserv) { this.otherObserv = otherObserv; }
}