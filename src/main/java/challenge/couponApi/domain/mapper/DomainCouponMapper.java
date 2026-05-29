package challenge.couponApi.domain.mapper;

import challenge.couponApi.domain.model.Coupon;
import challenge.couponApi.domain.usecase.output.CreateCouponOutput;
import challenge.couponApi.domain.usecase.output.GetCouponOutput;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface DomainCouponMapper {

    CreateCouponOutput toCreateOutput(Coupon coupon);

    GetCouponOutput toGetOutput(Coupon coupon);

}
