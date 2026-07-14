# アーキテクチャ設計

## 技術スタック

| レイヤー | 技術 |
|---------|------|
| Backend | Java 21 + Spring Boot 3.x |
| Frontend | Next.js (TypeScript) |
| DB | PostgreSQL 15+ |
| 認証 | JWT (Spring Security) |
| マイグレーション | Flyway |
| ビルド | Gradle (backend) / npm (frontend) |
| モバイル | iOS (Swift) / Android (Kotlin) ※ 本ワークショップ対象外 |

---

## パッケージ構成（Backend）

```
com.example.attendance
├── config/               # Spring設定（Security, CORS等）
├── auth/                 # 認証（Controller, Service, JWT）
├── company/              # 企業管理
│   ├── Company.java          (Entity)
│   ├── Department.java       (Entity)
│   ├── CompanyRepository.java
│   ├── DepartmentRepository.java
│   ├── CompanyService.java   (interface)
│   ├── CompanyServiceImpl.java
│   ├── DepartmentService.java (interface)
│   ├── DepartmentServiceImpl.java
│   ├── CompanyController.java
│   ├── DepartmentController.java
│   └── dto/
├── employee/             # 社員管理
│   ├── Employee.java
│   ├── EmployeeRepository.java
│   ├── EmployeeService.java
│   ├── EmployeeServiceImpl.java
│   ├── EmployeeController.java
│   └── dto/
├── attendance/           # 出退勤打刻
│   ├── Attendance.java
│   ├── AttendanceRepository.java
│   ├── AttendanceService.java
│   ├── AttendanceServiceImpl.java
│   ├── AttendanceController.java
│   └── dto/
├── application/          # 申請（休暇・残業）
│   ├── Application.java
│   ├── ApplicationRepository.java
│   ├── ApplicationService.java
│   ├── ApplicationServiceImpl.java
│   ├── ApplicationController.java
│   └── dto/
├── leave/                # 休暇管理
│   ├── LeaveType.java
│   ├── LeaveBalance.java
│   ├── LeaveTypeRepository.java
│   ├── LeaveBalanceRepository.java
│   ├── LeaveService.java
│   ├── LeaveServiceImpl.java
│   ├── LeaveController.java
│   └── dto/
├── report/               # 月次集計・レポート
│   ├── MonthlyReport.java
│   ├── MonthlyReportRepository.java
│   ├── ReportService.java
│   ├── ReportServiceImpl.java
│   ├── ReportController.java
│   └── dto/
├── dashboard/            # ダッシュボード
│   ├── DashboardService.java
│   ├── DashboardServiceImpl.java
│   ├── DashboardController.java
│   └── dto/
├── notification/         # プッシュ通知
│   ├── DeviceToken.java      (Entity)
│   ├── DeviceTokenRepository.java
│   ├── NotificationService.java (interface)
│   ├── NotificationServiceImpl.java
│   ├── NotificationController.java
│   └── dto/
├── batch/                # バッチ処理
│   ├── MonthlyReportBatch.java
│   ├── LeaveGrantBatch.java
│   └── TokenCleanupBatch.java
└── common/               # 横断的関心事
    ├── exception/            (例外ハンドラー)
    ├── security/             (JWT フィルター等、TokenBlacklist)
    └── vo/                   (Value Object)
```

---

## ディレクトリ構成（Frontend）

```
frontend/
├── src/
│   ├── app/                  # Next.js App Router
│   │   ├── (auth)/               # 認証不要ページ
│   │   │   └── login/
│   │   ├── (main)/               # 認証必須ページ（レイアウト共通）
│   │   │   ├── attendance/       # 打刻
│   │   │   ├── applications/     # 申請
│   │   │   ├── leaves/           # 休暇
│   │   │   ├── reports/          # レポート
│   │   │   ├── dashboard/        # ダッシュボード
│   │   │   ├── employees/        # 社員管理
│   │   │   └── settings/         # 企業設定
│   │   └── layout.tsx
│   ├── components/           # 共有コンポーネント
│   │   ├── ui/                   # ボタン、テーブル等
│   │   └── layout/              # Header, Sidebar等
│   ├── features/             # 機能単位のコンポーネント
│   │   ├── attendance/
│   │   ├── applications/
│   │   ├── dashboard/
│   │   └── ...
│   ├── lib/                  # ユーティリティ
│   │   ├── api-client.ts
│   │   └── auth.ts
│   └── types/                # 型定義
├── public/
├── next.config.js
├── tailwind.config.ts
└── package.json
```

---

## レイヤー構成と依存方向

```
[Client] → Controller → Service (interface) → Repository (interface) → DB
                              ↓
                           Entity
```

- Controller: HTTP リクエスト/レスポンス変換、バリデーション
- Service: ビジネスロジック、トランザクション管理
- Repository: データアクセス（Spring Data JPA）
- Entity: ドメインオブジェクト（ビジネスルールも持つ）

---

## 認証・認可

### フロー

```
Login → JWT 発行 → リクエストごとに Authorization: Bearer <token>
```

### JWT

