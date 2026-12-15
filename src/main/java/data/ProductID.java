package data;

import exceptions.MalformedCodeException;
import exceptions.NullArgumentException;

// Longitud Universal Product Code (UPC): 12 digits
final public class ProductID {
    private final String productID;

    public ProductID(String code) throws NullArgumentException, MalformedCodeException {
        if (code == null) throw new NullArgumentException("code is null");
        if (code.length() != 12) throw new MalformedCodeException("code must have 12 digits");
        for (int i = 0; i < code.length(); i++) {
            if (!Character.isDigit(code.charAt(i)))
                throw new MalformedCodeException("code must be only digits");
        }
        this.productID = code;
    }

    public String getProductID() { return productID; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProductID other = (ProductID) o;
        return productID.equals(other.productID);
    }

    @Override
    public int hashCode() { return productID.hashCode(); }

    @Override
    public String toString() { return "ProductID{" + "code='" + productID + '\'' + '}'; }
}
