package br.com.cupom.coupon.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.cupom.coupon.domain.exception.CouponAlreadyDeletedException;
import br.com.cupom.coupon.domain.exception.InvalidCouponCodeException;
import br.com.cupom.coupon.domain.exception.InvalidCouponDiscountException;
import br.com.cupom.coupon.domain.exception.InvalidCouponExpirationDateException;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.Test;

class CouponTest {

    @Test
    void shouldNormalizeCodeAndCreatePublishedCouponAsActive() {
        Coupon coupon = Coupon.create(
                "abc-123",
                "Black Friday",
                BigDecimal.valueOf(10),
                OffsetDateTime.now().plusDays(1),
                true
        );

        assertEquals("ABC123", coupon.getCode());
        assertEquals(CouponStatus.ACTIVE, coupon.getStatus());
        assertTrue(coupon.isPublished());
        assertFalse(coupon.isRedeemed());
    }

    @Test
    void shouldCreateUnpublishedCouponAsInactive() {
        Coupon coupon = Coupon.create(
                "xyz999",
                "New coupon",
                BigDecimal.valueOf(0.5),
                OffsetDateTime.now().plusHours(1),
                false
        );

        assertEquals(CouponStatus.INACTIVE, coupon.getStatus());
    }

    @Test
    void shouldRejectCodeWithLengthDifferentFromSixAfterNormalization() {
        assertThrows(
                InvalidCouponCodeException.class,
                () -> Coupon.create(
                        "A-1",
                        "Coupon",
                        BigDecimal.ONE,
                        OffsetDateTime.now().plusDays(1),
                        false
                )
        );
    }

    @Test
    void shouldRejectDiscountLowerThanMinimum() {
        assertThrows(
                InvalidCouponDiscountException.class,
                () -> Coupon.create(
                        "ABC123",
                        "Coupon",
                        BigDecimal.valueOf(0.49),
                        OffsetDateTime.now().plusDays(1),
                        false
                )
        );
    }

    @Test
    void shouldRejectExpirationDateInThePast() {
        assertThrows(
                InvalidCouponExpirationDateException.class,
                () -> Coupon.create(
                        "ABC123",
                        "Coupon",
                        BigDecimal.ONE,
                        OffsetDateTime.now().minusMinutes(1),
                        false
                )
        );
    }

    @Test
    void shouldSoftDeleteCoupon() {
        Coupon coupon = Coupon.create(
                "ABC123",
                "Coupon",
                BigDecimal.ONE,
                OffsetDateTime.now().plusDays(1),
                false
        );

        coupon.softDelete();

        assertEquals(CouponStatus.DELETED, coupon.getStatus());
    }

    @Test
    void shouldNotDeleteCouponTwice() {
        Coupon coupon = Coupon.create(
                "ABC123",
                "Coupon",
                BigDecimal.ONE,
                OffsetDateTime.now().plusDays(1),
                false
        );
        coupon.softDelete();

        assertThrows(CouponAlreadyDeletedException.class, coupon::softDelete);
    }
}
