package data;
import exceptions.NotInstantiatedException;
import exceptions.HealthCardIDException;
import java.util.Arrays;
import java.util.Objects;

public final class ProductID {
    private final String code;
    public ProductID(String code) throws NotInstantiatedException, IllegalArgumentException {
        if (code == null) throw new NotInstantiatedException("Product code null");
        if (!code.matches("^[0-9]{12}$")) throw new IllegalArgumentException("UPC ha de tenir 12 dígits");
        this.code = code;
    }
    public String getCode() { return code; }
    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProductID productID = (ProductID) o;
        return code.equals(productID.code);
    }
    @Override public int hashCode() { return code.hashCode(); }
}