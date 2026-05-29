package challenge.couponApi.entrypoint;

import challenge.couponApi.domain.exception.CouponAlreadyDeletedException;
import challenge.couponApi.domain.exception.CouponExpiredExpirationDateException;
import challenge.couponApi.domain.exception.CouponInvalidCodeException;
import challenge.couponApi.domain.exception.CouponNotFoundException;
import challenge.couponApi.domain.model.CouponStatus;
import challenge.couponApi.domain.usecase.CreateCouponUseCase;
import challenge.couponApi.domain.usecase.DeleteCouponUseCase;
import challenge.couponApi.domain.usecase.GetCouponUseCase;
import challenge.couponApi.domain.usecase.output.CreateCouponOutput;
import challenge.couponApi.domain.usecase.output.GetCouponOutput;
import challenge.couponApi.entrypoint.controller.CouponController;
import challenge.couponApi.entrypoint.dto.CouponResponse;
import challenge.couponApi.entrypoint.handler.GlobalExceptionHandler;
import challenge.couponApi.entrypoint.mapper.EntrypointCouponMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CouponController.class)
@Import(GlobalExceptionHandler.class)
@DisplayName("CouponController")
class CouponControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CreateCouponUseCase createCouponUseCase;

    @MockBean
    private GetCouponUseCase getCouponUseCase;

    @MockBean
    private DeleteCouponUseCase deleteCouponUseCase;

    @MockBean
    private EntrypointCouponMapper mapper;

    private static final Instant FUTURE = Instant.now().plus(30, ChronoUnit.DAYS);

    private CreateCouponOutput fakeCreateOutput(UUID id, CouponStatus status) {
        return new CreateCouponOutput(id, "ABC123", "desc", new BigDecimal("1.0"), FUTURE, status, false, false);
    }

    private GetCouponOutput fakeGetOutput(UUID id, CouponStatus status) {
        return new GetCouponOutput(id, "ABC123", "desc", new BigDecimal("1.0"), FUTURE, status, false, false);
    }

    @BeforeEach
    void setUp() {
        // Mock mapper behavior
        when(mapper.toResponse(any(CreateCouponOutput.class))).thenAnswer(inv -> {
            CreateCouponOutput output = inv.getArgument(0);
            return new CouponResponse(output.id(), output.code(), output.description(),
                    output.discountValue(), output.expirationDate(), output.status(), output.published(), output.redeemed());
        });

        when(mapper.toResponse(any(GetCouponOutput.class))).thenAnswer(inv -> {
            GetCouponOutput output = inv.getArgument(0);
            return new CouponResponse(output.id(), output.code(), output.description(),
                    output.discountValue(), output.expirationDate(), output.status(), output.published(), output.redeemed());
        });
    }

    @Test
    @DisplayName("POST /coupon - should return 201 with coupon response")
    void shouldReturn201OnCreate() throws Exception {
        UUID id = UUID.randomUUID();
        when(createCouponUseCase.execute(any())).thenReturn(fakeCreateOutput(id, CouponStatus.INACTIVE));

        Map<String, Object> body = Map.of(
                "code", "ABC-123",
                "description", "Test coupon",
                "discountValue", 0.8,
                "expirationDate", FUTURE.toString()
        );

        mockMvc.perform(post("/coupon")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.code").value("ABC123"))
                .andExpect(jsonPath("$.status").value("INACTIVE"));

        verify(createCouponUseCase, times(1)).execute(any());
    }

    @Test
    @DisplayName("POST /coupon - should return 400 on invalid code")
    void shouldReturn400OnInvalidCode() throws Exception {
        when(createCouponUseCase.execute(any()))
                .thenThrow(new CouponInvalidCodeException("Invalid code"));

        Map<String, Object> body = Map.of(
                "code", "AB1",
                "description", "Test",
                "discountValue", 1.0,
                "expirationDate", FUTURE.toString()
        );

        mockMvc.perform(post("/coupon")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /coupon - should return 400 on expired date")
    void shouldReturn400OnExpiredDate() throws Exception {
        when(createCouponUseCase.execute(any()))
                .thenThrow(new CouponExpiredExpirationDateException("Expiration date in the past"));

        Map<String, Object> body = Map.of(
                "code", "ABC123",
                "description", "Test",
                "discountValue", 1.0,
                "expirationDate", FUTURE.toString()
        );

        mockMvc.perform(post("/coupon")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /coupon - should return 400 when required fields are missing")
    void shouldReturn400WhenFieldsMissing() throws Exception {
        Map<String, Object> body = Map.of("code", "ABC123");

        mockMvc.perform(post("/coupon")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(createCouponUseCase);
    }

    @Test
    @DisplayName("GET /coupon/{id} - should return 200 with coupon")
    void shouldReturn200OnGet() throws Exception {
        UUID id = UUID.randomUUID();
        when(getCouponUseCase.execute(any())).thenReturn(fakeGetOutput(id, CouponStatus.ACTIVE));

        mockMvc.perform(get("/coupon/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.code").value("ABC123"));

        verify(getCouponUseCase, times(1)).execute(any());
    }

    @Test
    @DisplayName("GET /coupon/{id} - should return 404 when not found")
    void shouldReturn404OnGet() throws Exception {
        UUID id = UUID.randomUUID();
        when(getCouponUseCase.execute(any())).thenThrow(new CouponNotFoundException("Not found"));

        mockMvc.perform(get("/coupon/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /coupon/{id} - should return 204 on successful delete")
    void shouldReturn204OnDelete() throws Exception {
        UUID id = UUID.randomUUID();
        doNothing().when(deleteCouponUseCase).execute(any());

        mockMvc.perform(delete("/coupon/" + id))
                .andExpect(status().isNoContent());

        verify(deleteCouponUseCase, times(1)).execute(any());
    }

    @Test
    @DisplayName("DELETE /coupon/{id} - should return 404 when not found")
    void shouldReturn404OnDelete() throws Exception {
        doThrow(new CouponNotFoundException("Not found")).when(deleteCouponUseCase).execute(any());

        mockMvc.perform(delete("/coupon/" + UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /coupon/{id} - should return 409 when already deleted")
    void shouldReturn409OnDelete() throws Exception {
        doThrow(new CouponAlreadyDeletedException("Already deleted")).when(deleteCouponUseCase).execute(any());

        mockMvc.perform(delete("/coupon/" + UUID.randomUUID()))
                .andExpect(status().isConflict());
    }
}
