package data;   // Package for basic classes

import exceptions.MalformedCodeException;
import exceptions.NullArgumentException;

/** The personal identifying code in the National Health Service */

final public class HealthCardID {

    private final String personalID;

    public HealthCardID(String code) throws NullArgumentException, MalformedCodeException {
        if (code == null) throw new NullArgumentException("code is null");
        if (code.length() != 16) throw new MalformedCodeException("code must have 16 characters");
        for (int i = 0; i < code.length(); i++) {
            if (!Character.isLetterOrDigit(code.charAt(i)))
                throw new MalformedCodeException("code must be letters or digits");
        }
        this.personalID = code;
    }

    public String getPersonalID() { return personalID; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        HealthCardID hcardID = (HealthCardID) o;
        return personalID.equals(hcardID.personalID);
    }

    @Override
    public int hashCode() { return personalID.hashCode(); }

    @Override
    public String toString() {
        return "HealthCardID{" + "personal code='" + personalID + '\'' + '}';
    }
}
