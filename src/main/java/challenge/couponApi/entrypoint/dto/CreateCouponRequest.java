package challenge.couponApi.entrypoint.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;

@Schema(description = "Payload para criação de um cupom")
public record CreateCouponRequest(

        @NotBlank(message = "code is required")
        @Schema(description = "Código alfanumérico do cupom (caracteres especiais serão removidos, resultado deve ter 6 chars)", example = "ABC-123")
        String code,

        @NotBlank(message = "description is required")
        @Schema(description = "Descrição do cupom", example = "Cupom de desconto de verão")
        String description,

        @NotNull(message = "discountValue is required")
        @Schema(description = "Valor do desconto (mínimo 0.5)", example = "0.8")
        BigDecimal discountValue,

        @NotNull(message = "expirationDate is required")
        @Schema(description = "Data de expiração (deve ser futura)", example = "2026-11-04T17:14:45.180Z")
        Instant expirationDate,

        @Schema(description = "Se o cupom já deve ser criado como publicado", defaultValue = "false")
        boolean published
) {}
