package challenge.couponApi.domain.usecase.impl;

import challenge.couponApi.domain.exception.CouponNotFoundException;
import challenge.couponApi.domain.port.CouponRepository;
import challenge.couponApi.domain.usecase.DeleteCouponUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class DeleteCouponUseCaseImpl implements DeleteCouponUseCase {

    private static final Logger log = LoggerFactory.getLogger(DeleteCouponUseCaseImpl.class);

    private final CouponRepository couponRepository;

    public DeleteCouponUseCaseImpl(CouponRepository couponRepository) {
        this.couponRepository = couponRepository;
    }

    @Override
    public void execute(UUID id) {
        log.debug("Deleting coupon with id={}", id);

        var coupon = couponRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Coupon not found for deletion with id={}", id);
                    return new CouponNotFoundException("Coupon not found with id: " + id);
                });

        coupon.delete();
        log.debug("Coupon status set to DELETED for id={}", coupon.getId());

        var couponSaved = couponRepository.save(coupon);
        log.info("Coupon deleted (soft) successfully: id={}", couponSaved.getId());
    }
}
