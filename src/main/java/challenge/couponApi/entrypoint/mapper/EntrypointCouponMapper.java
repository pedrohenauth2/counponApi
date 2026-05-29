package challenge.couponApi.entrypoint.mapper;

import challenge.couponApi.domain.usecase.input.CreateCouponInput;
import challenge.couponApi.domain.usecase.output.CreateCouponOutput;
import challenge.couponApi.domain.usecase.output.GetCouponOutput;
import challenge.couponApi.entrypoint.dto.CouponResponse;
import challenge.couponApi.entrypoint.dto.CreateCouponRequest;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface EntrypointCouponMapper {

    CreateCouponInput toInput(CreateCouponRequest request);

    CouponResponse toResponse(CreateCouponOutput output);

    CouponResponse toResponse(GetCouponOutput output);
}