- 署名: HS256
- ペイロード: employeeId, email, role, companyId, jti（JWT ID）
- 有効期限: 24時間
- リフレッシュトークン: なし（シンプル構成。必要になったら追加）
- ログアウト時: `jti` を `token_blacklist` テーブルに登録し、以降のリクエストで拒否

### ブルートフォース対策

- ログイン失敗時: `login_failure_count` をインクリメント
- 5回連続失敗: アカウントを15分間ロック（`locked_until` を設定）
- ログイン成功時: `login_failure_count` をリセット
- ロック中のログイン試行: 401 + 「アカウントがロックされています」メッセージ

### 権限制御

| エンドポイント | SUPER_ADMIN | COMPANY_ADMIN | MANAGER | EMPLOYEE |
|--------------|:-----------:|:------------:|:-------:|:--------:|
| 企業管理 | o | - | - | - |
| 部署管理 | o | o (自社) | - | - |
| 勤務ルール設定 | o | o (自社) | - | - |
| 社員管理 | o | o (自社) | - | - |
| ロール付与 | o | o (MANAGER以下) | - | - |
| 休暇種別管理 | o | o (自社) | - | - |
| ダッシュボード | o (全社) | o (自社) | o (配下/部署) | - |
| レポート出力 | o (全社) | o (自社) | o (配下/部署) | o (自分) |
| 打刻 | o | o | o | o |
| 申請作成 | o | o | o | o |
| 申請承認 | o (承認者) | o (承認者) | o (承認者) | - |
| パスワード変更 | o (自分) | o (自分) | o (自分) | o (自分) |

**承認の権限**: ロールではなく `approverId` で制御。承認者に設定された社員のみ承認可能（ロール不問）。

---

## エラーハンドリング

`@RestControllerAdvice` でグローバルに処理する。

| 例外 | HTTP Status | 用途 |
|------|------------|------|
| ResourceNotFoundException | 404 | エンティティ未発見 |
| ValidationException | 400 | バリデーションエラー |
| UnauthorizedException | 401 | 認証失敗 |
| ForbiddenException | 403 | 権限不足 |
| ConflictException | 409 | 重複・競合 |
| OptimisticLockException | 409 | 楽観ロック衝突 |

レスポンス形式:
```json
{
  "error": "RESOURCE_NOT_FOUND",
  "message": "指定された社員が見つかりません",
  "timestamp": "2026-07-14T10:00:00Z"
}
```

---

## 非機能設計

### パフォーマンス

- ページネーション: 一覧 API は `Page` で返す（デフォルト20件）
- N+1 対策: `@EntityGraph` / `JOIN FETCH` を必要に応じて使用
- 月次集計: バッチで事前計算し `monthly_reports` に保存
- ダッシュボード: `monthly_reports` テーブルの事前集計データを活用（リアルタイム全件集計を避ける）

### バッチ処理

Spring の `@Scheduled` を使用（Spring Batch は過剰なため不使用）。

| バッチ | スケジュール | 処理内容 |
|--------|------------|----------|
| 月次集計 | 毎月1日 AM 2:00 | 前月の勤怠データを集計し `monthly_reports` に保存 |
| 有給自動付与 | 毎日 AM 3:00 | 入社日基準で付与対象の社員に有給を付与 |
| トークンクリーンアップ | 毎日 AM 4:00 | 期限切れの `token_blacklist` レコードを削除 |
| 打刻忘れ通知 | 毎日 PM 10:00 | 当日未退勤の社員にプッシュ通知送信 |

### データ保持

- 勤怠データ: 5年以上保持（法定保存期間）
- 論理削除: `active` フラグで管理（物理削除しない）

### セキュリティ

- パスワード: BCrypt ハッシュ
- 通信: HTTPS
- CORS: 許可オリジン明示（`*` 禁止）
- SQL インジェクション: Spring Data JPA のパラメータバインディング
- XSS: React のデフォルトエスケープ

---

## 画面一覧

| 画面 | パス | ロール | 説明 |
|------|------|--------|------|
| ログイン | /login | 全員 | ID/パスワード入力 |
| 打刻 | /attendance | 全員 | 出勤/退勤ボタン、今月の勤怠一覧 |
| 打刻修正 | /attendance/{date} | 全員 | 時刻を修正 |
| 申請作成 | /applications/new | 全員 | 休暇/残業申請フォーム |
| 申請一覧 | /applications | 全員 | 自分の申請一覧 |
| 承認一覧 | /applications/pending | MANAGER+ | 承認待ち申請の承認/却下 |
| 有給残高 | /leaves | 全員 | 有給残高表示 |
| ダッシュボード | /dashboard | MANAGER+ | KPI・アラート表示 |
| レポート | /reports | MANAGER+ | 月次集計・CSV/PDF出力 |
| 社員管理 | /employees | ADMIN+ | 社員一覧・登録・ロール変更 |
| 部署管理 | /settings/departments | ADMIN+ | 部署追加・編集 |
| 企業管理 | /settings/companies | SUPER_ADMIN | 企業追加 |
| 勤務ルール | /settings/work-rules | ADMIN+ | コアタイム・所定労働時間設定 |
| 休暇種別管理 | /settings/leave-types | ADMIN+ | 休暇種別追加・編集 |
| パスワード変更 | /settings/password | 全員 | パスワード変更 |
