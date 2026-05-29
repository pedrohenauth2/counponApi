package challenge.couponApi.domain.model;

import challenge.couponApi.domain.exception.CouponAlreadyDeletedException;
import challenge.couponApi.domain.exception.CouponExpiredExpirationDateException;
import challenge.couponApi.domain.exception.CouponInvalidDiscountValueException;
import challenge.couponApi.domain.exception.CouponInvalidCodeException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class Coupon {

    private static final int CODE_LENGTH = 6;
    private static final BigDecimal MINIMUM_DISCOUNT = new BigDecimal("0.5");

    private final UUID id;
    private final String code;
    private final String description;
    private final BigDecimal discountValue;
    private final Instant expirationDate;
    private CouponStatus status;
    private final boolean published;
    private final boolean redeemed;

    public static Coupon create(
            String rawCode,
            String description,
            BigDecimal discountValue,
            Instant expirationDate,
            boolean published
    ) {
        String sanitizedCode = sanitizeCode(rawCode);
        validateCode(sanitizedCode);
        validateDiscountValue(discountValue);
        validateExpirationDate(expirationDate);

        CouponStatus status = published ? CouponStatus.ACTIVE : CouponStatus.INACTIVE;

        return new Coupon(
                UUID.randomUUID(),
                sanitizedCode,
                description,
                discountValue,
                expirationDate,
                status,
                published,
                false
        );
    }

    public static Coupon reconstitute(
            UUID id,
            String code,
            String description,
            BigDecimal discountValue,
            Instant expirationDate,
            CouponStatus status,
            boolean published,
            boolean redeemed
    ) {
        return new Coupon(id, code, description, discountValue, expirationDate, status, published, redeemed);
    }

    private Coupon(
            UUID id,
            String code,
            String description,
            BigDecimal discountValue,
            Instant expirationDate,
            CouponStatus status,
            boolean published,
            boolean redeemed
    ) {
        this.id = id;
        this.code = code;
        this.description = description;
        this.discountValue = discountValue;
        this.expirationDate = expirationDate;
        this.status = status;
        this.published = published;
        this.redeemed = redeemed;
    }

    public void delete() {
        if (this.status == CouponStatus.DELETED) {
            throw new CouponAlreadyDeletedException("Coupon is already deleted.");
        }
        this.status = CouponStatus.DELETED;
    }

    private static String sanitizeCode(String rawCode) {
        if (rawCode == null) return "";
        return rawCode.replaceAll("[^a-zA-Z0-9]", "");
    }

    private static void validateCode(String code) {
        if (code == null || code.length() != CODE_LENGTH) {
            throw new CouponInvalidCodeException(
                    "Coupon code must have exactly " + CODE_LENGTH + " alphanumeric characters after removing special characters."
            );
        }
    }

    private static void validateDiscountValue(BigDecimal discountValue) {
        if (discountValue == null || discountValue.compareTo(MINIMUM_DISCOUNT) < 0) {
            throw new CouponInvalidDiscountValueException(
                    "Discount value must be at least " + MINIMUM_DISCOUNT + "."
            );
        }
    }

    private static void validateExpirationDate(Instant expirationDate) {
        if (expirationDate == null || expirationDate.isBefore(Instant.now())) {
            throw new CouponExpiredExpirationDateException(
                    "Expiration date must be in the future."
            );
        }
    }

    public UUID getId() { return id; }
    public String getCode() { return code; }
    public String getDescription() { return description; }
    public BigDecimal getDiscountValue() { return discountValue; }
    public Instant getExpirationDate() { return expirationDate; }
    public CouponStatus getStatus() { return status; }
    public boolean isPublished() { return published; }
    public boolean isRedeemed() { return redeemed; }
}
