package br.com.cupom.coupon.application;

import br.com.cupom.coupon.domain.Coupon;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CouponRepository extends JpaRepository<Coupon, UUID> {
}
