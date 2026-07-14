package com.example.attendance.attendance;

import com.example.attendance.attendance.dto.AttendanceModifyRequest;
import com.example.attendance.attendance.dto.AttendanceResponse;
import com.example.attendance.common.exception.ConflictException;
import com.example.attendance.common.exception.GlobalExceptionHandler;
import com.example.attendance.config.JwtAuthenticationFilter;
import com.example.attendance.config.JwtTokenProvider;
import com.example.attendance.config.SecurityConfig;
import com.example.attendance.employee.Employee;
import com.example.attendance.employee.Role;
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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AttendanceController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, GlobalExceptionHandler.class})
@ActiveProfiles("test")
class AttendanceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AttendanceService attendanceService;

    @MockitoBean
    private JwtTokenProvider jwtTokenProvider;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        when(jwtTokenProvider.validateToken("valid-token")).thenReturn(true);
        when(jwtTokenProvider.getEmployeeId("valid-token")).thenReturn(1L);
        when(jwtTokenProvider.getRole("valid-token")).thenReturn("EMPLOYEE");
    }

    private Attendance buildAttendance(LocalDate date, LocalDateTime clockIn, LocalDateTime clockOut, Integer minutes) {
        return Attendance.builder()
                .id(1L)
                .employee(Employee.builder().id(1L).name("田中太郎").role(Role.EMPLOYEE).build())
                .workDate(date)
                .clockIn(clockIn)
                .clockOut(clockOut)
                .workingMinutes(minutes)
                .modified(false)
                .build();
    }

    @Test
    @DisplayName("POST /clock-in: 認証済みで200と勤怠レスポンスが返る")
    void clockIn_authenticated_returns200() throws Exception {
        LocalDate today = LocalDate.now();
        Attendance attendance = buildAttendance(today, LocalDateTime.now(), null, null);
        when(attendanceService.clockIn(1L)).thenReturn(attendance);

        mockMvc.perform(post("/api/v1/attendance/clock-in")
                        .header("Authorization", "Bearer valid-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.workDate").exists())
                .andExpect(jsonPath("$.clockIn").exists());
    }

    @Test
    @DisplayName("POST /clock-in: 既打刻で409")
    void clockIn_alreadyClockedIn_returns409() throws Exception {
        when(attendanceService.clockIn(1L)).thenThrow(new ConflictException("本日は既に出勤打刻済みです"));

        mockMvc.perform(post("/api/v1/attendance/clock-in")
                        .header("Authorization", "Bearer valid-token"))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("POST /clock-out: 認証済みで200とworkingMinutes含むレスポンス")
    void clockOut_authenticated_returns200WithMinutes() throws Exception {
        LocalDate today = LocalDate.now();
        Attendance attendance = buildAttendance(today, today.atTime(9, 0), today.atTime(18, 0), 480);
        when(attendanceService.clockOut(1L)).thenReturn(attendance);

        mockMvc.perform(post("/api/v1/attendance/clock-out")
                        .header("Authorization", "Bearer valid-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.workingMinutes").value(480));
    }

    @Test
    @DisplayName("PUT /{date}: 打刻修正で200")
    void modifyAttendance_valid_returns200() throws Exception {
        LocalDate date = LocalDate.of(2026, 7, 14);
        LocalDateTime newClockIn = date.atTime(8, 30);
        LocalDateTime newClockOut = date.atTime(18, 30);
        Attendance modified = buildAttendance(date, newClockIn, newClockOut, 540);

        when(attendanceService.modifyAttendance(eq(1L), eq(date), any(), any())).thenReturn(modified);

        var request = new AttendanceModifyRequest(newClockIn, newClockOut);
        mockMvc.perform(put("/api/v1/attendance/2026-07-14")
                        .header("Authorization", "Bearer valid-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.workingMinutes").value(540));
    }

    @Test
    @DisplayName("GET ?yearMonth: 月次一覧で200")
    void getMonthly_valid_returns200() throws Exception {
        LocalDate date1 = LocalDate.of(2026, 7, 1);
        LocalDate date2 = LocalDate.of(2026, 7, 2);
        List<Attendance> list = List.of(
                buildAttendance(date1, date1.atTime(9, 0), date1.atTime(18, 0), 480),
                buildAttendance(date2, date2.atTime(9, 0), date2.atTime(18, 0), 480)
        );
        when(attendanceService.getMonthlyAttendance(1L, 2026, 7)).thenReturn(list);

        mockMvc.perform(get("/api/v1/attendance")
                        .param("yearMonth", "2026-07")
                        .header("Authorization", "Bearer valid-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @DisplayName("認証なしで401")
    void noAuth_returns401() throws Exception {
        mockMvc.perform(post("/api/v1/attendance/clock-in"))
                .andExpect(status().isUnauthorized());
    }
}
