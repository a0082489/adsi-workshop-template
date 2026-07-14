# Unit 1: 出退勤打刻

## 概要

出勤・退勤の打刻、打刻修正、月次勤怠一覧を実装する。
勤怠管理の最も基本的な機能。

## 担当

開発者A（Phase B — Unit 0 完了後、Unit 2 と並列）

## ユーザーストーリー

- **F1-1**: 一般社員として、Web画面のボタンで出勤を打刻したい
- **F1-2**: 一般社員として、Web画面のボタンで退勤を打刻したい
- **F1-3**: 一般社員として、打刻を忘れた場合に自分で修正したい
- **F1-4**: 一般社員として、今月の勤怠一覧を確認したい
- **F3-1**: 企業管理者として、勤務ルール（所定労働時間・コアタイム）を設定したい

## スコープ

### Backend

| カテゴリ | 成果物 |
|---------|--------|
| Service 実装 | AttendanceServiceImpl |
| Service 実装 | CompanyServiceImpl（勤務ルール設定のみ） |
| Controller | AttendanceController |
| Controller | CompanyController（work-rules エンドポイントのみ） |
| DTO | ClockIn/OutResponse, AttendanceModifyRequest, AttendanceResponse |
| ビジネスルール | 実労働時間計算（退勤 − 出勤 − 休憩） |

### Frontend

| カテゴリ | 成果物 |
|---------|--------|
| 打刻画面 | `/attendance` — 出勤/退勤ボタン、本日の状態表示 |
| 勤怠一覧 | `/attendance` — 今月の日別勤怠テーブル |
| 打刻修正 | `/attendance/{date}` — 時刻修正フォーム |
| 勤務ルール設定 | `/settings/work-rules` — コアタイム・所定労働時間 |

## API エンドポイント

| メソッド | パス | 説明 |
|---------|------|------|
| POST | /api/v1/attendance/clock-in | 出勤打刻 |
| POST | /api/v1/attendance/clock-out | 退勤打刻 |
| GET | /api/v1/attendance/{date} | 指定日の勤怠取得 |
| PUT | /api/v1/attendance/{date} | 打刻修正 |
| GET | /api/v1/attendance?yearMonth=YYYY-MM | 月次勤怠一覧 |
| PUT | /api/v1/companies/{id}/work-rules | 勤務ルール更新 |

## ビジネスルール

- 同一社員・同一日に出勤打刻は1回のみ（2回目は 409 Conflict）
- 退勤打刻は出勤打刻がないとエラー（400）
- 実労働時間 = 退勤 − 出勤 − 企業の休憩時間（デフォルト1時間）
- 打刻修正: 本人のみ、当日以降いつでも可、承認不要
- 修正時は `modified = true` をセット

## テスト

### Service テスト
- [ ] clockIn: 未打刻 → 出勤記録が作成される
- [ ] clockIn: 既に打刻済み → ConflictException
- [ ] clockOut: 出勤済み → 退勤記録 + 実労働時間が計算される
- [ ] clockOut: 未出勤 → ValidationException
- [ ] modifyAttendance: 時刻を変更 → 実労働時間が再計算される
- [ ] getMonthlyAttendance: 指定月の一覧が返る

### Controller テスト
- [ ] POST /clock-in: 200 + 勤怠レスポンス
- [ ] POST /clock-out: 200 + 勤怠レスポンス（workingMinutes含む）
- [ ] PUT /{date}: 200 + 修正後レスポンス
- [ ] GET ?yearMonth: 200 + 一覧
- [ ] 認証なし → 401

### Repository テスト
- [ ] findByEmployeeIdAndWorkDate: 正常取得
- [ ] UNIQUE 制約: 同一社員・同一日の重複 INSERT → 例外

## 完了条件

- [ ] 全テストが GREEN
- [ ] 出勤 → 退勤 → 一覧確認 → 修正 の一連の流れが API で動作する
- [ ] フロントエンド: 打刻画面で出勤/退勤ボタンが動作する

## 依存

- Unit 0（Entity, Repository, Security, CompanyService interface）
