package challenge.couponApi.domain.exception;

public class CouponInvalidDiscountValueException extends RuntimeException {
    public CouponInvalidDiscountValueException(String message) {
        super(message);
    }
}
