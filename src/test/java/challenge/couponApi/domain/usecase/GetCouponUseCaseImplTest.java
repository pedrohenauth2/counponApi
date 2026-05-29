package challenge.couponApi.domain.usecase;

import challenge.couponApi.domain.exception.CouponNotFoundException;
import challenge.couponApi.domain.model.Coupon;
import challenge.couponApi.domain.model.CouponStatus;
import challenge.couponApi.domain.port.CouponRepository;
import challenge.couponApi.domain.usecase.impl.GetCouponUseCaseImpl;
import challenge.couponApi.domain.mapper.DomainCouponMapper;
import challenge.couponApi.domain.usecase.output.GetCouponOutput;
import org.junit.jupiter.api.BeforeEach;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("GetCouponUseCaseImpl")
class GetCouponUseCaseImplTest {

    @Mock
    private CouponRepository couponRepository;

    @Mock
    private DomainCouponMapper mapper;

    @InjectMocks
    private GetCouponUseCaseImpl getCouponUseCaseImpl;

    @BeforeEach
    void setUp() {
        when(mapper.toGetOutput(any(Coupon.class))).thenAnswer(inv -> {
            Coupon c = inv.getArgument(0);
            return new GetCouponOutput(c.getId(), c.getCode(), c.getDescription(),
                    c.getDiscountValue(), c.getExpirationDate(), c.getStatus(), c.isPublished(), c.isRedeemed());
        });
    }

    @Test
    @DisplayName("should return output when coupon found")
    void shouldReturnOutputWhenFound() {
        UUID id = UUID.randomUUID();
        Coupon coupon = Coupon.reconstitute(
                id, "ABC123", "desc", new BigDecimal("1.0"),
                Instant.now().plus(30, ChronoUnit.DAYS),
                CouponStatus.ACTIVE, true, false
        );
        when(couponRepository.findById(id)).thenReturn(Optional.of(coupon));

        GetCouponOutput result = getCouponUseCaseImpl.execute(id);

        assertThat(result.id()).isEqualTo(id);
        assertThat(result.code()).isEqualTo("ABC123");
        verify(couponRepository, times(1)).findById(id);
        verify(mapper, times(1)).toGetOutput(coupon);
    }

    @Test
    @DisplayName("should throw CouponNotFoundException when not found")
    void shouldThrowWhenNotFound() {
        UUID id = UUID.randomUUID();
        when(couponRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> getCouponUseCaseImpl.execute(id))
                .isInstanceOf(CouponNotFoundException.class)
                .hasMessageContaining(id.toString());
    }
}
