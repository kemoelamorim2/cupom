package br.com.cupom.coupon.domain.exception;

import java.math.BigDecimal;

public class InvalidCouponDiscountException extends RuntimeException {

    public InvalidCouponDiscountException(BigDecimal minimumValue) {
        super("Coupon discount value must be greater than or equal to " + minimumValue + ".");
    }
}
