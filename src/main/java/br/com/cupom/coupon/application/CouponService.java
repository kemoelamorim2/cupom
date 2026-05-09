package br.com.cupom.coupon.application;

import br.com.cupom.coupon.application.command.CreateCouponCommand;
import br.com.cupom.coupon.domain.Coupon;
import br.com.cupom.coupon.domain.exception.CouponNotFoundException;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CouponService {

    private final CouponRepository couponRepository;

    public CouponService(CouponRepository couponRepository) {
        this.couponRepository = couponRepository;
    }

    @Transactional
    public Coupon create(CreateCouponCommand command) {
        Coupon coupon = Coupon.create(
                command.code(),
                command.description(),
                command.discountValue(),
                command.expirationDate(),
                command.published()
        );

        return couponRepository.save(coupon);
    }

    @Transactional(readOnly = true)
    public Coupon findById(UUID couponId) {
        return couponRepository.findById(couponId)
                .orElseThrow(() -> new CouponNotFoundException(couponId));
    }

    @Transactional
    public void delete(UUID couponId) {
        Coupon coupon = findById(couponId);
        coupon.softDelete();
        couponRepository.save(coupon);
    }
}
