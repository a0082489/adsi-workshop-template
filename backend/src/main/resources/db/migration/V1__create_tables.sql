-- companies
CREATE TABLE companies (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    core_time_start TIME,
    core_time_end TIME,
    standard_working_hours DECIMAL(3,1) NOT NULL DEFAULT 8.0,
    break_hours DECIMAL(3,1) NOT NULL DEFAULT 1.0,
    overtime_calc_rule TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

-- employees
CREATE TABLE employees (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    employee_code VARCHAR(20) NOT NULL,
    company_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    approver_id BIGINT,
    hire_date DATE NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_employee_company FOREIGN KEY (company_id) REFERENCES companies(id),
    CONSTRAINT fk_employee_approver FOREIGN KEY (approver_id) REFERENCES employees(id),
    CONSTRAINT uk_employee_email UNIQUE (email),
    CONSTRAINT uk_employee_code_company UNIQUE (company_id, employee_code)
);

CREATE INDEX idx_emp_company ON employees(company_id);

-- attendances
CREATE TABLE attendances (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    work_date DATE NOT NULL,
    clock_in TIMESTAMP,
    clock_out TIMESTAMP,
    working_minutes INTEGER,
    modified BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_attendance_employee FOREIGN KEY (employee_id) REFERENCES employees(id),
    CONSTRAINT uk_attendance_emp_date UNIQUE (employee_id, work_date)
);

-- leave_types
CREATE TABLE leave_types (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    company_id BIGINT,
    name VARCHAR(50) NOT NULL,
    category VARCHAR(20) NOT NULL,
    paid_flag BOOLEAN NOT NULL DEFAULT TRUE,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_leave_type_company FOREIGN KEY (company_id) REFERENCES companies(id)
);

-- leave_balances
CREATE TABLE leave_balances (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    leave_type_id BIGINT NOT NULL,
    fiscal_year INTEGER NOT NULL,
    granted_days DECIMAL(4,1) NOT NULL,
    used_days DECIMAL(4,1) NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_lb_employee FOREIGN KEY (employee_id) REFERENCES employees(id),
    CONSTRAINT fk_lb_leave_type FOREIGN KEY (leave_type_id) REFERENCES leave_types(id),
    CONSTRAINT uk_lb_emp_type_year UNIQUE (employee_id, leave_type_id, fiscal_year)
);

CREATE INDEX idx_lb_emp_year ON leave_balances(employee_id, fiscal_year);

-- applications
CREATE TABLE applications (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    approver_id BIGINT NOT NULL,
    type VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    target_date DATE NOT NULL,
    leave_type_id BIGINT,
    overtime_minutes INTEGER,
    reason VARCHAR(500),
    approved_at TIMESTAMP,
    rejection_reason VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_app_employee FOREIGN KEY (employee_id) REFERENCES employees(id),
    CONSTRAINT fk_app_approver FOREIGN KEY (approver_id) REFERENCES employees(id),
    CONSTRAINT fk_app_leave_type FOREIGN KEY (leave_type_id) REFERENCES leave_types(id)
);

CREATE INDEX idx_app_approver_status ON applications(approver_id, status);
CREATE INDEX idx_app_employee ON applications(employee_id);

-- monthly_reports
CREATE TABLE monthly_reports (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    year_month VARCHAR(7) NOT NULL,
    working_days INTEGER NOT NULL,
    total_working_minutes INTEGER NOT NULL,
    overtime_minutes INTEGER NOT NULL,
    leave_days_taken DECIMAL(4,1) NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_mr_employee FOREIGN KEY (employee_id) REFERENCES employees(id),
    CONSTRAINT uk_mr_emp_month UNIQUE (employee_id, year_month)
);

CREATE INDEX idx_mr_emp_month ON monthly_reports(employee_id, year_month);
