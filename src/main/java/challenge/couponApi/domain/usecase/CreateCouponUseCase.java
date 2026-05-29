package challenge.couponApi.domain.usecase;

import challenge.couponApi.domain.usecase.input.CreateCouponInput;
import challenge.couponApi.domain.usecase.output.CreateCouponOutput;

public interface CreateCouponUseCase {
    CreateCouponOutput execute(CreateCouponInput input);
}
