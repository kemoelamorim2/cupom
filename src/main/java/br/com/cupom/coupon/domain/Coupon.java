package br.com.cupom.coupon.domain;

import br.com.cupom.coupon.domain.exception.CouponAlreadyDeletedException;
import br.com.cupom.coupon.domain.exception.InvalidCouponCodeException;
import br.com.cupom.coupon.domain.exception.InvalidCouponDiscountException;
import br.com.cupom.coupon.domain.exception.InvalidCouponExpirationDateException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "coupons")
public class Coupon {

    private static final int STANDARD_CODE_LENGTH = 6;
    private static final BigDecimal MINIMUM_DISCOUNT_VALUE = BigDecimal.valueOf(0.5d);

    @Id
    private UUID id;

    @Column(nullable = false, length = STANDARD_CODE_LENGTH)
    private String code;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal discountValue;

    @Column(nullable = false)
    private OffsetDateTime expirationDate;

    @Column(nullable = false)
    private boolean published;

    @Column(nullable = false)
    private boolean redeemed;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private CouponStatus status;

    protected Coupon() {
    }

    private Coupon(
            UUID id,
            String code,
            String description,
            BigDecimal discountValue,
            OffsetDateTime expirationDate,
            boolean published,
            boolean redeemed,
            CouponStatus status
    ) {
        this.id = Objects.requireNonNull(id);
        this.code = validateAndNormalizeCode(code);
        this.description = validateDescription(description);
        this.discountValue = validateDiscountValue(discountValue);
        this.expirationDate = validateExpirationDate(expirationDate);
        this.published = published;
        this.redeemed = redeemed;
        this.status = Objects.requireNonNull(status);
    }

    public static Coupon create(
            String code,
            String description,
            BigDecimal discountValue,
            OffsetDateTime expirationDate,
            boolean published
    ) {
        return new Coupon(
                UUID.randomUUID(),
                code,
                description,
                discountValue,
                expirationDate,
                published,
                false,
                published ? CouponStatus.ACTIVE : CouponStatus.INACTIVE
        );
    }

    public void softDelete() {
        if (CouponStatus.DELETED.equals(status)) {
            throw new CouponAlreadyDeletedException(id);
        }

        this.status = CouponStatus.DELETED;
    }

    private static String validateAndNormalizeCode(String rawCode) {
        if (rawCode == null || rawCode.isBlank()) {
            throw new InvalidCouponCodeException("Coupon code must be informed.");
        }

        String normalizedCode = rawCode.replaceAll("[^a-zA-Z0-9]", "").toUpperCase();
        if (normalizedCode.length() != STANDARD_CODE_LENGTH) {
            throw new InvalidCouponCodeException("Coupon code must contain exactly 6 alphanumeric characters after normalization.");
        }

        return normalizedCode;
    }

    private static String validateDescription(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Coupon description must be informed.");
        }

        return value.trim();
    }

    private static BigDecimal validateDiscountValue(BigDecimal value) {
        if (value == null || value.compareTo(MINIMUM_DISCOUNT_VALUE) < 0) {
            throw new InvalidCouponDiscountException(MINIMUM_DISCOUNT_VALUE);
        }

        return value.stripTrailingZeros();
    }

    private static OffsetDateTime validateExpirationDate(OffsetDateTime value) {
        if (value == null) {
            throw new InvalidCouponExpirationDateException("Coupon expiration date must be informed.");
        }

        if (value.isBefore(OffsetDateTime.now())) {
            throw new InvalidCouponExpirationDateException("Coupon expiration date cannot be in the past.");
        }

        return value;
    }

    public UUID getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getDiscountValue() {
        return discountValue;
    }

    public OffsetDateTime getExpirationDate() {
        return expirationDate;
    }

    public boolean isPublished() {
        return published;
    }

    public boolean isRedeemed() {
        return redeemed;
    }

    public CouponStatus getStatus() {
        return status;
    }
}
