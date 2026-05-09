package br.com.cupom.coupon.application;

import br.com.cupom.coupon.domain.Coupon;
import java.util.Optional;
import java.util.UUID;

public interface CouponRepository {

    Coupon save(Coupon coupon);

    Optional<Coupon> findById(UUID couponId);
}
