# DB 設計

Flyway マイグレーションで管理する。DDL は `src/main/resources/db/migration/` に配置。

## ER 図

```
┌──────────────┐       ┌──────────────────┐
│   companies  │       │    employees     │
├──────────────┤       ├──────────────────┤
│ id (PK)      │──┐    │ id (PK)          │
│ name         │  │    │ employee_code    │
│ core_time_   │  └───>│ company_id (FK)  │
│   start      │       │ name             │
│ core_time_end│       │ email (UNIQUE)   │
│ standard_    │       │ password_hash    │
│   working_   │       │ role             │
│   hours      │  ┌───>│ approver_id (FK) │──┐
│ break_hours  │  │    │ hire_date        │  │
│ overtime_    │  │    │ active           │  │
│   calc_rule  │  │    │ created_at       │  │
│ created_at   │  │    │ updated_at       │  │
│ updated_at   │  │    │ version          │  │
│ version      │  │    └──────────────────┘  │
└──────────────┘  │             │             │
                  └─────────────┼─────────────┘
                                │ (self-ref)
          ┌─────────────────────┼──────────────────────┐
          │                     │                      │
          ▼                     ▼                      ▼
┌──────────────────┐  ┌──────────────────┐  ┌──────────────────┐
│   attendances    │  │  applications    │  │  monthly_reports │
├──────────────────┤  ├──────────────────┤  ├──────────────────┤
│ id (PK)          │  │ id (PK)          │  │ id (PK)          │
│ employee_id (FK) │  │ employee_id (FK) │  │ employee_id (FK) │
│ work_date        │  │ approver_id (FK) │  │ year_month       │
│ clock_in         │  │ type             │  │ working_days     │
│ clock_out        │  │ status           │  │ total_working_   │
│ working_minutes  │  │ target_date      │  │   minutes        │
│ modified         │  │ leave_type_id(FK)│  │ overtime_minutes │
│ created_at       │  │ overtime_minutes │  │ leave_days_taken │
│ updated_at       │  │ reason           │  │ created_at       │
│ version          │  │ approved_at      │  │ updated_at       │
└──────────────────┘  │ rejection_reason │  │ version          │
                      │ created_at       │  └──────────────────┘
                      │ updated_at       │
                      │ version          │
                      └──────────────────┘

┌──────────────────┐  ┌──────────────────┐
│   leave_types    │  │  leave_balances  │
├──────────────────┤  ├──────────────────┤
│ id (PK)          │  │ id (PK)          │
│ company_id (FK)  │  │ employee_id (FK) │
│ name             │  │ leave_type_id(FK)│
│ category         │  │ fiscal_year      │
│ paid_flag        │  │ granted_days     │
│ active           │  │ used_days        │
│ created_at       │  │ created_at       │
│ updated_at       │  │ updated_at       │
│ version          │  │ version          │
└──────────────────┘  └──────────────────┘
```

---

## テーブル定義

### departments

| カラム | 型 | 制約 | 説明 |
|--------|-----|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | |
| company_id | BIGINT | FK → companies.id, NOT NULL | |
| name | VARCHAR(100) | NOT NULL | 部署名 |
| parent_id | BIGINT | FK → departments.id, NULL | 親部署（NULL = 最上位） |
| active | BOOLEAN | NOT NULL, DEFAULT TRUE | |
| created_at | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP | |
| updated_at | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE | |
| version | BIGINT | NOT NULL, DEFAULT 0 | 楽観ロック |

**UNIQUE制約**: (company_id, name)

---

### companies

