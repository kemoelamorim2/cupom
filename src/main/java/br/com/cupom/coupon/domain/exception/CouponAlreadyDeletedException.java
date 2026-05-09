package br.com.cupom.coupon.domain.exception;

import java.util.UUID;

public class CouponAlreadyDeletedException extends RuntimeException {

    public CouponAlreadyDeletedException(UUID couponId) {
        super("Coupon with id " + couponId + " has already been deleted.");
    }
}
