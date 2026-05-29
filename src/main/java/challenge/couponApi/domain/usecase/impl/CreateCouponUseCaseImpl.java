package challenge.couponApi.domain.usecase.impl;

import challenge.couponApi.domain.exception.CouponNotFoundException;
import challenge.couponApi.domain.mapper.DomainCouponMapper;
import challenge.couponApi.domain.model.Coupon;
import challenge.couponApi.domain.port.CouponRepository;
import challenge.couponApi.domain.usecase.CreateCouponUseCase;
import challenge.couponApi.domain.usecase.input.CreateCouponInput;
import challenge.couponApi.domain.usecase.output.CreateCouponOutput;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class CreateCouponUseCaseImpl implements CreateCouponUseCase {

    private static final Logger log = LoggerFactory.getLogger(CreateCouponUseCaseImpl.class);

    private final CouponRepository couponRepository;
    private final DomainCouponMapper mapper;

    public CreateCouponUseCaseImpl(CouponRepository couponRepository, DomainCouponMapper mapper) {
        this.couponRepository = couponRepository;
        this.mapper = mapper;
    }

    @Override
    public CreateCouponOutput execute(CreateCouponInput input) {
        log.debug("Creating coupon with code={}, published={}", input.code(), input.published());
        Coupon coupon = Coupon.create(
                input.code(),
                input.description(),
                input.discountValue(),
                input.expirationDate(),
                input.published()
        );

        Coupon saved = couponRepository.save(coupon);

        log.info("Coupon saved successfully: id={}, code={}, status={}", saved.getId(), saved.getCode(), saved.getStatus());
        return mapper.toCreateOutput(saved);
    }
}
