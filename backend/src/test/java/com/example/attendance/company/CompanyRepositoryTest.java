package com.example.attendance.company;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class CompanyRepositoryTest {

    @Autowired
    private CompanyRepository companyRepository;

    @Test
    @DisplayName("企業を保存して取得できる")
    void save_andFindById_returnsCompany() {
        Company company = Company.builder()
                .name("テスト株式会社")
                .standardWorkingHours(new BigDecimal("8.0"))
                .breakHours(new BigDecimal("1.0"))
                .build();

        Company saved = companyRepository.save(company);

        assertThat(saved.getId()).isNotNull();
        assertThat(companyRepository.findById(saved.getId()))
                .isPresent()
                .hasValueSatisfying(c -> {
                    assertThat(c.getName()).isEqualTo("テスト株式会社");
                    assertThat(c.getStandardWorkingHours()).isEqualByComparingTo(new BigDecimal("8.0"));
                });
    }
}
