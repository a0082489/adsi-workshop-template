package com.example.attendance.company;

import java.util.List;

public interface CompanyService {

    Company findById(Long id);

    List<Company> findAll();

    Company create(Company company);

    Company updateWorkRules(Long id, Company workRules);
}
