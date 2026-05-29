package challenge.couponApi.infrastructure.persistence.provider;

import challenge.couponApi.domain.model.Coupon;
import challenge.couponApi.domain.port.CouponRepository;
import challenge.couponApi.infrastructure.persistence.entity.CouponEntity;
import challenge.couponApi.infrastructure.persistence.mapper.PersistenceCouponMapper;
import challenge.couponApi.infrastructure.persistence.repository.CouponJpaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class CouponDBProvider implements CouponRepository {

    private static final Logger log = LoggerFactory.getLogger(CouponDBProvider.class);

    private final CouponJpaRepository jpaRepository;
    private final PersistenceCouponMapper mapper;

    public CouponDBProvider(CouponJpaRepository jpaRepository, PersistenceCouponMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Coupon save(Coupon coupon) {
        log.debug("Persisting coupon with id={}, status={}", coupon.getId(), coupon.getStatus());
        CouponEntity saved = jpaRepository.save(mapper.toEntity(coupon));
        log.debug("Coupon persisted successfully with id={}", saved.getId());
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Coupon> findById(UUID id) {
        log.debug("Querying coupon with id={}", id);
        Optional<Coupon> result = jpaRepository.findById(id).map(mapper::toDomain);
        if (result.isEmpty()) {
            log.debug("No coupon found in database with id={}", id);
        }
        return result;
    }
}
