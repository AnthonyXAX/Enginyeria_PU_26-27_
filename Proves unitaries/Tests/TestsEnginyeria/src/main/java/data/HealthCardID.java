package data;
import exceptions.NotInstantiatedException;
import exceptions.HealthCardIDException;
import java.util.Arrays;
import java.util.Objects;

public final class HealthCardID {
    private final String personalID;

    public HealthCardID(String code) throws HealthCardIDException, NotInstantiatedException {
        if (code == null) throw new NotInstantiatedException("El codi no pot ser null");
        if (!code.matches("^[A-Z0-9]{16}$")) throw new HealthCardIDException("El CIP ha de tenir 16 caràcters alfanumèrics");
        this.personalID = code;
    }
    public String getPersonalID() { return personalID; }
    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        HealthCardID that = (HealthCardID) o;
        return personalID.equals(that.personalID);
    }
    @Override public int hashCode() { return personalID.hashCode(); }
    @Override public String toString() { return "HealthCardID{personal code='" + personalID + "'}"; }
}