package vti.dtn.orderservice.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Moi loi tra ve dang RFC 9457 Problem Details:
 * <pre>{"type":"about:blank","title":"Not Found","status":404,"detail":"Order ... not found","instance":"/api/orders/..."}</pre>
 * Ke thua ResponseEntityExceptionHandler -> loi validate (@Valid, @Min...) cung tra ve 400 dang ProblemDetail.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler({OrderNotFoundException.class, CartItemNotFoundException.class})
    public ProblemDetail handleNotFound(RuntimeException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler({ProductNotAvailableException.class, EmptyCartException.class})
    public ProblemDetail handleUnprocessable(RuntimeException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, ex.getMessage());
    }

    @ExceptionHandler(InvalidOrderStatusException.class)
    public ProblemDetail handleInvalidStatus(InvalidOrderStatusException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    }

    /** product-service chet / qua cham (timeout 3s, xem ProductClientConfig). */
    @ExceptionHandler(RestClientException.class)
    public ProblemDetail handleDownstream(RestClientException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,
                "Khong goi duoc product-service: " + ex.getMessage());
    }
}
