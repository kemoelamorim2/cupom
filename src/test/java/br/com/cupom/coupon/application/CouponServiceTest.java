package br.com.cupom.coupon.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.com.cupom.coupon.application.command.CreateCouponCommand;
import br.com.cupom.coupon.domain.Coupon;
import br.com.cupom.coupon.domain.CouponStatus;
import br.com.cupom.coupon.domain.exception.CouponNotFoundException;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CouponServiceTest {

    private InMemoryCouponRepository couponRepository;
    private CouponService couponService;

    @BeforeEach
    void setUp() {
        couponRepository = new InMemoryCouponRepository();
        couponService = new CouponService(couponRepository);
    }

    @Test
    void shouldCreateCoupon() {
        CreateCouponCommand command = new CreateCouponCommand(
                "ABC-123",
                "Coupon",
                BigDecimal.valueOf(2),
                OffsetDateTime.now().plusDays(2),
                true
        );

        Coupon savedCoupon = couponService.create(command);

        assertEquals("ABC123", savedCoupon.getCode());
        assertEquals(CouponStatus.ACTIVE, savedCoupon.getStatus());
        assertEquals(savedCoupon, couponRepository.findById(savedCoupon.getId()).orElseThrow());
    }

    @Test
    void shouldFindCouponById() {
        Coupon coupon = couponRepository.save(Coupon.create(
                "ABC123",
                "Coupon",
                BigDecimal.ONE,
                OffsetDateTime.now().plusDays(1),
                false
        ));

        Coupon foundCoupon = couponService.findById(coupon.getId());

        assertEquals(coupon.getId(), foundCoupon.getId());
    }

    @Test
    void shouldThrowWhenCouponIsNotFound() {
        UUID couponId = UUID.randomUUID();

        assertThrows(CouponNotFoundException.class, () -> couponService.findById(couponId));
    }

    @Test
    void shouldSoftDeleteCoupon() {
        Coupon coupon = couponRepository.save(Coupon.create(
                "ABC123",
                "Coupon",
                BigDecimal.ONE,
                OffsetDateTime.now().plusDays(1),
                false
        ));

        couponService.delete(coupon.getId());

        Coupon deletedCoupon = couponRepository.findById(coupon.getId()).orElseThrow();
        assertEquals(CouponStatus.DELETED, deletedCoupon.getStatus());
    }

    private static final class InMemoryCouponRepository implements CouponRepository {

        private final Map<UUID, Coupon> coupons = new HashMap<>();

        @Override
        public Coupon save(Coupon coupon) {
            coupons.put(coupon.getId(), coupon);
            return coupon;
        }

        @Override
        public Optional<Coupon> findById(UUID couponId) {
            return Optional.ofNullable(coupons.get(couponId));
        }
    }
}
