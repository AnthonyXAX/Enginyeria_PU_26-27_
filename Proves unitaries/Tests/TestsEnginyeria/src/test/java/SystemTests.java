package tests;
import data.*;
import exceptions.*;
import medicalconsultation.*;
import services.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.net.ConnectException;
import java.time.LocalTime;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class SystemTests {

    private static final String VALID_CIP = "1234567890ABCDEF";
    private static final String ILLNESS = "Asma";
    private static final String[] VALID_INSTRUCTIONS = {"", "", "5.0", "", "", ""};
    private static final long ONE_DAY_MS = 86400000L;

    @Mock
    private HealthNationalService hnsMock;
    @Mock
    private MedicalAppointmentsScheduling schedulingMock;

    private ConsultationTerminal terminal;
    private MedicalHistory history;
    private MedicalPrescription presc;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        terminal = new ConsultationTerminal();
        terminal.setHns(hnsMock);
        terminal.setSchedulingService(schedulingMock);
    }

    // --- Helpers ---
    private HealthCardID cip() throws Exception {
        return new HealthCardID(VALID_CIP);
    }

    private Date tomorrow() {
        return new Date(System.currentTimeMillis() + ONE_DAY_MS);
    }

    private Date yesterday() {
        return new Date(System.currentTimeMillis() - ONE_DAY_MS);
    }

    // Inicia una revisió i guarda la HCE i la prescripció retornades pels dobles
    private void startRevision(HealthCardID cip, String illness) throws Exception {
        history = new MedicalHistory(cip, 12345);
        presc = new MedicalPrescription(cip, 12345, illness);
        when(hnsMock.getMedicalHistory(cip)).thenReturn(history);
        when(hnsMock.getMedicalPrescription(cip, illness)).thenReturn(presc);
        terminal.initRevision(cip, illness);
    }

    // Inicia una revisió i entra en l'edició de la prescripció
    private void startEdition() throws Exception {
        startRevision(cip(), ILLNESS);
        terminal.initMedicalPrescriptionEdition();
    }

    // --- Tests Classes DATA (només excepcions) ---
    @Test
    public void testHealthCardIDValid() throws Exception {
        HealthCardID cip = new HealthCardID(VALID_CIP);
        assertEquals(VALID_CIP, cip.getPersonalID());
    }

    @Test
    public void testHealthCardIDInvalid() {
        assertThrows(HealthCardIDException.class, () -> new HealthCardID("SHORT"));
        assertThrows(HealthCardIDException.class, () -> new HealthCardID("1234567890abcdef"));
        assertThrows(NotInstantiatedException.class, () -> new HealthCardID(null));
    }

    @Test
    public void testProductIDInvalid() {
        assertThrows(NotInstantiatedException.class, () -> new ProductID(null));
        assertThrows(IllegalArgumentException.class, () -> new ProductID("12345678901"));
        assertThrows(IllegalArgumentException.class, () -> new ProductID("1234567890123"));
        assertThrows(IllegalArgumentException.class, () -> new ProductID("12345678901A"));
    }

    @Test
    public void testEPrescripCodeInvalid() {
        assertThrows(NotInstantiatedException.class, () -> new ePrescripCode(null));
        assertThrows(NotInstantiatedException.class, () -> new ePrescripCode(""));
        assertThrows(NotInstantiatedException.class, () -> new ePrescripCode("   "));
    }

    @Test
    public void testDigitalSignatureInvalid() {
        assertThrows(NotInstantiatedException.class, () -> new DigitalSignature(null));
        assertThrows(NotInstantiatedException.class, () -> new DigitalSignature(new byte[0]));
    }

    // --- Tests Classes MEDICALCONSULTATION ---
    @Test
    public void testPosology() {
        Posology p = new Posology(500f, 8f, FqUnit.HOUR);
        assertEquals(500f, p.getDose());
        assertEquals(8f, p.getFreq());
        assertEquals(FqUnit.HOUR, p.getFreqUnit());

        p.setDose(250f);
        p.setFreq(12f);
        p.setFreqUnit(FqUnit.DAY);
        assertEquals(250f, p.getDose());
        assertEquals(12f, p.getFreq());
        assertEquals(FqUnit.DAY, p.getFreqUnit());
    }

    @Test
    public void testTakingGuideline() {
        TakingGuideline g = new TakingGuideline(dayMoment.AFTERBREAKFAST, 7f, 500f, 8f, FqUnit.HOUR, "Amb aigua");
        assertEquals(dayMoment.AFTERBREAKFAST, g.getDMoment());
        assertEquals(7f, g.getDuration());
        assertEquals(500f, g.getPosology().getDose());
        assertEquals(8f, g.getPosology().getFreq());
        assertEquals(FqUnit.HOUR, g.getPosology().getFreqUnit());
        assertEquals("Amb aigua", g.getInstructions());

        g.setDMoment(dayMoment.BEFOREDINNER);
        g.setDuration(14f);
        g.setPosology(new Posology(250f, 1f, FqUnit.DAY));
        g.setInstructions("Després de menjar");
        assertEquals(dayMoment.BEFOREDINNER, g.getDMoment());
        assertEquals(14f, g.getDuration());
        assertEquals(250f, g.getPosology().getDose());
        assertEquals("Després de menjar", g.getInstructions());
    }

    @Test
    public void testMedicalHistory() throws Exception {
        assertThrows(IncorrectParametersException.class, () -> new MedicalHistory(null, 12345));

        MedicalHistory h = new MedicalHistory(cip(), 12345);
        assertEquals(VALID_CIP, h.getCip().getPersonalID());
        assertEquals("", h.getHistory());

        h.addMedicalHistoryAnnotations("Primera anotació");
        h.addMedicalHistoryAnnotations("Segona anotació");
        assertEquals("Primera anotació\nSegona anotació\n", h.getHistory());

        h.setNewDoctor(54321);
    }

    @Test
    public void testMedicalPrescriptionInvalidParameters() throws Exception {
        assertThrows(IncorrectParametersException.class, () -> new MedicalPrescription(null, 123, ILLNESS));
        assertThrows(IncorrectParametersException.class, () -> new MedicalPrescription(cip(), 123, null));
    }

    @Test
    public void testMedicalPrescriptionGettersAndSetters() throws Exception {
        HealthCardID cip = cip();
        MedicalPrescription p = new MedicalPrescription(cip, 123, ILLNESS);
        assertEquals(cip, p.getCip());
        assertEquals(123, p.getMembShipNumb());
        assertEquals(ILLNESS, p.getIllness());
        assertNull(p.getPrescCode());
        assertNull(p.getPrescDate());
        assertNull(p.getEndDate());
        assertNull(p.getEsig());

        ePrescripCode code = new ePrescripCode("RX-1");
        Date start = new Date();
        Date end = tomorrow();
        DigitalSignature sig = new DigitalSignature(new byte[]{1, 2, 3});
        p.setPrescCode(code);
        p.setPrescDate(start);
        p.setEndDate(end);
        p.setEsig(sig);
        assertEquals(code, p.getPrescCode());
        assertEquals(start, p.getPrescDate());
        assertEquals(end, p.getEndDate());
        assertEquals(sig, p.getEsig());
    }

    @Test
    public void testAddAndRemovePrescriptionLine() throws Exception {
        MedicalPrescription p = new MedicalPrescription(cip(), 123, ILLNESS);
        ProductID prod = new ProductID("123456789012");
        String[] instructions = {"", "", "10.5", "", "", ""};

        p.addLine(prod, instructions, 2);
        assertTrue(p.getPrescriptionLines().containsKey(prod));

        assertThrows(ProductAlreadyInPrescriptionException.class, () -> p.addLine(prod, instructions, 1));

        p.removeLine(prod);
        assertFalse(p.getPrescriptionLines().containsKey(prod));
    }

    @Test
    public void testAddLineInvalidGuidelines() throws Exception {
        MedicalPrescription p = new MedicalPrescription(cip(), 123, ILLNESS);
        ProductID prod = new ProductID("123456789012");
        assertThrows(IncorrectTakingGuidelinesException.class, () -> p.addLine(prod, null, 1));
        assertThrows(IncorrectTakingGuidelinesException.class, () -> p.addLine(prod, new String[]{"", "10"}, 1));
        assertThrows(IncorrectTakingGuidelinesException.class, () -> p.addLine(prod, new String[]{"", "", "abc"}, 1));
        assertTrue(p.getPrescriptionLines().isEmpty());
    }

    @Test
    public void testModifyDoseInLine() throws Exception {
        MedicalPrescription p = new MedicalPrescription(cip(), 123, ILLNESS);
        ProductID prod = new ProductID("123456789012");
        p.addLine(prod, VALID_INSTRUCTIONS, 1);

        p.modifyDoseInLine(prod, 7.5f);
        assertEquals(7.5f, p.getPrescriptionLines().get(prod).getDose());
        assertEquals(prod, p.getPrescriptionLines().get(prod).getProductID());

        assertThrows(ProductNotInPrescriptionException.class, () -> p.modifyDoseInLine(new ProductID("999999999999"), 1f));
    }

    @Test
    public void testRemoveLineNotInPrescription() throws Exception {
        MedicalPrescription p = new MedicalPrescription(cip(), 123, ILLNESS);
        assertThrows(ProductNotInPrescriptionException.class, () -> p.removeLine(new ProductID("999999999999")));
    }

    @Test
    public void testMedicalReport() throws Exception {
        assertThrows(IncorrectParametersException.class, () -> new MedicalReport(null, 123, ILLNESS));
        assertThrows(IncorrectParametersException.class, () -> new MedicalReport(cip(), 123, null));

        MedicalReport r = new MedicalReport(cip(), 123, ILLNESS);
        assertEquals(VALID_CIP, r.getCip().getPersonalID());
        assertEquals(123, r.getMembShipNumb());
        assertEquals(ILLNESS, r.getIllness());
        assertNull(r.getResultsAssesm());

        r.setNameTech("Tècnic 1");
        r.setResultsAssesm("Normal");
        r.setResultsGraphic("gràfic");
        r.setOtherObserv("Cap");
        assertEquals("Tècnic 1", r.getNameTech());
        assertEquals("Normal", r.getResultsAssesm());
        assertEquals("gràfic", r.getResultsGraphic());
        assertEquals("Cap", r.getOtherObserv());
    }

    // --- Tests CONTROLADOR ConsultationTerminal (dobles de HealthNationalService i MedicalAppointmentsScheduling) ---
    @Test
    public void testSupervisarTratamientoSuccessFlow() throws Exception {
        HealthCardID cip = new HealthCardID(VALID_CIP);
        String illness = "Diabetes";

        // Configuració dels Mocks
        MedicalHistory history = new MedicalHistory(cip, 12345);
        MedicalPrescription presc = new MedicalPrescription(cip, 12345, illness);
        when(hnsMock.getMedicalHistory(cip)).thenReturn(history);
        when(hnsMock.getMedicalPrescription(cip, illness)).thenReturn(presc);
        when(hnsMock.sendHistoryAndPrescription(eq(cip), any(), eq(illness), any())).thenReturn(presc);

        // Pas 1: Inici revisió
        terminal.initRevision(cip, illness);

        // Pas 2: Prova diagnòstica i valoració
        terminal.getLastDiagnTest();
        terminal.enterDiagnTestAssess("Resultats estables");
        terminal.enterMedicalAssessInHistory("El pacient evoluciona favorablement");

        // Pas 3: Edició Prescripció
        terminal.initMedicalPrescriptionEdition();
        ProductID prod = new ProductID("123456789012");
        String[] instructions = {"", "", "5.0", "", "", ""};
        terminal.enterMedicineWithGuidelines(prod, instructions, 1);

        // Prova de data de finalització (demà)
        Date tomorrow = new Date(System.currentTimeMillis() + ONE_DAY_MS);
        terminal.enterTreatmentEndingDate(tomorrow);

        terminal.finishMedicalPrescriptionEdition();

        // Pas 4: Firmar i Enviar
        terminal.stampeeSignature();
        terminal.sendHistoryAndPrescription();

        // Pas 5: Programar Agenda
        terminal.accessMedicalScheduling();
        terminal.setNextRevision(tomorrow, LocalTime.of(10, 0), 12345, cip, illness);

        // Finalitzar
        terminal.finishRevision();

        // Verificacions Mockito
        verify(hnsMock, times(1)).getMedicalHistory(cip);
        verify(hnsMock, times(1)).sendHistoryAndPrescription(eq(cip), any(), eq(illness), any());
        verify(schedulingMock, times(1)).setNextRevision(eq(tomorrow), eq(LocalTime.of(10, 0)), eq(12345), eq(cip), eq(illness));
    }

    @Test
    public void testProceduralExceptionWhenCallingOutOfOrder() throws Exception {
        // Intente entrar una data de finalització abans d'iniciar la revisió
        assertThrows(ProceduralException.class, () -> terminal.enterTreatmentEndingDate(new Date()));

        // Iniciar revisió
        HealthCardID cip = new HealthCardID(VALID_CIP);
        when(hnsMock.getMedicalHistory(cip)).thenReturn(new MedicalHistory(cip, 123));
        when(hnsMock.getMedicalPrescription(cip, ILLNESS)).thenReturn(new MedicalPrescription(cip, 123, ILLNESS));

        terminal.initRevision(cip, ILLNESS);

        // Intentar firmar abans de tancar l'edició llançarà excepció
        assertThrows(ProceduralException.class, () -> terminal.stampeeSignature());
    }

    @Test
    public void testInitRevisionPropagatesConnectException() throws Exception {
        HealthCardID cip = cip();
        when(hnsMock.getMedicalHistory(cip)).thenThrow(new ConnectException());
        assertThrows(ConnectException.class, () -> terminal.initRevision(cip, ILLNESS));
    }

    @Test
    public void testInitRevisionPropagatesHealthCardIDException() throws Exception {
        HealthCardID cip = cip();
        when(hnsMock.getMedicalPrescription(cip, ILLNESS)).thenThrow(new HealthCardIDException("CIP no vàlid"));
        assertThrows(HealthCardIDException.class, () -> terminal.initRevision(cip, ILLNESS));
    }

    @Test
    public void testGetLastDiagnTestRequiresRevision() {
        assertThrows(ProceduralException.class, () -> terminal.getLastDiagnTest());
    }

    @Test
    public void testGetLastDiagnTestOk() throws Exception {
        startRevision(cip(), ILLNESS);
        terminal.getLastDiagnTest();
    }

    @Test
    public void testGetLastDiagnTestCorruptedReport() throws Exception {
        HealthCardID cip = cip();
        when(hnsMock.getMedicalHistory(cip)).thenReturn(new MedicalHistory(cip, 12345));
        terminal.initRevision(cip, null); // sense malaltia no es pot generar l'informe
        assertThrows(MedicalReportCorruptedException.class, () -> terminal.getLastDiagnTest());
    }

    @Test
    public void testAssessmentsRequireRevision() {
        assertThrows(ProceduralException.class, () -> terminal.enterDiagnTestAssess("Resultats"));
        assertThrows(ProceduralException.class, () -> terminal.enterMedicalAssessInHistory("Valoració"));
    }

    @Test
    public void testAssessmentsRecordedInHistory() throws Exception {
        startRevision(cip(), ILLNESS);
        terminal.getLastDiagnTest();
        terminal.enterDiagnTestAssess("Resultats estables");
        terminal.enterMedicalAssessInHistory("Evolució favorable");
        assertEquals("Test Assessment: Resultats estables\nMedical Assessment: Evolució favorable\n", history.getHistory());
    }

    @Test
    public void testAssessmentsRejectedDuringEdition() throws Exception {
        startEdition();
        assertThrows(ProceduralException.class, () -> terminal.enterDiagnTestAssess("Resultats"));
        assertThrows(ProceduralException.class, () -> terminal.enterMedicalAssessInHistory("Valoració"));
    }

    @Test
    public void testInitEditionRequiresRevisionAndIsNotRepeatable() throws Exception {
        assertThrows(ProceduralException.class, () -> terminal.initMedicalPrescriptionEdition());

        startRevision(cip(), ILLNESS);
        terminal.initMedicalPrescriptionEdition();
        assertThrows(ProceduralException.class, () -> terminal.initMedicalPrescriptionEdition());
    }

    @Test
    public void testEditionOperationsRequireEditionState() throws Exception {
        ProductID prod = new ProductID("123456789012");
        assertThrows(ProceduralException.class, () -> terminal.enterMedicineWithGuidelines(prod, VALID_INSTRUCTIONS, 1));
        assertThrows(ProceduralException.class, () -> terminal.modifyDoseInLine(prod, 1f));
        assertThrows(ProceduralException.class, () -> terminal.removeLine(prod));
        assertThrows(ProceduralException.class, () -> terminal.enterTreatmentEndingDate(new Date()));
        assertThrows(ProceduralException.class, () -> terminal.finishMedicalPrescriptionEdition());
    }

    @Test
    public void testEnterMedicineErrors() throws Exception {
        startEdition();
        ProductID prod = new ProductID("123456789012");
        terminal.enterMedicineWithGuidelines(prod, VALID_INSTRUCTIONS, 1);

        assertThrows(ProductAlreadyInPrescriptionException.class, () -> terminal.enterMedicineWithGuidelines(prod, VALID_INSTRUCTIONS, 2));
        assertThrows(IncorrectTakingGuidelinesException.class, () -> terminal.enterMedicineWithGuidelines(new ProductID("999999999999"), new String[]{"", ""}, 1));
        assertTrue(presc.getPrescriptionLines().containsKey(prod));
    }

    @Test
    public void testModifyAndRemoveLineInEdition() throws Exception {
        startEdition();
        ProductID prod = new ProductID("123456789012");
        terminal.enterMedicineWithGuidelines(prod, VALID_INSTRUCTIONS, 1);

        terminal.modifyDoseInLine(prod, 2.5f);
        assertEquals(2.5f, presc.getPrescriptionLines().get(prod).getDose());

        terminal.removeLine(prod);
        assertFalse(presc.getPrescriptionLines().containsKey(prod));
        assertThrows(ProductNotInPrescriptionException.class, () -> terminal.removeLine(prod));
        assertThrows(ProductNotInPrescriptionException.class, () -> terminal.modifyDoseInLine(prod, 1f));
    }

    @Test
    public void testConfirmDecision() {
        terminal.confirmDecision('Y');
        terminal.confirmDecision('y');
        assertThrows(ProceduralException.class, () -> terminal.confirmDecision('n'));
    }

    @Test
    public void testTreatmentEndingDate() throws Exception {
        startEdition();
        assertThrows(IncorrectEndingDateException.class, () -> terminal.enterTreatmentEndingDate(yesterday()));
        assertNull(presc.getEndDate());

        Date future = tomorrow();
        terminal.enterTreatmentEndingDate(future);
        assertEquals(future, presc.getEndDate());
        assertNotNull(presc.getPrescDate());
    }

    @Test
    public void testFinishEditionRequiresEdition() {
        assertThrows(ProceduralException.class, () -> terminal.finishMedicalPrescriptionEdition());
    }

    @Test
    public void testSignatureRequiresFinishedEdition() throws Exception {
        startEdition();
        assertThrows(ProceduralException.class, () -> terminal.stampeeSignature());

        terminal.finishMedicalPrescriptionEdition();
        terminal.stampeeSignature();
        assertNotNull(presc.getEsig());
    }

    @Test
    public void testSendRequiresSignature() throws Exception {
        startEdition();
        terminal.finishMedicalPrescriptionEdition();
        assertThrows(ProceduralException.class, () -> terminal.sendHistoryAndPrescription());
        verify(hnsMock, never()).sendHistoryAndPrescription(any(), any(), any(), any());
    }

    @Test
    public void testSendHistoryAndPrescriptionReturnsRegisteredPrescription() throws Exception {
        startEdition();
        terminal.finishMedicalPrescriptionEdition();
        terminal.stampeeSignature();

        MedicalPrescription registered = new MedicalPrescription(cip(), 12345, ILLNESS);
        when(hnsMock.sendHistoryAndPrescription(any(), any(), any(), any())).thenReturn(registered);
        assertSame(registered, terminal.sendHistoryAndPrescription());
        verify(hnsMock).sendHistoryAndPrescription(eq(cip()), eq(history), eq(ILLNESS), eq(presc));
    }

    @Test
    public void testSendHistoryAndPrescriptionPropagatesServiceError() throws Exception {
        startEdition();
        terminal.finishMedicalPrescriptionEdition();
        terminal.stampeeSignature();

        when(hnsMock.sendHistoryAndPrescription(any(), any(), any(), any()))
                .thenThrow(new IncorrectMedicalPrescriptionException("Recepta no vàlida"));
        assertThrows(IncorrectMedicalPrescriptionException.class, () -> terminal.sendHistoryAndPrescription());
    }

    @Test
    public void testAccessSchedulingPropagatesConnectException() throws Exception {
        doThrow(new ConnectException()).when(schedulingMock).getCurrentMedicalScheduling();
        assertThrows(ConnectException.class, () -> terminal.accessMedicalScheduling());
    }

    @Test
    public void testSetNextRevisionPropagatesBadAppointment() throws Exception {
        doThrow(new BadMedicalAppointmentException("Data de revisió no vàlida"))
                .when(schedulingMock).setNextRevision(any(), any(), anyInt(), any(), any());
        assertThrows(BadMedicalAppointmentException.class,
                () -> terminal.setNextRevision(tomorrow(), LocalTime.of(10, 0), 12345, cip(), ILLNESS));
    }

    @Test
    public void testFinishRevisionClosesTerminal() throws Exception {
        startEdition();
        terminal.finishMedicalPrescriptionEdition();
        terminal.stampeeSignature();
        terminal.finishRevision();

        assertThrows(ProceduralException.class, () -> terminal.initMedicalPrescriptionEdition());
        assertThrows(ProceduralException.class, () -> terminal.sendHistoryAndPrescription());
    }
}
