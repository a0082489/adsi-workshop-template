# Unit 0: 共通基盤

## 概要

プロジェクトの骨格を構築する。ビルド設定、DB マイグレーション、全 Entity、Security 設定、
テスト基盤を一括で整備し、Unit 1 以降が即座に TDD を始められる状態にする。

## 担当

2人共同（Phase A — 最初に完了させる）

## ユーザーストーリー

- 開発者として、`./gradlew test` でテストが通る状態のプロジェクトが欲しい
- 開発者として、Flyway マイグレーションで DB スキーマが作られる状態にしたい
- 開発者として、JWT 認証が通った状態で API 開発を始めたい

## スコープ

### Backend

| カテゴリ | 成果物 |
|---------|--------|
| プロジェクト骨格 | `build.gradle`, `application.yml`, `application-test.yml` |
| Flyway マイグレーション | 全テーブル DDL（`V1__create_tables.sql`）— departments, device_tokens, token_blacklist 含む |
| Entity | Company, Department, Employee, Attendance, Application, LeaveType, LeaveBalance, MonthlyReport, DeviceToken, TokenBlacklist |
| Enum | Role, ApplicationType, ApplicationStatus, LeaveCategory, HalfDayType, Platform |
| Repository | 全 Repository interface（Spring Data JPA） |
| Service interface | 全 Service interface（実装は Unit 1 以降） |
| Security | SecurityFilterChain, JwtTokenProvider, JwtAuthenticationFilter, TokenBlacklist検証 |
| 認証 | AuthService, AuthController (login/logout/password変更)、ブルートフォース対策 |
| 企業・部署管理 | CompanyController (CRUD), DepartmentController (CRUD) |
| 共通 | GlobalExceptionHandler, ErrorResponse DTO, Value Object |
| テスト基盤 | テスト用設定、H2/Testcontainers 設定 |

### Frontend

| カテゴリ | 成果物 |
|---------|--------|
| プロジェクト骨格 | `package.json`, `next.config.js`, `tailwind.config.ts` |
| 共通レイアウト | Header, Sidebar, ProtectedRoute |
| API クライアント | `api-client.ts`（withBasePath, 認証トークン付与） |
| 型定義 | 全 DTO 型（`types/` 以下） |
| ログイン画面 | `/login` ページ |

## テーブル

全テーブル（`companies`, `departments`, `employees`, `attendances`, `leave_types`, `leave_balances`, `applications`, `monthly_reports`, `device_tokens`, `token_blacklist`）

## API エンドポイント

| メソッド | パス | 説明 |
|---------|------|------|
| POST | /api/v1/auth/login | ログイン（ブルートフォース対策付き） |
| POST | /api/v1/auth/logout | ログアウト（トークンブラックリスト登録） |
| PUT | /api/v1/auth/password | パスワード変更 |
| GET | /api/v1/companies | 企業一覧（SUPER_ADMIN） |
| POST | /api/v1/companies | 企業登録（SUPER_ADMIN） |
| PUT | /api/v1/companies/{id}/work-rules | 勤務ルール更新 |
| GET | /api/v1/departments | 部署一覧 |
| POST | /api/v1/departments | 部署追加（ADMIN+） |
| PUT | /api/v1/departments/{id} | 部署更新（ADMIN+） |
| DELETE | /api/v1/departments/{id} | 部署無効化（ADMIN+） |

## テスト

- [ ] Flyway マイグレーションが正常に実行される
- [ ] AuthController: ログイン成功/失敗
- [ ] AuthController: 5回失敗でアカウントロック → 401
- [ ] AuthController: ログアウト後のトークンが無効化される
- [ ] AuthController: パスワード変更成功/現パスワード不一致で400
- [ ] JWT トークン生成・検証（jti 含む）
- [ ] SecurityFilterChain: 認証必須エンドポイントに未認証でアクセス → 401
- [ ] SecurityFilterChain: ブラックリストのトークンで401
- [ ] CompanyController: 企業 CRUD（SUPER_ADMIN のみ）
- [ ] DepartmentController: 部署 CRUD（ADMIN+）
- [ ] Repository: 各 Entity の CRUD 基本動作（@DataJpaTest）

## 完了条件

- [ ] `./gradlew test` が全て GREEN
- [ ] `./gradlew bootRun` でアプリ起動、`/api/v1/auth/login` が応答する
- [ ] フロントエンド: `npm run dev` で起動、ログイン画面が表示される
- [ ] ログインしてトークンが取得でき、認証付きリクエストが通る

## 依存

なし（最初に実装する）
