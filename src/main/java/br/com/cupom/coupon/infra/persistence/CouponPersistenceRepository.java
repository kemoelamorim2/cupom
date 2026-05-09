package br.com.cupom.coupon.infra.persistence;

import br.com.cupom.coupon.application.CouponRepository;
import br.com.cupom.coupon.domain.Coupon;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class CouponPersistenceRepository implements CouponRepository {

    private final SpringDataCouponJpaRepository jpaRepository;

    public CouponPersistenceRepository(SpringDataCouponJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Coupon save(Coupon coupon) {
        CouponEntity savedEntity = jpaRepository.save(CouponEntity.fromDomain(coupon));
        return savedEntity.toDomain();
    }

    @Override
    public Optional<Coupon> findById(UUID couponId) {
        return jpaRepository.findById(couponId)
                .map(CouponEntity::toDomain);
    }
}
