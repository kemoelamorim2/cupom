package br.com.cupom.coupon.domain.exception;

import java.util.UUID;

public class CouponNotFoundException extends RuntimeException {

    public CouponNotFoundException(UUID couponId) {
        super("Coupon with id " + couponId + " was not found.");
    }
}
