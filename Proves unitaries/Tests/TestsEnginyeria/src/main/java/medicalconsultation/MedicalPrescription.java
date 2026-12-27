package medicalconsultation;
import data.*;
import exceptions.*;
import services.*;
import java.net.ConnectException;
import java.time.LocalTime;
import java.util.*;

public class MedicalPrescription {
    private final HealthCardID cip;
    private final int membShipNumb;
    private final String illness;
    private ePrescripCode prescCode;
    private Date prescDate;
    private Date endDate;
    private DigitalSignature eSign;
    private Map<ProductID, MedicalPrescriptionLine> prescriptionLines;

    public MedicalPrescription(HealthCardID cip, int mSHn, String ill) throws IncorrectParametersException {
        if (cip == null || ill == null) throw new IncorrectParametersException("Paràmetres incorrectes");
        this.cip = cip; this.membShipNumb = mSHn; this.illness = ill;
        this.prescriptionLines = new HashMap<>();
    }

    public void addLine(ProductID prodID, String[] instruct, int qt) throws ProductAlreadyInPrescriptionException, IncorrectTakingGuidelinesException {
        if (prescriptionLines.containsKey(prodID)) throw new ProductAlreadyInPrescriptionException("Producte ja existeix");
        if (instruct == null || instruct.length < 3) throw new IncorrectTakingGuidelinesException("Instruccions invàlides");
        try {
            prescriptionLines.put(prodID, new MedicalPrescriptionLine(prodID, instruct, qt));
        } catch (NumberFormatException e) {
            throw new IncorrectTakingGuidelinesException("La dosi ha de ser numèrica");
        }
    }
    public void modifyDoseInLine(ProductID prodID, float newDose) throws ProductNotInPrescriptionException {
        if (!prescriptionLines.containsKey(prodID)) throw new ProductNotInPrescriptionException("No existeix");
        prescriptionLines.get(prodID).setDose(newDose);
    }
    public void removeLine(ProductID prodID) throws ProductNotInPrescriptionException {
        if (prescriptionLines.remove(prodID) == null) throw new ProductNotInPrescriptionException("No existeix");
    }

    public HealthCardID getCip() { return cip; }
    public int getMembShipNumb() { return membShipNumb; }
    public String getIllness() { return illness; }
    public ePrescripCode getPrescCode() { return prescCode; }
    public void setPrescCode(ePrescripCode prescCode) { this.prescCode = prescCode; }
    public Date getPrescDate() { return prescDate; }
    public void setPrescDate(Date prescDate) { this.prescDate = prescDate; }
    public Date getEndDate() { return endDate; }
    public void setEndDate(Date endDate) { this.endDate = endDate; }
    public DigitalSignature getEsig() { return eSign; }
    public void setEsig(DigitalSignature eSign) { this.eSign = eSign; }
    public Map<ProductID, MedicalPrescriptionLine> getPrescriptionLines() { return prescriptionLines; }
}