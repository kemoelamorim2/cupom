package br.com.cupom.coupon.infra.persistence;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataCouponJpaRepository extends JpaRepository<CouponEntity, UUID> {
}
