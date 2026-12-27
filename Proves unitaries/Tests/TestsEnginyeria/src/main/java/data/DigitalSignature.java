package data;
import exceptions.NotInstantiatedException;
import exceptions.HealthCardIDException;
import java.util.Arrays;
import java.util.Objects;

public final class DigitalSignature {
    private final byte[] signature;
    public DigitalSignature(byte[] signature) throws NotInstantiatedException {
        if (signature == null || signature.length == 0) throw new NotInstantiatedException("Firma buida o null");
        this.signature = signature.clone();
    }
    public byte[] getSignature() { return signature.clone(); }
    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DigitalSignature that = (DigitalSignature) o;
        return Arrays.equals(signature, that.signature);
    }
    @Override public int hashCode() { return Arrays.hashCode(signature); }
}