package challenge.couponApi.domain.usecase;

import challenge.couponApi.domain.exception.CouponAlreadyDeletedException;
import challenge.couponApi.domain.exception.CouponNotFoundException;
import challenge.couponApi.domain.model.Coupon;
import challenge.couponApi.domain.model.CouponStatus;
import challenge.couponApi.domain.port.CouponRepository;
import challenge.couponApi.domain.usecase.impl.DeleteCouponUseCaseImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("DeleteCouponUseCaseImpl")
class DeleteCouponUseCaseImplTest {

    @Mock
    private CouponRepository couponRepository;

    @InjectMocks
    private DeleteCouponUseCaseImpl deleteCouponUseCaseImpl;

    private Coupon activeCoupon(UUID id) {
        return Coupon.reconstitute(
                id, "ABC123", "desc", new BigDecimal("1.0"),
                Instant.now().plus(30, ChronoUnit.DAYS),
                CouponStatus.ACTIVE, true, false
        );
    }

    private Coupon deletedCoupon(UUID id) {
        return Coupon.reconstitute(
                id, "ABC123", "desc", new BigDecimal("1.0"),
                Instant.now().plus(30, ChronoUnit.DAYS),
                CouponStatus.DELETED, true, false
        );
    }

    @Test
    @DisplayName("should soft delete coupon successfully")
    void shouldSoftDeleteSuccessfully() {
        UUID id = UUID.randomUUID();
        when(couponRepository.findById(id)).thenReturn(Optional.of(activeCoupon(id)));
        when(couponRepository.save(any(Coupon.class))).thenAnswer(inv -> inv.getArgument(0));

        deleteCouponUseCaseImpl.execute(id);

        verify(couponRepository, times(1)).findById(id);
        verify(couponRepository, times(1)).save(any(Coupon.class));
    }

    @Test
    @DisplayName("should throw CouponNotFoundException when coupon not found")
    void shouldThrowWhenNotFound() {
        UUID id = UUID.randomUUID();
        when(couponRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> deleteCouponUseCaseImpl.execute(id))
                .isInstanceOf(CouponNotFoundException.class);

        verify(couponRepository, never()).save(any());
    }

    @Test
    @DisplayName("should throw CouponAlreadyDeletedException when already deleted")
    void shouldThrowWhenAlreadyDeleted() {
        UUID id = UUID.randomUUID();
        when(couponRepository.findById(id)).thenReturn(Optional.of(deletedCoupon(id)));

        assertThatThrownBy(() -> deleteCouponUseCaseImpl.execute(id))
                .isInstanceOf(CouponAlreadyDeletedException.class);

        verify(couponRepository, never()).save(any());
    }
}