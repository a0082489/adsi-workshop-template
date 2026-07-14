package com.example.attendance.company;

import com.example.attendance.common.exception.ResourceNotFoundException;
import com.example.attendance.company.dto.WorkRulesUpdateRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CompanyServiceImpl implements CompanyService {

    private final CompanyRepository companyRepository;

    public CompanyServiceImpl(CompanyRepository companyRepository) {
        this.companyRepository = companyRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Company findById(Long id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("企業が見つかりません"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Company> findAll() {
        return companyRepository.findAll();
    }

    @Override
    public Company create(Company company) {
        return companyRepository.save(company);
    }

    @Override
    public Company updateWorkRules(Long id, Company workRules) {
        Company company = findById(id);

        if (workRules.getCoreTimeStart() != null) {
            company.setCoreTimeStart(workRules.getCoreTimeStart());
        }
        if (workRules.getCoreTimeEnd() != null) {
            company.setCoreTimeEnd(workRules.getCoreTimeEnd());
        }
        if (workRules.getStandardWorkingHours() != null) {
            company.setStandardWorkingHours(workRules.getStandardWorkingHours());
        }
        if (workRules.getBreakHours() != null) {
            company.setBreakHours(workRules.getBreakHours());
        }
        if (workRules.getOvertimeCalcRule() != null) {
            company.setOvertimeCalcRule(workRules.getOvertimeCalcRule());
        }

        return companyRepository.save(company);
    }

    public Company updateWorkRules(Long id, WorkRulesUpdateRequest request) {
        Company workRules = Company.builder()
                .coreTimeStart(request.coreTimeStart())
                .coreTimeEnd(request.coreTimeEnd())
                .standardWorkingHours(request.standardWorkingHours())
                .breakHours(request.breakHours())
                .overtimeCalcRule(request.overtimeCalcRule())
                .build();
        return updateWorkRules(id, workRules);
    }
}
