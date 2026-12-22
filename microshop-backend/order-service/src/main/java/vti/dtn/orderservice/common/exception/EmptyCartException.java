package vti.dtn.orderservice.common.exception;

public class EmptyCartException extends RuntimeException {
    public EmptyCartException() {
        super("Gio hang dang trong");
    }
}
