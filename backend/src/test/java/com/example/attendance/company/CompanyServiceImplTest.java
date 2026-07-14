package com.example.attendance.company;

import com.example.attendance.common.exception.ResourceNotFoundException;
import com.example.attendance.company.dto.WorkRulesUpdateRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompanyServiceImplTest {

    @Mock
    private CompanyRepository companyRepository;

    private CompanyServiceImpl companyService;

    private Company company;

    @BeforeEach
    void setUp() {
        companyService = new CompanyServiceImpl(companyRepository);
        company = Company.builder()
                .id(1L)
                .name("テスト株式会社")
                .standardWorkingHours(new BigDecimal("8.0"))
                .breakHours(new BigDecimal("1.0"))
                .build();
    }

    @Test
    @DisplayName("updateWorkRules: 勤務ルールが更新される")
    void updateWorkRules_valid_updatesCompany() {
        when(companyRepository.findById(1L)).thenReturn(Optional.of(company));
        when(companyRepository.save(any(Company.class))).thenAnswer(inv -> inv.getArgument(0));

        var request = new WorkRulesUpdateRequest(
                LocalTime.of(10, 0),
                LocalTime.of(15, 0),
                new BigDecimal("7.5"),
                new BigDecimal("1.0"),
                null
        );

        Company result = companyService.updateWorkRules(1L, request);

        assertThat(result.getCoreTimeStart()).isEqualTo(LocalTime.of(10, 0));
        assertThat(result.getCoreTimeEnd()).isEqualTo(LocalTime.of(15, 0));
        assertThat(result.getStandardWorkingHours()).isEqualByComparingTo(new BigDecimal("7.5"));
    }

    @Test
    @DisplayName("updateWorkRules: 企業が存在しない場合はResourceNotFoundException")
    void updateWorkRules_notFound_throws() {
        when(companyRepository.findById(99L)).thenReturn(Optional.empty());

        var request = new WorkRulesUpdateRequest(null, null, null, null, null);

        assertThatThrownBy(() -> companyService.updateWorkRules(99L, request))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
