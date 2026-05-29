package challenge.couponApi.entrypoint.dto;

import challenge.couponApi.domain.model.CouponStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Schema(description = "Resposta com os dados do cupom")
public record CouponResponse(

        @Schema(description = "ID único do cupom")
        UUID id,

        @Schema(description = "Código do cupom (6 caracteres alfanuméricos)")
        String code,

        @Schema(description = "Descrição do cupom")
        String description,

        @Schema(description = "Valor do desconto")
        BigDecimal discountValue,

        @Schema(description = "Data de expiração")
        Instant expirationDate,

        @Schema(description = "Status do cupom", allowableValues = {"ACTIVE", "INACTIVE", "DELETED"})
        CouponStatus status,

        @Schema(description = "Se o cupom está publicado")
        boolean published,

        @Schema(description = "Se o cupom foi resgatado")
        boolean redeemed
) {}
