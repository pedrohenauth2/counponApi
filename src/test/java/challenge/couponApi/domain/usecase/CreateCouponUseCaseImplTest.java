package challenge.couponApi.domain.usecase;

import challenge.couponApi.domain.model.Coupon;
import challenge.couponApi.domain.model.CouponStatus;
import challenge.couponApi.domain.port.CouponRepository;
import challenge.couponApi.domain.usecase.impl.CreateCouponUseCaseImpl;
import challenge.couponApi.domain.usecase.input.CreateCouponInput;
import challenge.couponApi.domain.mapper.DomainCouponMapper;
import challenge.couponApi.domain.usecase.output.CreateCouponOutput;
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
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CreateCouponUseCaseImpl")
class CreateCouponUseCaseImplTest {

    @Mock
    private CouponRepository couponRepository;

    @Mock
    private DomainCouponMapper mapper;

    @InjectMocks
    private CreateCouponUseCaseImpl createCouponUseCaseImpl;

    private static final Instant FUTURE = Instant.now().plus(30, ChronoUnit.DAYS);

    @BeforeEach
    void setUp() {
        when(couponRepository.save(any(Coupon.class))).thenAnswer(inv -> inv.getArgument(0));
        when(mapper.toCreateOutput(any(Coupon.class))).thenAnswer(inv -> {
            Coupon c = inv.getArgument(0);
            return new CreateCouponOutput(c.getId(), c.getCode(), c.getDescription(),
                    c.getDiscountValue(), c.getExpirationDate(), c.getStatus(), c.isPublished(), c.isRedeemed());
        });
    }

    @Test
    @DisplayName("should create coupon and save it")
    void shouldCreateAndSaveCoupon() {
        CreateCouponInput input = new CreateCouponInput("ABC123", "desc", new BigDecimal("1.0"), FUTURE, false);

        CreateCouponOutput result = createCouponUseCaseImpl.execute(input);

        assertThat(result).isNotNull();
        assertThat(result.code()).isEqualTo("ABC123");
        assertThat(result.status()).isEqualTo(CouponStatus.INACTIVE);
        verify(couponRepository, times(1)).save(any(Coupon.class));
        verify(mapper, times(1)).toCreateOutput(any(Coupon.class));
    }

    @Test
    @DisplayName("should sanitize code before saving")
    void shouldSanitizeCodeBeforeSaving() {
        CreateCouponInput input = new CreateCouponInput("ABC-123", "desc", new BigDecimal("1.0"), FUTURE, false);

        CreateCouponOutput result = createCouponUseCaseImpl.execute(input);

        assertThat(result.code()).isEqualTo("ABC123");
        verify(couponRepository, times(1)).save(any(Coupon.class));
    }

    @Test
    @DisplayName("should create coupon as ACTIVE when published=true")
    void shouldCreateAsActiveWhenPublished() {
        CreateCouponInput input = new CreateCouponInput("ABC123", "desc", new BigDecimal("1.0"), FUTURE, true);

        CreateCouponOutput result = createCouponUseCaseImpl.execute(input);

        assertThat(result.status()).isEqualTo(CouponStatus.ACTIVE);
        assertThat(result.published()).isTrue();
    }
}
