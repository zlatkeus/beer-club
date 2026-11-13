package pl.beerclub.beer_club.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.beerclub.beer_club.dto.*;
import pl.beerclub.beer_club.service.CouponService;

import java.util.List;

@RestController
@RequestMapping
@Tag(name = "Coupons", description = "Endpoints for coupon rewards catalog, client redemption, and employee coupon validation")
public class CouponController {

    private final CouponService couponService;

    public CouponController(CouponService couponService) {
        this.couponService = couponService;
    }

    // ================= CLIENT / PUBLIC ENDPOINTS =================

    @GetMapping("/api/coupons")
    @Operation(summary = "Get available coupon templates", description = "Browse rewards catalog of active coupons available for point redemption")
    public ResponseEntity<List<CouponTemplateResponseDto>> getAvailableCoupons() {
        return ResponseEntity.ok(couponService.getAvailableTemplates());
    }

    @GetMapping("/api/coupons/my")
    @Operation(summary = "Get user's coupons", description = "Retrieve list of all or active personal coupon codes for given customer email")
    public ResponseEntity<List<CouponResponseDto>> getMyCoupons(
            @RequestParam String email,
            @RequestParam(required = false, defaultValue = "false") boolean activeOnly) {
        return ResponseEntity.ok(couponService.getUserCoupons(email, activeOnly));
    }

    @PostMapping("/api/coupons/redeem")
    @Operation(summary = "Redeem coupon (JSON body)", description = "Exchange user's loyalty points for a personal voucher code")
    public ResponseEntity<CouponResponseDto> redeemCoupon(@Valid @RequestBody RedeemCouponRequest request) {
        CouponResponseDto coupon = couponService.redeemCoupon(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(coupon);
    }

    @PostMapping("/api/coupons/{couponId}/redeem")
    @Operation(summary = "Redeem coupon (Path variable)", description = "Alternative endpoint to exchange points for a coupon template by ID")
    public ResponseEntity<CouponResponseDto> redeemCouponByPath(
            @PathVariable String couponId,
            @RequestParam String email) {
        RedeemCouponRequest request = new RedeemCouponRequest(email, couponId);
        CouponResponseDto coupon = couponService.redeemCoupon(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(coupon);
    }

    // ================= EMPLOYEE ENDPOINTS =================

    @GetMapping("/api/employee/coupons/{code}/verify")
    @Operation(summary = "Verify coupon code (Employee)", description = "Check if a coupon code is valid, active, expired or already used")
    public ResponseEntity<CouponValidationResponseDto> verifyCoupon(@PathVariable String code) {
        return ResponseEntity.ok(couponService.verifyCoupon(code));
    }

    @PostMapping("/api/employee/coupons/{code}/use")
    @Operation(summary = "Redeem/use coupon (Employee)", description = "Mark a valid coupon code as USED upon customer purchase")
    public ResponseEntity<CouponResponseDto> useCoupon(@PathVariable String code) {
        return ResponseEntity.ok(couponService.useCoupon(code));
    }

    // ================= ADMIN ENDPOINTS =================

    @GetMapping("/api/admin/coupons")
    @Operation(summary = "Get all coupon templates (Admin)", description = "List all coupon templates including inactive ones")
    public ResponseEntity<List<CouponTemplateResponseDto>> getAllTemplates() {
        return ResponseEntity.ok(couponService.getAllTemplates());
    }

    @PostMapping("/api/admin/coupons")
    @Operation(summary = "Create coupon template (Admin)", description = "Add a new promotional reward template to catalog")
    public ResponseEntity<CouponTemplateResponseDto> createTemplate(@Valid @RequestBody CreateCouponTemplateRequest request) {
        CouponTemplateResponseDto created = couponService.createTemplate(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @DeleteMapping("/api/admin/coupons/{id}")
    @Operation(summary = "Delete coupon template (Admin)", description = "Remove a coupon template from catalog by ID")
    public ResponseEntity<Void> deleteTemplate(@PathVariable String id) {
        if (couponService.deleteTemplate(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
