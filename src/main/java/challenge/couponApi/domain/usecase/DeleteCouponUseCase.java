package challenge.couponApi.domain.usecase;

import java.util.UUID;

public interface DeleteCouponUseCase {
    void execute(UUID id);
}
