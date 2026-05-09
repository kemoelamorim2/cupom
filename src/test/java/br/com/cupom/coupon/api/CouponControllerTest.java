package br.com.cupom.coupon.api;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.cupom.coupon.domain.Coupon;
import br.com.cupom.coupon.domain.CouponStatus;
import br.com.cupom.coupon.infra.persistence.CouponEntity;
import br.com.cupom.coupon.infra.persistence.SpringDataCouponJpaRepository;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class CouponControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SpringDataCouponJpaRepository couponJpaRepository;

    @BeforeEach
    void cleanUp() {
        couponJpaRepository.deleteAll();
    }

    @Test
    void shouldCreateCoupon() throws Exception {
        String requestBody = """
                {
                  "code": "ABC-123",
                  "description": "Discount coupon",
                  "discountValue": 0.8,
                  "expirationDate": "%s",
                  "published": true
                }
                """.formatted(OffsetDateTime.now().plusDays(3));

        mockMvc.perform(post("/coupon")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/coupon/")))
                .andExpect(jsonPath("$.code").value("ABC123"))
                .andExpect(jsonPath("$.status").value(CouponStatus.ACTIVE.name()))
                .andExpect(jsonPath("$.published").value(true))
                .andExpect(jsonPath("$.redeemed").value(false));
    }

    @Test
    void shouldReturnBadRequestForPastExpirationDate() throws Exception {
        String requestBody = """
                {
                  "code": "ABC-123",
                  "description": "Discount coupon",
                  "discountValue": 0.8,
                  "expirationDate": "%s",
                  "published": false
                }
                """.formatted(OffsetDateTime.now().minusDays(1));

        mockMvc.perform(post("/coupon")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details", hasItem("Coupon expiration date cannot be in the past.")));
    }

    @Test
    void shouldReturnBadRequestWhenRequiredFieldIsMissing() throws Exception {
        String requestBody = """
                {
                  "description": "Discount coupon",
                  "discountValue": 0.8,
                  "expirationDate": "%s"
                }
                """.formatted(OffsetDateTime.now().plusDays(1));

        mockMvc.perform(post("/coupon")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details", hasItem("code: code is required")));
    }

    @Test
    void shouldReturnBadRequestWhenRequiredFieldsAreNull() throws Exception {
        String requestBody = """
                {
                  "code": null,
                  "description": null,
                  "discountValue": null,
                  "expirationDate": null,
                  "published": false
                }
                """;

        mockMvc.perform(post("/coupon")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details", hasItem("code: code is required")))
                .andExpect(jsonPath("$.details", hasItem("description: description is required")))
                .andExpect(jsonPath("$.details", hasItem("discountValue: discountValue is required")))
                .andExpect(jsonPath("$.details", hasItem("expirationDate: expirationDate is required")));
    }

    @Test
    void shouldReturnCouponById() throws Exception {
        Coupon coupon = couponJpaRepository.save(CouponEntity.fromDomain(Coupon.create(
                "ABC123",
                "Discount coupon",
                BigDecimal.ONE,
                OffsetDateTime.now().plusDays(2),
                false
        ))).toDomain();

        mockMvc.perform(get("/coupon/{id}", coupon.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(coupon.getId().toString()))
                .andExpect(jsonPath("$.status").value(CouponStatus.INACTIVE.name()));
    }

    @Test
    void shouldReturnNotFoundForUnknownCoupon() throws Exception {
        mockMvc.perform(get("/coupon/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldSoftDeleteCoupon() throws Exception {
        Coupon coupon = couponJpaRepository.save(CouponEntity.fromDomain(Coupon.create(
                "ABC123",
                "Discount coupon",
                BigDecimal.ONE,
                OffsetDateTime.now().plusDays(2),
                false
        ))).toDomain();

        mockMvc.perform(delete("/coupon/{id}", coupon.getId()))
                .andExpect(status().isNoContent());

        Coupon deletedCoupon = couponJpaRepository.findById(coupon.getId())
                .orElseThrow()
                .toDomain();
        Assertions.assertEquals(CouponStatus.DELETED, deletedCoupon.getStatus());
    }

    @Test
    void shouldReturnConflictWhenDeletingCouponTwice() throws Exception {
        Coupon coupon = couponJpaRepository.save(CouponEntity.fromDomain(Coupon.create(
                "ABC123",
                "Discount coupon",
                BigDecimal.ONE,
                OffsetDateTime.now().plusDays(2),
                false
        ))).toDomain();

        mockMvc.perform(delete("/coupon/{id}", coupon.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/coupon/{id}", coupon.getId()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.details", hasItem(containsString("has already been deleted"))));
    }
}
