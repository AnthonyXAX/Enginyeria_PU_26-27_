package medicalconsultation;
import data.*;
import exceptions.*;
import services.*;
import java.net.ConnectException;
import java.time.LocalTime;
import java.util.*;

public class ConsultationTerminal {
    private HealthNationalService hns;
    private MedicalAppointmentsScheduling schedulingService;

    private HealthCardID currentCip;
    private String currentIllness;
    private MedicalHistory currentHistory;
    private MedicalPrescription currentPrescription;
    private MedicalReport lastReport;
    private int doctorMembershipNumber = 12345;

    // Control de precondicions / seqüència (ProceduralException)
    private enum State { CLOSED, REVISION_INITIATED, PRESCRIPTION_EDITION, PRESCRIPTION_ENDED, SIGNED, REVISION_FINISHED }
    private State currentState = State.CLOSED;

    public void setHns(HealthNationalService hns) { this.hns = hns; }
    public void setSchedulingService(MedicalAppointmentsScheduling schedulingService) { this.schedulingService = schedulingService; }

    public void initRevision(HealthCardID cip, String illness) throws ConnectException, HealthCardIDException, AnyCurrentPrescriptionException {
        this.currentCip = cip;
        this.currentIllness = illness;
        this.currentHistory = hns.getMedicalHistory(cip);
        this.currentPrescription = hns.getMedicalPrescription(cip, illness);
        this.currentState = State.REVISION_INITIATED;
    }

    public void getLastDiagnTest() throws MedicalReportCorruptedException {
        if (currentState != State.REVISION_INITIATED) throw new ProceduralException("S'ha d'iniciar la revisió primer");
        try {
            this.lastReport = new MedicalReport(currentCip, doctorMembershipNumber, currentIllness);
        } catch (Exception e) { throw new MedicalReportCorruptedException("Error al generar l'informe"); }
    }

    public void enterDiagnTestAssess(String assessTest) {
        if (currentState != State.REVISION_INITIATED) throw new ProceduralException("Fora de seqüència");
        currentHistory.addMedicalHistoryAnnotations("Test Assessment: " + assessTest);
    }

    public void enterMedicalAssessInHistory(String assess) {
        if (currentState != State.REVISION_INITIATED) throw new ProceduralException("Fora de seqüència");
        currentHistory.addMedicalHistoryAnnotations("Medical Assessment: " + assess);
    }

    public void initMedicalPrescriptionEdition() {
        if (currentState != State.REVISION_INITIATED) throw new ProceduralException("Fora de seqüència");
        currentState = State.PRESCRIPTION_EDITION;
    }

    public void enterMedicineWithGuidelines(ProductID prodID, String[] instruct, int qt) throws ProductAlreadyInPrescriptionException, IncorrectTakingGuidelinesException {
        if (currentState != State.PRESCRIPTION_EDITION) throw new ProceduralException("S'ha d'iniciar l'edició");
        createMedPrescriptionLine(prodID, instruct, qt);
    }

    public void modifyDoseInLine(ProductID prodID, float newDose) throws ProductNotInPrescriptionException {
        if (currentState != State.PRESCRIPTION_EDITION) throw new ProceduralException("Fora de seqüència");
        currentPrescription.modifyDoseInLine(prodID, newDose);
    }

    public void removeLine(ProductID prodID) throws ProductNotInPrescriptionException {
        if (currentState != State.PRESCRIPTION_EDITION) throw new ProceduralException("Fora de seqüència");
        currentPrescription.removeLine(prodID);
    }

    public void confirmDecision(char y) {
        if (y != 'Y' && y != 'y') throw new ProceduralException("Operació cancel·lada");
    }

    public void enterTreatmentEndingDate(Date date) throws IncorrectEndingDateException {
        if (currentState != State.PRESCRIPTION_EDITION) throw new ProceduralException("Fora de seqüència");
        setPrescDateAndEndDate(date);
    }

    public void finishMedicalPrescriptionEdition() {
        if (currentState != State.PRESCRIPTION_EDITION) throw new ProceduralException("Fora de seqüència");
        currentState = State.PRESCRIPTION_ENDED;
    }

    public void stampeeSignature() throws eSignatureException {
        if (currentState != State.PRESCRIPTION_ENDED) throw new ProceduralException("Edició no finalitzada");
        try {
            currentPrescription.setEsig(new DigitalSignature(new byte[]{1,2,3}));
            currentState = State.SIGNED;
        } catch (Exception e) { throw new eSignatureException("Error en firma digital"); }
    }

    public MedicalPrescription sendHistoryAndPrescription() throws ConnectException, HealthCardIDException, AnyCurrentPrescriptionException, IncorrectMedicalPrescriptionException {
        if (currentState != State.SIGNED) throw new ProceduralException("S'ha de firmar prèviament");
        currentPrescription = hns.sendHistoryAndPrescription(currentCip, currentHistory, currentIllness, currentPrescription);
        return currentPrescription;
    }

    public void accessMedicalScheduling() throws ConnectException {
        schedulingService.getCurrentMedicalScheduling();
    }

    public void setNextRevision(Date d, LocalTime h, int mSHn, HealthCardID cip, String ill) throws ConnectException, BadMedicalAppointmentException {
        schedulingService.setNextRevision(d, h, mSHn, cip, ill);
    }

    public void finishRevision() {
        this.currentState = State.CLOSED;
        this.currentCip = null;
        this.currentPrescription = null;
        this.currentHistory = null;
    }

    // -- Internal methods --
    private void createMedPrescriptionLine(ProductID prodID, String[] instruct, int qt) throws ProductAlreadyInPrescriptionException, IncorrectTakingGuidelinesException {
        currentPrescription.addLine(prodID, instruct, qt);
    }

    private void setPrescDateAndEndDate(Date date) throws IncorrectEndingDateException {
        if (date.before(new Date())) throw new IncorrectEndingDateException("Data invàlida (passada)");
        currentPrescription.setPrescDate(new Date());
        currentPrescription.setEndDate(date);
    }
}