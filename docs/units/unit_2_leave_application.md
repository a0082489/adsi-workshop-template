# Unit 2: 休暇・申請・承認

## 概要

休暇種別管理、有給残高、休暇申請・残業申請、承認フローを実装する。
申請→承認のワークフローがこの Unit の中核。

## 担当

開発者B（Phase B — Unit 0 完了後、Unit 1 と並列）

## ユーザーストーリー

- **F5-1**: 一般社員として、有給休暇を申請したい
- **F5-2**: 一般社員として、半休（午前/午後）を申請したい
- **F5-3**: 一般社員として、特別休暇を申請したい
- **F5-4**: 企業管理者として、自社固有の特別休暇を追加したい
- **F4-1**: 一般社員として、残業を申請したい
- **F6-1**: マネージャーとして、自分宛の申請を一覧で確認し承認/却下したい
- **F6-2**: 一般社員として、自分の承認者を設定したい
- **F5-5**: 一般社員として、自分の有給残高を確認したい

## スコープ

### Backend

| カテゴリ | 成果物 |
|---------|--------|
| Service 実装 | ApplicationServiceImpl |
| Service 実装 | LeaveServiceImpl |
| Service 実装 | EmployeeServiceImpl（承認者設定・ロール付与） |
| Controller | ApplicationController |
| Controller | LeaveController |
| Controller | EmployeeController |
| DTO | ApplicationCreateRequest, ApplicationResponse, RejectRequest |
| DTO | LeaveTypeResponse, LeaveBalanceResponse |
| DTO | EmployeeCreateRequest, EmployeeResponse, RoleUpdateRequest |
| ビジネスルール | 有給自動付与（入社日基準）、残高チェック、承認権限検証 |

### Frontend

| カテゴリ | 成果物 |
|---------|--------|
| 申請作成 | `/applications/new` — 休暇/残業選択フォーム |
| 申請一覧 | `/applications` — 自分の申請ステータス一覧 |
| 承認一覧 | `/applications/pending` — 承認/却下ボタン付き一覧 |
| 有給残高 | `/leaves` — 残高表示 |
| 社員管理 | `/employees` — 一覧・登録・ロール変更 |
| 承認者設定 | 設定画面内 — 承認者選択 |

## API エンドポイント

| メソッド | パス | 説明 |
|---------|------|------|
| POST | /api/v1/applications | 申請作成 |
| GET | /api/v1/applications | 自分の申請一覧 |
| GET | /api/v1/applications/pending | 承認待ち一覧 |
| POST | /api/v1/applications/{id}/approve | 承認 |
| POST | /api/v1/applications/{id}/reject | 却下 |
| GET | /api/v1/leaves/balance | 有給残高照会 |
| GET | /api/v1/leaves/types | 休暇種別一覧 |
| POST | /api/v1/leaves/types | 休暇種別追加（ADMIN+） |
| PUT | /api/v1/leaves/types/{id} | 休暇種別更新（ADMIN+） |
| DELETE | /api/v1/leaves/types/{id} | 休暇種別無効化（ADMIN+） |
| GET | /api/v1/employees | 社員一覧 |
| POST | /api/v1/employees | 社員登録 |
| GET | /api/v1/employees/{id} | 社員詳細 |
| PUT | /api/v1/employees/{id}/role | ロール変更 |
| PUT | /api/v1/employees/me/approver | 承認者設定 |

## ビジネスルール

### 申請
- 休暇申請時: `leaveTypeId` 必須、有給は残高チェック
- 複数日休暇: `startDate`〜`endDate` で期間指定。消化日数は営業日をカウント
- 半休: `halfDayType`（AM/PM）を指定。半休は必ず単日（startDate = endDate）
- 残業申請時: `overtimeMinutes` 必須、startDate = endDate = 対象日
- 承認者が未設定の場合は申請不可（先に承認者を設定する）

### 承認
- 承認できるのは申請の `approverId` に設定された社員のみ
- 承認 → ステータス APPROVED、有給残高を消化（`used_days` 加算）
- 却下 → ステータス REJECTED、却下理由必須

### 有給自動付与
- 入社日基準で年1回付与
- 付与日数は勤続年数に応じる（法定最低基準: 6ヶ月→10日, 1.5年→11日, ...）

### 権限
- 社員登録: COMPANY_ADMIN 以上
- ロール付与: SUPER_ADMIN は全ロール、COMPANY_ADMIN は MANAGER 以下
- 承認者設定: 本人のみ

## テスト

### ApplicationService テスト
- [ ] create(LEAVE): 有給残高あり → 申請作成（PENDING）
- [ ] create(LEAVE): 有給残高不足 → ValidationException
- [ ] create(OVERTIME): 残業時間指定 → 申請作成
- [ ] create: 承認者未設定 → ValidationException
- [ ] approve: 正当な承認者 → APPROVED + 有給消化
- [ ] approve: 権限なし → ForbiddenException
- [ ] reject: 却下理由あり → REJECTED

### LeaveService テスト
- [ ] getBalance: 年度の残高が返る
- [ ] grantAnnualLeave: 勤続年数に応じた日数が付与される
- [ ] consumeLeave: used_days が加算される

### EmployeeService テスト
- [ ] create: 正常登録
- [ ] updateRole: COMPANY_ADMIN が MANAGER を付与 → 成功
- [ ] updateRole: MANAGER が COMPANY_ADMIN を付与 → ForbiddenException
- [ ] updateApprover: 本人が承認者を設定 → 成功

### Controller テスト
- [ ] POST /applications: 201
- [ ] GET /applications/pending: 承認者向けの一覧
- [ ] POST /{id}/approve: 200
- [ ] POST /{id}/reject: 200
- [ ] GET /leaves/balance: 200
- [ ] POST /employees: 201
- [ ] PUT /employees/{id}/role: 200

### Repository テスト
- [ ] ApplicationRepository: findByApproverIdAndStatus
- [ ] LeaveBalanceRepository: findByEmployeeIdAndFiscalYear

## 完了条件

- [ ] 全テストが GREEN
- [ ] 休暇申請 → 承認 → 残高反映 の一連フローが動作する
- [ ] 残業申請 → 承認 が動作する
- [ ] フロントエンド: 申請フォーム送信・承認画面での承認/却下が動作する

## 依存

- Unit 0（Entity, Repository, Security, Employee/Leave Service interface）
