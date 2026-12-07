package ma.enset.banking.virement.commonapi.exceptions;

public class InvalidVirementException extends RuntimeException {

    public InvalidVirementException(String message) {
        super(message);
    }
}
