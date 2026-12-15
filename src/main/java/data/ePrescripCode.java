package data;

import exceptions.MalformedCodeException;
import exceptions.NullArgumentException;

// Longitud de la prescripcio: 16 digits


final public class ePrescripCode {
    private final String code;

    public ePrescripCode(String code) throws NullArgumentException, MalformedCodeException {
        if (code == null) throw new NullArgumentException("code is null");
        if (code.length() != 16) throw new MalformedCodeException("code must have 16 digits");
        for (int i = 0; i < code.length(); i++) {
            if (!Character.isDigit(code.charAt(i)))
                throw new MalformedCodeException("code must be only digits");
        }
        this.code = code;
    }

    public String getCode() { return code; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ePrescripCode other = (ePrescripCode) o;
        return code.equals(other.code);
    }

    @Override
    public int hashCode() { return code.hashCode(); }

    @Override
    public String toString() { return "ePrescripCode{" + "code='" + code + '\'' + '}'; }
}
