package medicalconsultation;
import data.*;
import exceptions.*;
import services.*;
import java.net.ConnectException;
import java.time.LocalTime;
import java.util.*;

public class MedicalPrescriptionLine {
    private ProductID productID;
    private String[] instructions;
    private int quantity;
    private float dose; // Simplificació per al modifyDoseInLine

    public MedicalPrescriptionLine(ProductID productID, String[] instructions, int quantity) {
        this.productID = productID; this.instructions = instructions; this.quantity = quantity;
        this.dose = Float.parseFloat(instructions[2]); // Suposem que la dosi ve en la posició 2 de l'array
    }
    public ProductID getProductID() { return productID; }
    public float getDose() { return dose; }
    public void setDose(float dose) { this.dose = dose; }
}