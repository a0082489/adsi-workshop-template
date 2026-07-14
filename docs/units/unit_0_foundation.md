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
| Flyway マイグレーション | 全テーブル DDL（`V1__create_tables.sql`） |
| Entity | Company, Employee, Attendance, Application, LeaveType, LeaveBalance, MonthlyReport |
| Enum | Role, ApplicationType, ApplicationStatus, LeaveCategory |
| Repository | 全 Repository interface（Spring Data JPA） |
| Service interface | 全 Service interface（実装は Unit 1 以降） |
| Security | SecurityFilterChain, JwtTokenProvider, JwtAuthenticationFilter |
| 認証 | AuthService, AuthController (login/logout) |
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

全テーブル（`companies`, `employees`, `attendances`, `leave_types`, `leave_balances`, `applications`, `monthly_reports`）

## API エンドポイント

| メソッド | パス | 説明 |
|---------|------|------|
| POST | /api/v1/auth/login | ログイン |
| POST | /api/v1/auth/logout | ログアウト |

## テスト

- [ ] Flyway マイグレーションが正常に実行される
- [ ] AuthController: ログイン成功/失敗
- [ ] JWT トークン生成・検証
- [ ] SecurityFilterChain: 認証必須エンドポイントに未認証でアクセス → 401
- [ ] Repository: 各 Entity の CRUD 基本動作（@DataJpaTest）

## 完了条件

- [ ] `./gradlew test` が全て GREEN
- [ ] `./gradlew bootRun` でアプリ起動、`/api/v1/auth/login` が応答する
- [ ] フロントエンド: `npm run dev` で起動、ログイン画面が表示される
- [ ] ログインしてトークンが取得でき、認証付きリクエストが通る

## 依存

なし（最初に実装する）
