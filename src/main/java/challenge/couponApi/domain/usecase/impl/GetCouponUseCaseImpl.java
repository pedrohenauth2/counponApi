package challenge.couponApi.domain.usecase.impl;

import challenge.couponApi.domain.exception.CouponNotFoundException;
import challenge.couponApi.domain.model.Coupon;
import challenge.couponApi.domain.port.CouponRepository;
import challenge.couponApi.domain.usecase.GetCouponUseCase;
import challenge.couponApi.domain.mapper.DomainCouponMapper;
import challenge.couponApi.domain.usecase.output.GetCouponOutput;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class GetCouponUseCaseImpl implements GetCouponUseCase {

    private static final Logger log = LoggerFactory.getLogger(GetCouponUseCaseImpl.class);

    private final CouponRepository couponRepository;
    private final DomainCouponMapper mapper;

    public GetCouponUseCaseImpl(CouponRepository couponRepository, DomainCouponMapper mapper) {
        this.couponRepository = couponRepository;
        this.mapper = mapper;
    }

    @Override
    public GetCouponOutput execute(UUID id) {
        log.debug("Find coupon with id={}", id);

        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Coupon not found with id={}", id);
                    return new CouponNotFoundException("Coupon not found with id: " + id);
                });

        log.info("Coupon retrieved: id={}, code={}, status={}", coupon.getId(), coupon.getCode(), coupon.getStatus());

        return mapper.toGetOutput(coupon);
    }
}
