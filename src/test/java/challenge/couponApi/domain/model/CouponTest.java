package challenge.couponApi.domain.model;

import challenge.couponApi.domain.exception.CouponAlreadyDeletedException;
import challenge.couponApi.domain.exception.CouponExpiredExpirationDateException;
import challenge.couponApi.domain.exception.CouponInvalidCodeException;
import challenge.couponApi.domain.exception.CouponInvalidDiscountValueException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Coupon")
class CouponTest {

    private static final Instant FUTURE = Instant.now().plus(30, ChronoUnit.DAYS);
    private static final Instant PAST = Instant.now().minus(1, ChronoUnit.DAYS);

    @Test
    @DisplayName("should create coupon with valid data")
    void shouldCreateCouponWithValidData() {
        Coupon coupon = Coupon.create("ABC123", "desc", new BigDecimal("1.0"), FUTURE, false);

        assertThat(coupon.getId()).isNotNull();
        assertThat(coupon.getCode()).isEqualTo("ABC123");
        assertThat(coupon.getStatus()).isEqualTo(CouponStatus.INACTIVE);
        assertThat(coupon.isPublished()).isFalse();
        assertThat(coupon.isRedeemed()).isFalse();
    }

    @Test
    @DisplayName("should remove special characters from code")
    void shouldRemoveSpecialCharactersFromCode() {
        Coupon coupon = Coupon.create("ABC-123", "desc", new BigDecimal("1.0"), FUTURE, false);
        assertThat(coupon.getCode()).isEqualTo("ABC123");
    }

    @Test
    @DisplayName("should fail when sanitized code has less than 6 chars")
    void shouldFailWhenSanitizedCodeTooShort() {
        assertThatThrownBy(() -> Coupon.create("AB-1", "desc", new BigDecimal("1.0"), FUTURE, false))
                .isInstanceOf(CouponInvalidCodeException.class);
    }

    @Test
    @DisplayName("should fail when sanitized code has more than 6 chars")
    void shouldFailWhenSanitizedCodeTooLong() {
        assertThatThrownBy(() -> Coupon.create("ABCDEFG", "desc", new BigDecimal("1.0"), FUTURE, false))
                .isInstanceOf(CouponInvalidCodeException.class);
    }

    @Test
    @DisplayName("should fail when special characters leave code with wrong length")
    void shouldFailWhenSpecialCharsLeaveWrongLength() {
        assertThatThrownBy(() -> Coupon.create("A!B@C#1", "desc", new BigDecimal("1.0"), FUTURE, false))
                .isInstanceOf(CouponInvalidCodeException.class);
    }

    @Test
    @DisplayName("should fail when discount value is below minimum 0.5")
    void shouldFailWhenDiscountBelowMinimum() {
        assertThatThrownBy(() -> Coupon.create("ABC123", "desc", new BigDecimal("0.4"), FUTURE, false))
                .isInstanceOf(CouponInvalidDiscountValueException.class);
    }

    @Test
    @DisplayName("should accept discount value exactly at minimum 0.5")
    void shouldAcceptMinimumDiscountValue() {
        Coupon coupon = Coupon.create("ABC123", "desc", new BigDecimal("0.5"), FUTURE, false);
        assertThat(coupon.getDiscountValue()).isEqualByComparingTo("0.5");
    }

    @Test
    @DisplayName("should fail when expiration date is in the past")
    void shouldFailWhenExpirationDateInPast() {
        assertThatThrownBy(() -> Coupon.create("ABC123", "desc", new BigDecimal("1.0"), PAST, false))
                .isInstanceOf(CouponExpiredExpirationDateException.class);
    }

    @Test
    @DisplayName("should create coupon as ACTIVE when published=true")
    void shouldCreateCouponAsActiveWhenPublished() {
        Coupon coupon = Coupon.create("ABC123", "desc", new BigDecimal("1.0"), FUTURE, true);
        assertThat(coupon.getStatus()).isEqualTo(CouponStatus.ACTIVE);
        assertThat(coupon.isPublished()).isTrue();
    }

    @Test
    @DisplayName("should create coupon as INACTIVE when published=false")
    void shouldCreateCouponAsInactiveWhenNotPublished() {
        Coupon coupon = Coupon.create("ABC123", "desc", new BigDecimal("1.0"), FUTURE, false);
        assertThat(coupon.getStatus()).isEqualTo(CouponStatus.INACTIVE);
    }

    @Test
    @DisplayName("should fail when discount value is null")
    void shouldFailWhenDiscountValueIsNull() {
        assertThatThrownBy(() -> Coupon.create("ABC123", "desc", null, FUTURE, false))
                .isInstanceOf(CouponInvalidDiscountValueException.class);
    }

    @Test
    @DisplayName("should fail when expiration date is null")
    void shouldFailWhenExpirationDateIsNull() {
        assertThatThrownBy(() -> Coupon.create("ABC123", "desc", new BigDecimal("1.0"), null, false))
                .isInstanceOf(CouponExpiredExpirationDateException.class);
    }

    @Test
    @DisplayName("should soft delete an active coupon")
    void shouldSoftDeleteActiveCoupon() {
        Coupon coupon = Coupon.create("ABC123", "desc", new BigDecimal("1.0"), FUTURE, true);
        coupon.delete();
        assertThat(coupon.getStatus()).isEqualTo(CouponStatus.DELETED);
    }

    @Test
    @DisplayName("should soft delete an inactive coupon")
    void shouldSoftDeleteInactiveCoupon() {
        Coupon coupon = Coupon.create("ABC123", "desc", new BigDecimal("1.0"), FUTURE, false);
        coupon.delete();
        assertThat(coupon.getStatus()).isEqualTo(CouponStatus.DELETED);
    }

    @Test
    @DisplayName("should fail when trying to delete an already deleted coupon")
    void shouldFailWhenDeletingAlreadyDeletedCoupon() {
        Coupon coupon = Coupon.create("ABC123", "desc", new BigDecimal("1.0"), FUTURE, false);
        coupon.delete();

        assertThatThrownBy(coupon::delete)
                .isInstanceOf(CouponAlreadyDeletedException.class);
    }
}
