package data;

import exceptions.MalformedCodeException;
import exceptions.NullArgumentException;

import java.util.Arrays;

final public class DigitalSignature {
    private final byte[] signature;

    public DigitalSignature(byte[] signature) throws NullArgumentException, MalformedCodeException {
        if (signature == null) throw new NullArgumentException("signature is null");
        if (signature.length == 0) throw new MalformedCodeException("signature is empty");
        this.signature = signature.clone();
    }

    public byte[] getSignature() { return signature.clone(); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DigitalSignature other = (DigitalSignature) o;
        return Arrays.equals(signature, other.signature);
    }

    @Override
    public int hashCode() { return Arrays.hashCode(signature); }
}
