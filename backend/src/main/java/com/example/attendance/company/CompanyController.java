package com.example.attendance.company;

import com.example.attendance.company.dto.CompanyResponse;
import com.example.attendance.company.dto.WorkRulesUpdateRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/companies")
public class CompanyController {

    private final CompanyServiceImpl companyService;

    public CompanyController(CompanyServiceImpl companyService) {
        this.companyService = companyService;
    }

    @PutMapping("/{id}/work-rules")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'COMPANY_ADMIN')")
    public ResponseEntity<CompanyResponse> updateWorkRules(
            @PathVariable Long id,
            @RequestBody WorkRulesUpdateRequest request) {
        Company updated = companyService.updateWorkRules(id, request);
        return ResponseEntity.ok(CompanyResponse.from(updated));
    }
}