| カラム | 型 | 制約 | 説明 |
|--------|-----|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | |
| name | VARCHAR(100) | NOT NULL | 企業名 |
| core_time_start | TIME | NULL | コアタイム開始 |
| core_time_end | TIME | NULL | コアタイム終了 |
| standard_working_hours | DECIMAL(3,1) | NOT NULL, DEFAULT 8.0 | 所定労働時間 |
| break_hours | DECIMAL(3,1) | NOT NULL, DEFAULT 1.0 | 休憩時間 |
| overtime_calc_rule | TEXT | NULL | 残業計算ルール（JSON） |
| created_at | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP | |
| updated_at | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE | |
| version | BIGINT | NOT NULL, DEFAULT 0 | 楽観ロック |

---

### employees

| カラム | 型 | 制約 | 説明 |
|--------|-----|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | |
| employee_code | VARCHAR(20) | NOT NULL | 社員コード |
| company_id | BIGINT | FK → companies.id, NOT NULL | |
| department_id | BIGINT | FK → departments.id, NULL | 所属部署（NULL = 未配属） |
| name | VARCHAR(100) | NOT NULL | 氏名 |
| email | VARCHAR(255) | UNIQUE, NOT NULL | ログインID |
| password_hash | VARCHAR(255) | NOT NULL | BCryptハッシュ |
| role | VARCHAR(20) | NOT NULL | SUPER_ADMIN / COMPANY_ADMIN / MANAGER / EMPLOYEE |
| approver_id | BIGINT | FK → employees.id, NULL | 承認者 |
| hire_date | DATE | NOT NULL | 入社日 |
| active | BOOLEAN | NOT NULL, DEFAULT TRUE | |
| login_failure_count | INTEGER | NOT NULL, DEFAULT 0 | ログイン失敗回数 |
| locked_until | TIMESTAMP | NULL | アカウントロック解除日時 |
| created_at | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP | |
| updated_at | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE | |
| version | BIGINT | NOT NULL, DEFAULT 0 | |

**UNIQUE制約**: (company_id, employee_code)

---

### attendances

| カラム | 型 | 制約 | 説明 |
|--------|-----|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | |
| employee_id | BIGINT | FK → employees.id, NOT NULL | |
| work_date | DATE | NOT NULL | 勤務日 |
| clock_in | TIMESTAMP | NULL | 出勤時刻 |
| clock_out | TIMESTAMP | NULL | 退勤時刻 |
| working_minutes | INTEGER | NULL | 実労働時間（分） |
| modified | BOOLEAN | NOT NULL, DEFAULT FALSE | 修正済フラグ |
| created_at | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP | |
| updated_at | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE | |
| version | BIGINT | NOT NULL, DEFAULT 0 | |

**UNIQUE制約**: (employee_id, work_date)

---

### leave_types

| カラム | 型 | 制約 | 説明 |
|--------|-----|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | |
| company_id | BIGINT | FK → companies.id, NULL | NULL = 全社共通 |
| name | VARCHAR(50) | NOT NULL | 休暇名 |
| category | VARCHAR(20) | NOT NULL | ANNUAL / HALF_DAY / SPECIAL |
| paid_flag | BOOLEAN | NOT NULL, DEFAULT TRUE | |
| active | BOOLEAN | NOT NULL, DEFAULT TRUE | |
| created_at | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP | |
| updated_at | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE | |
| version | BIGINT | NOT NULL, DEFAULT 0 | |

---

### leave_balances

| カラム | 型 | 制約 | 説明 |
|--------|-----|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | |
| employee_id | BIGINT | FK → employees.id, NOT NULL | |
| leave_type_id | BIGINT | FK → leave_types.id, NOT NULL | |
| fiscal_year | INTEGER | NOT NULL | 年度 |
| granted_days | DECIMAL(4,1) | NOT NULL | 付与日数 |
| used_days | DECIMAL(4,1) | NOT NULL, DEFAULT 0 | 消化日数 |
| created_at | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP | |
| updated_at | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE | |
| version | BIGINT | NOT NULL, DEFAULT 0 | |

**UNIQUE制約**: (employee_id, leave_type_id, fiscal_year)

---

### applications

