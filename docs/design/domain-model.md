# ドメインモデル設計

## Entity 一覧

### Company（企業）

ホールディングス配下の法人。テナントに相当する。

| フィールド | 型 | 説明 |
|-----------|-----|------|
| id | Long | PK（自動採番） |
| name | String | 企業名 |
| coreTimeStart | LocalTime | コアタイム開始（null = コアタイムなし） |
| coreTimeEnd | LocalTime | コアタイム終了（null = コアタイムなし） |
| standardWorkingHours | BigDecimal | 1日の所定労働時間（デフォルト8.0） |
| breakHours | BigDecimal | 休憩時間（デフォルト1.0） |
| overtimeCalculationRule | String | 残業計算ルール（JSON形式） |
| createdAt | LocalDateTime | 作成日時 |
| updatedAt | LocalDateTime | 更新日時 |
| version | Long | 楽観ロック |

---

### Employee（社員）

| フィールド | 型 | 説明 |
|-----------|-----|------|
| id | Long | PK（自動採番） |
| employeeCode | String | 社員コード（企業内一意） |
| name | String | 氏名 |
| email | String | メールアドレス（ログインID） |
| passwordHash | String | パスワードハッシュ（BCrypt） |
| role | Role | ロール（SUPER_ADMIN / COMPANY_ADMIN / MANAGER / EMPLOYEE） |
| companyId | Long | FK → Company |
| approverId | Long | FK → Employee（承認者。本人が設定） |
| hireDate | LocalDate | 入社日 |
| active | boolean | 有効フラグ |
| createdAt | LocalDateTime | 作成日時 |
| updatedAt | LocalDateTime | 更新日時 |
| version | Long | 楽観ロック |

---

### Attendance（勤怠記録）

1日1レコード。出勤・退勤の打刻を管理する。

| フィールド | 型 | 説明 |
|-----------|-----|------|
| id | Long | PK（自動採番） |
| employeeId | Long | FK → Employee |
| workDate | LocalDate | 勤務日 |
| clockIn | LocalDateTime | 出勤打刻時刻 |
| clockOut | LocalDateTime | 退勤打刻時刻（null = 未退勤） |
| workingMinutes | Integer | 実労働時間（分）。退勤時に自動計算 |
| modified | boolean | 本人修正されたか |
| createdAt | LocalDateTime | 作成日時 |
| updatedAt | LocalDateTime | 更新日時 |
| version | Long | 楽観ロック |

**ビジネスルール**:
- 同一社員・同一日は1レコードのみ（UNIQUE制約）
- 実労働時間 = 退勤 − 出勤 − 休憩時間（企業設定から取得）
- 本人が当日以降いつでも修正可能（承認不要）

---

### LeaveType（休暇種別）

| フィールド | 型 | 説明 |
|-----------|-----|------|
| id | Long | PK（自動採番） |
| companyId | Long | FK → Company（null = 全社共通） |
| name | String | 休暇名（有給休暇、半休(午前)、慶弔休暇等） |
| category | LeaveCategory | ANNUAL / HALF_DAY / SPECIAL |
| paidFlag | boolean | 有給かどうか |
| active | boolean | 有効フラグ |
| createdAt | LocalDateTime | 作成日時 |
| updatedAt | LocalDateTime | 更新日時 |
| version | Long | 楽観ロック |

---

### LeaveBalance（有給残高）

| フィールド | 型 | 説明 |
|-----------|-----|------|
| id | Long | PK（自動採番） |
| employeeId | Long | FK → Employee |
| leaveTypeId | Long | FK → LeaveType |
| fiscalYear | int | 対象年度 |
| grantedDays | BigDecimal | 付与日数 |
| usedDays | BigDecimal | 使用日数 |
| createdAt | LocalDateTime | 作成日時 |
| updatedAt | LocalDateTime | 更新日時 |
| version | Long | 楽観ロック |

---

### Application（申請）

