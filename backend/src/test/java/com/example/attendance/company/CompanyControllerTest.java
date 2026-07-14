package com.example.attendance.company;

import com.example.attendance.common.exception.GlobalExceptionHandler;
import com.example.attendance.company.dto.WorkRulesUpdateRequest;
import com.example.attendance.config.JwtAuthenticationFilter;
import com.example.attendance.config.JwtTokenProvider;
import com.example.attendance.config.SecurityConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CompanyController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, GlobalExceptionHandler.class})
@ActiveProfiles("test")
class CompanyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CompanyServiceImpl companyService;

    @MockitoBean
    private JwtTokenProvider jwtTokenProvider;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }

    @Test
    @DisplayName("PUT /companies/{id}/work-rules: COMPANY_ADMINで200が返る")
    void updateWorkRules_companyAdmin_returns200() throws Exception {
        when(jwtTokenProvider.validateToken("admin-token")).thenReturn(true);
        when(jwtTokenProvider.getEmployeeId("admin-token")).thenReturn(1L);
        when(jwtTokenProvider.getRole("admin-token")).thenReturn("COMPANY_ADMIN");

        Company updated = Company.builder()
                .id(1L)
                .name("テスト株式会社")
                .coreTimeStart(LocalTime.of(10, 0))
                .coreTimeEnd(LocalTime.of(15, 0))
                .standardWorkingHours(new BigDecimal("7.5"))
                .breakHours(new BigDecimal("1.0"))
                .build();
        when(companyService.updateWorkRules(eq(1L), any(WorkRulesUpdateRequest.class))).thenReturn(updated);

        var request = new WorkRulesUpdateRequest(
                LocalTime.of(10, 0), LocalTime.of(15, 0),
                new BigDecimal("7.5"), new BigDecimal("1.0"), null);

        mockMvc.perform(put("/api/v1/companies/1/work-rules")
                        .header("Authorization", "Bearer admin-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.coreTimeStart").value("10:00:00"))
                .andExpect(jsonPath("$.standardWorkingHours").value(7.5));
    }

    @Test
    @DisplayName("PUT /companies/{id}/work-rules: EMPLOYEEで403が返る")
    void updateWorkRules_employee_returns403() throws Exception {
        when(jwtTokenProvider.validateToken("emp-token")).thenReturn(true);
        when(jwtTokenProvider.getEmployeeId("emp-token")).thenReturn(2L);
        when(jwtTokenProvider.getRole("emp-token")).thenReturn("EMPLOYEE");

        var request = new WorkRulesUpdateRequest(null, null, null, null, null);

        mockMvc.perform(put("/api/v1/companies/1/work-rules")
                        .header("Authorization", "Bearer emp-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }
}
