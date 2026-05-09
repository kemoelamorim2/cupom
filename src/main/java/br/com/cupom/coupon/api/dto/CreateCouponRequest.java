package br.com.cupom.coupon.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record CreateCouponRequest(
        @NotBlank(message = "code is required")
        String code,
        @NotBlank(message = "description is required")
        String description,
        @NotNull(message = "discountValue is required")
        @DecimalMin(value = "0.5", inclusive = true, message = "discountValue must be greater than or equal to 0.5")
        BigDecimal discountValue,
        @NotNull(message = "expirationDate is required")
        OffsetDateTime expirationDate,
        Boolean published
) {

    public boolean publishedOrDefault() {
        return Boolean.TRUE.equals(published);
    }
}
