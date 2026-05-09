package br.com.cupom.coupon.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.cupom.coupon.domain.Coupon;
import br.com.cupom.coupon.domain.CouponStatus;
import br.com.cupom.coupon.domain.exception.CouponNotFoundException;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CouponServiceTest {

    @Mock
    private CouponRepository couponRepository;

    @Captor
    private ArgumentCaptor<Coupon> couponCaptor;

    private CouponService couponService;

    @BeforeEach
    void setUp() {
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

        when(couponRepository.save(org.mockito.ArgumentMatchers.any(Coupon.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Coupon savedCoupon = couponService.create(command);

        verify(couponRepository).save(couponCaptor.capture());
        assertEquals("ABC123", couponCaptor.getValue().getCode());
        assertEquals(CouponStatus.ACTIVE, savedCoupon.getStatus());
    }

    @Test
    void shouldFindCouponById() {
        Coupon coupon = Coupon.create(
                "ABC123",
                "Coupon",
                BigDecimal.ONE,
                OffsetDateTime.now().plusDays(1),
                false
        );

        when(couponRepository.findById(coupon.getId())).thenReturn(Optional.of(coupon));

        Coupon foundCoupon = couponService.findById(coupon.getId());

        assertEquals(coupon.getId(), foundCoupon.getId());
    }

    @Test
    void shouldThrowWhenCouponIsNotFound() {
        UUID couponId = UUID.randomUUID();
        when(couponRepository.findById(couponId)).thenReturn(Optional.empty());

        assertThrows(CouponNotFoundException.class, () -> couponService.findById(couponId));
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

        when(couponRepository.findById(coupon.getId())).thenReturn(Optional.of(coupon));
        when(couponRepository.save(coupon)).thenReturn(coupon);

        couponService.delete(coupon.getId());

        assertEquals(CouponStatus.DELETED, coupon.getStatus());
        verify(couponRepository, times(1)).save(coupon);
    }
}
