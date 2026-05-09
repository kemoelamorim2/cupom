package br.com.cupom.coupon.domain.exception;

public class InvalidCouponExpirationDateException extends RuntimeException {

    public InvalidCouponExpirationDateException(String message) {
        super(message);
    }
}
