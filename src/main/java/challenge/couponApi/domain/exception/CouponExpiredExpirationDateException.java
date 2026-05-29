package challenge.couponApi.domain.exception;

public class CouponExpiredExpirationDateException extends RuntimeException {
    public CouponExpiredExpirationDateException(String message) {
        super(message);
    }
}
