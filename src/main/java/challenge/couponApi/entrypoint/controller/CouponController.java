package challenge.couponApi.entrypoint.controller;

import challenge.couponApi.domain.usecase.CreateCouponUseCase;
import challenge.couponApi.domain.usecase.DeleteCouponUseCase;
import challenge.couponApi.domain.usecase.GetCouponUseCase;
import challenge.couponApi.entrypoint.dto.CouponResponse;
import challenge.couponApi.entrypoint.dto.CreateCouponRequest;
import challenge.couponApi.entrypoint.mapper.EntrypointCouponMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/coupon")
@Tag(name = "Coupon", description = "Coupon API")
public class CouponController {

    private static final Logger log = LoggerFactory.getLogger(CouponController.class);

    private final CreateCouponUseCase createCouponUseCase;
    private final GetCouponUseCase getCouponUseCase;
    private final DeleteCouponUseCase deleteCouponUseCase;
    private final EntrypointCouponMapper mapper;

    public CouponController(
            CreateCouponUseCase createCouponUseCase,
            GetCouponUseCase getCouponUseCase,
            DeleteCouponUseCase deleteCouponUseCase,
            EntrypointCouponMapper mapper
    ) {
        this.createCouponUseCase = createCouponUseCase;
        this.getCouponUseCase = getCouponUseCase;
        this.deleteCouponUseCase = deleteCouponUseCase;
        this.mapper = mapper;
    }

    @PostMapping
    @Operation(summary = "Create a coupon", description = "Creates a new coupon applying all business rules")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Coupon created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data")
    })
    public ResponseEntity<CouponResponse> create(@Valid @RequestBody CreateCouponRequest request) {
        log.info("Creating coupon with code={}", request.code());
        var input = mapper.toInput(request);
        var output = createCouponUseCase.execute(input);
        log.info("Coupon created successfully with id={}", output.id());
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(output));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a coupon by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Coupon found"),
            @ApiResponse(responseCode = "404", description = "Coupon not found")
    })
    public ResponseEntity<CouponResponse> getById(
            @Parameter(description = "Coupon UUID", example = "df7ddff3-03f5-4362-9bf5-5a5a8ce47b93")
            @PathVariable UUID id
    ) {
        log.info("Find coupon by={}", id);
        var output = getCouponUseCase.execute(id);
        log.info("Coupon found with code={} and id={}", id, output.code());
        return ResponseEntity.ok(mapper.toResponse(output));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a coupon (soft delete)")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Coupon deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Coupon not found"),
            @ApiResponse(responseCode = "409", description = "Coupon already deleted")
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "Coupon UUID", example = "df7ddff3-03f5-4362-9bf5-5a5a8ce47b93")
            @PathVariable UUID id
    ) {
        log.info("Deleting coupon by id={}", id);
        deleteCouponUseCase.execute(id);
        log.info("Coupon deleted successfully by id={}", id);
        return ResponseEntity.noContent().build();
    }
}
