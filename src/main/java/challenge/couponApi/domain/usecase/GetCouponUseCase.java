package challenge.couponApi.domain.usecase;

import challenge.couponApi.domain.usecase.output.GetCouponOutput;
import java.util.UUID;

public interface GetCouponUseCase {
    GetCouponOutput execute(UUID id);
}
