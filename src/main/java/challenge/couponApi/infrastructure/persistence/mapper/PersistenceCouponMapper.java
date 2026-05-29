package challenge.couponApi.infrastructure.persistence.mapper;

import challenge.couponApi.domain.model.Coupon;
import challenge.couponApi.infrastructure.persistence.entity.CouponEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PersistenceCouponMapper {

    CouponEntity toEntity(Coupon coupon);

    default Coupon toDomain(CouponEntity entity) {
        if (entity == null) {
            return null;
        }
        return Coupon.reconstitute(
                entity.getId(),
                entity.getCode(),
                entity.getDescription(),
                entity.getDiscountValue(),
                entity.getExpirationDate(),
                entity.getStatus(),
                entity.isPublished(),
                entity.isRedeemed()
        );
    }
}
