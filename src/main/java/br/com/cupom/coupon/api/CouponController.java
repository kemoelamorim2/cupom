package br.com.cupom.coupon.api;

import br.com.cupom.coupon.application.CouponService;
import br.com.cupom.coupon.application.command.CreateCouponCommand;
import br.com.cupom.coupon.api.dto.ApiErrorResponse;
import br.com.cupom.coupon.api.dto.CouponResponse;
import br.com.cupom.coupon.api.dto.CreateCouponRequest;
import br.com.cupom.coupon.domain.Coupon;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/coupon")
@Tag(name = "coupon")
public class CouponController {

    private final CouponService couponService;

    public CouponController(CouponService couponService) {
        this.couponService = couponService;
    }

    @PostMapping
    @Operation(summary = "Create a coupon")
    @ApiResponse(responseCode = "201", description = "Coupon created")
    @ApiResponse(responseCode = "400", description = "Invalid request", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public ResponseEntity<CouponResponse> create(@Valid @RequestBody CreateCouponRequest request) {
        Coupon createdCoupon = couponService.create(new CreateCouponCommand(
                request.code(),
                request.description(),
                request.discountValue(),
                request.expirationDate(),
                request.publishedOrDefault()
        ));

        return ResponseEntity.created(URI.create("/coupon/" + createdCoupon.getId()))
                .body(CouponResponse.from(createdCoupon));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a coupon by id")
    @ApiResponse(responseCode = "200", description = "Coupon found")
    @ApiResponse(responseCode = "404", description = "Coupon not found", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public ResponseEntity<CouponResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(CouponResponse.from(couponService.findById(id)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft delete a coupon")
    @ApiResponse(responseCode = "204", description = "Coupon deleted")
    @ApiResponse(responseCode = "404", description = "Coupon not found", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Coupon already deleted", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        couponService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
