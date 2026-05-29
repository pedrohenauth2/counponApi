package challenge.couponApi.domain.usecase.input;

import java.math.BigDecimal;
import java.time.Instant;

public record CreateCouponInput(
        String code,
        String description,
        BigDecimal discountValue,
        Instant expirationDate,
        boolean published
) {}