| カラム | 型 | 制約 | 説明 |
|--------|-----|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | |
| employee_id | BIGINT | FK → employees.id, NOT NULL | 申請者 |
| approver_id | BIGINT | FK → employees.id, NOT NULL | 承認者 |
| type | VARCHAR(20) | NOT NULL | LEAVE / OVERTIME |
| status | VARCHAR(20) | NOT NULL, DEFAULT 'PENDING' | PENDING / APPROVED / REJECTED |
| start_date | DATE | NOT NULL | 開始日 |
| end_date | DATE | NOT NULL | 終了日（単日の場合は start_date と同じ） |
| half_day_type | VARCHAR(10) | NULL | AM / PM（半休の場合のみ） |
| leave_type_id | BIGINT | FK → leave_types.id, NULL | 休暇申請時 |
| overtime_minutes | INTEGER | NULL | 残業申請時（分） |
| reason | VARCHAR(500) | NULL | 申請理由 |
| approved_at | TIMESTAMP | NULL | 承認/却下日時 |
| rejection_reason | VARCHAR(500) | NULL | 却下理由 |
| created_at | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP | |
| updated_at | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE | |
| version | BIGINT | NOT NULL, DEFAULT 0 | |

**CHECK制約**: half_day_type IS NULL OR (start_date = end_date)

---

### monthly_reports

| カラム | 型 | 制約 | 説明 |
|--------|-----|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | |
| employee_id | BIGINT | FK → employees.id, NOT NULL | |
| year_month | VARCHAR(7) | NOT NULL | 'YYYY-MM' 形式 |
| working_days | INTEGER | NOT NULL | 出勤日数 |
| total_working_minutes | INTEGER | NOT NULL | 総労働時間（分） |
| overtime_minutes | INTEGER | NOT NULL | 残業時間（分） |
| leave_days_taken | DECIMAL(4,1) | NOT NULL, DEFAULT 0 | 有給消化日数 |
| created_at | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP | |
| updated_at | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE | |
| version | BIGINT | NOT NULL, DEFAULT 0 | |

**UNIQUE制約**: (employee_id, year_month)

---

### device_tokens

| カラム | 型 | 制約 | 説明 |
|--------|-----|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | |
| employee_id | BIGINT | FK → employees.id, NOT NULL | |
| token | VARCHAR(512) | UNIQUE, NOT NULL | FCM/APNs デバイストークン |
| platform | VARCHAR(10) | NOT NULL | IOS / ANDROID |
| active | BOOLEAN | NOT NULL, DEFAULT TRUE | |
| created_at | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP | |
| updated_at | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE | |

---

### token_blacklist

| カラム | 型 | 制約 | 説明 |
|--------|-----|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | |
| jti | VARCHAR(255) | UNIQUE, NOT NULL | JWT ID |
| expires_at | TIMESTAMP | NOT NULL | JWT の有効期限（期限後に削除可能） |
| created_at | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP | |

---

## インデックス

| テーブル | インデックス | カラム |
|---------|------------|--------|
| departments | idx_dept_company | company_id |
| employees | idx_emp_company | company_id |
| employees | idx_emp_department | department_id |
| employees | idx_emp_email | email |
| attendances | idx_att_emp_date | employee_id, work_date |
| applications | idx_app_approver_status | approver_id, status |
| applications | idx_app_employee | employee_id |
| applications | idx_app_start_date | employee_id, start_date |
| leave_balances | idx_lb_emp_year | employee_id, fiscal_year |
| monthly_reports | idx_mr_emp_month | employee_id, year_month |
| device_tokens | idx_dt_employee | employee_id |
| token_blacklist | idx_tb_expires | expires_at |

---

## DB エンジン・前提

- **RDBMS**: PostgreSQL 15+
- **文字コード**: UTF-8
- **タイムゾーン**: Asia/Tokyo（TIMESTAMP は UTC 保存、表示時に変換）
- **マイグレーション**: Flyway
- **命名規則**: snake_case
