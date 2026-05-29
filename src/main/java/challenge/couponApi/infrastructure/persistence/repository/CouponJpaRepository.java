package challenge.couponApi.infrastructure.persistence.repository;

import challenge.couponApi.infrastructure.persistence.entity.CouponEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CouponJpaRepository extends JpaRepository<CouponEntity, UUID> {
}