休暇申請・残業申請を統一的に管理する。

| フィールド | 型 | 説明 |
|-----------|-----|------|
| id | Long | PK（自動採番） |
| employeeId | Long | FK → Employee（申請者） |
| approverId | Long | FK → Employee（承認者） |
| type | ApplicationType | LEAVE / OVERTIME |
| status | ApplicationStatus | PENDING / APPROVED / REJECTED |
| targetDate | LocalDate | 対象日 |
| leaveTypeId | Long | FK → LeaveType（休暇申請時のみ） |
| overtimeMinutes | Integer | 残業申請時間（分。残業申請時のみ） |
| reason | String | 申請理由 |
| approvedAt | LocalDateTime | 承認/却下日時 |
| rejectionReason | String | 却下理由 |
| createdAt | LocalDateTime | 作成日時 |
| updatedAt | LocalDateTime | 更新日時 |
| version | Long | 楽観ロック |

---

### MonthlyReport（月次集計）

月次で集計されたサマリーレコード。

| フィールド | 型 | 説明 |
|-----------|-----|------|
| id | Long | PK（自動採番） |
| employeeId | Long | FK → Employee |
| yearMonth | YearMonth | 対象年月 |
| workingDays | int | 出勤日数 |
| totalWorkingMinutes | int | 総労働時間（分） |
| overtimeMinutes | int | 残業時間（分） |
| leaveDaysTaken | BigDecimal | 有給消化日数 |
| createdAt | LocalDateTime | 作成日時 |
| updatedAt | LocalDateTime | 更新日時 |
| version | Long | 楽観ロック |

---

## Value Object

| VO | 用途 |
|----|------|
| WorkingTime | 実労働時間の計算結果（hours, minutes） |
| DateRange | 期間指定（from, to） |
| YearMonth | 年月（集計キー） |

---

## Enum

| Enum | 値 |
|------|-----|
| Role | SUPER_ADMIN, COMPANY_ADMIN, MANAGER, EMPLOYEE |
| ApplicationType | LEAVE, OVERTIME |
| ApplicationStatus | PENDING, APPROVED, REJECTED |
| LeaveCategory | ANNUAL, HALF_DAY, SPECIAL |

---

## ドメイン関連図

```
Company 1──* Employee
Company 1──* LeaveType
Employee 1──* Attendance
Employee 1──* Application
Employee 1──* LeaveBalance
Employee 1──1 Employee (approver)
LeaveType 1──* LeaveBalance
LeaveType 1──* Application (leave)
Employee 1──* MonthlyReport
```

---

## Service 一覧

| Service | 責務 |
|---------|------|
| AttendanceService | 打刻（出勤/退勤）、打刻修正、日次勤怠取得 |
| ApplicationService | 申請作成、承認/却下、申請一覧取得 |
| LeaveService | 有給残高管理、自動付与、残高照会 |
| OvertimeService | 残業計算、月次残業集計 |
| ReportService | 月次集計、CSV/PDF 出力 |
| CompanyService | 企業管理、勤務ルール設定 |
| EmployeeService | 社員管理、ロール付与、承認者設定 |
| AuthService | 認証（ログイン/ログアウト）、パスワード管理 |
| DashboardService | ダッシュボード用集計データ取得 |

---

## Repository 一覧

| Repository | 主なクエリ |
|-----------|-----------|
| CompanyRepository | findById, findAll |
| EmployeeRepository | findById, findByEmail, findByCompanyId, findByApproverId |
| AttendanceRepository | findByEmployeeIdAndWorkDate, findByEmployeeIdAndYearMonth |
| ApplicationRepository | findByEmployeeId, findByApproverId, findByStatus |
| LeaveTypeRepository | findByCompanyId, findByCategory |
| LeaveBalanceRepository | findByEmployeeIdAndFiscalYear |
| MonthlyReportRepository | findByEmployeeIdAndYearMonth, findByCompanyIdAndYearMonth |
