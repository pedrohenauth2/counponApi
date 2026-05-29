package challenge.couponApi.entrypoint.handler;

import challenge.couponApi.domain.exception.CouponAlreadyDeletedException;
import challenge.couponApi.domain.exception.CouponExpiredExpirationDateException;
import challenge.couponApi.domain.exception.CouponInvalidCodeException;
import challenge.couponApi.domain.exception.CouponInvalidDiscountValueException;
import challenge.couponApi.domain.exception.CouponNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(CouponNotFoundException.class)
    public ProblemDetail handleNotFound(CouponNotFoundException ex) {
        log.warn("Coupon not found: {}", ex.getMessage());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Coupon Not Found");
        return problem;
    }

    @ExceptionHandler(CouponAlreadyDeletedException.class)
    public ProblemDetail handleAlreadyDeleted(CouponAlreadyDeletedException ex) {
        log.warn("Coupon already deleted: {}", ex.getMessage());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle("Coupon Already Deleted");
        return problem;
    }

    @ExceptionHandler({
            CouponInvalidCodeException.class,
            CouponInvalidDiscountValueException.class,
            CouponExpiredExpirationDateException.class
    })
    public ProblemDetail handleDomainValidation(RuntimeException ex) {
        log.warn("Domain validation failed [{}]: {}", ex.getClass().getSimpleName(), ex.getMessage());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setTitle("Invalid Coupon Data");
        return problem;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleBeanValidation(MethodArgumentNotValidException ex) {
        String details = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .collect(Collectors.joining(", "));
        log.warn("Bean validation failed: {}", details);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, details);
        problem.setTitle("Validation Error");
        return problem;
    }
}
