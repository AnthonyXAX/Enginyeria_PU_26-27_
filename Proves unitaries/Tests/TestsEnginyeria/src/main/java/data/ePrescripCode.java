package data;
import exceptions.NotInstantiatedException;
import exceptions.HealthCardIDException;
import java.util.Arrays;
import java.util.Objects;

public final class ePrescripCode {
    private final String code;
    public ePrescripCode(String code) throws NotInstantiatedException {
        if (code == null || code.trim().isEmpty()) throw new NotInstantiatedException("Prescription code null/buit");
        this.code = code;
    }
    public String getCode() { return code; }
    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ePrescripCode that = (ePrescripCode) o;
        return code.equals(that.code);
    }
    @Override public int hashCode() { return code.hashCode(); }
}