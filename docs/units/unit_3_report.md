# Unit 3: 月次集計・レポート出力

## 概要

日次の勤怠データを月単位で集計し、CSV/PDF で出力する。
管理者向けの部署・全社レポートも含む。

## 担当

開発者A（Phase C — Unit 1 完了後）

## ユーザーストーリー

- **F7-1**: 管理者として、月次の勤怠データを CSV で出力したい
- **F7-2**: 管理者として、月次の勤怠データを PDF で出力したい
- **F7-3**: マネージャーとして、自チームの勤怠集計を確認したい
- **F4-2**: 管理者として、月の所定労働時間超過分（残業）を自動計算したい

## スコープ

### Backend

| カテゴリ | 成果物 |
|---------|--------|
| Service 実装 | ReportServiceImpl |
| Service 実装 | OvertimeServiceImpl |
| Controller | ReportController |
| DTO | MonthlyReportResponse |
| 集計ロジック | 月次集計バッチ（出勤日数・総労働時間・残業時間・有給消化日数） |
| 出力 | CSV 生成、PDF 生成（OpenPDF or iText） |

### Frontend

| カテゴリ | 成果物 |
|---------|--------|
| レポート画面 | `/reports` — 月次集計表示 + CSV/PDF ダウンロードボタン |
| スコープ選択 | 個人 / 部署 / 全社の切り替え |

## API エンドポイント

| メソッド | パス | 説明 |
|---------|------|------|
| GET | /api/v1/reports/monthly | 月次集計取得 |
| GET | /api/v1/reports/monthly/export | CSV/PDF ダウンロード |

## ビジネスルール

### 残業計算
- 月の所定労働時間 = 所定労働日数 × 1日の所定労働時間
- 残業時間 = 月の総労働時間 − 月の所定労働時間
- 所定労働日数: 土日祝を除いた営業日（祝日はシンプルに土日のみ除外で初期実装）
- 企業ごとの `overtime_calc_rule` でカスタマイズ可能（将来拡張）

### 集計項目
- 出勤日数: `attendances` の当月レコード数
- 総労働時間: `working_minutes` の合計
- 残業時間: 上記計算
- 有給消化日数: 当月の承認済み休暇申請数

### 出力
- CSV: BOM 付き UTF-8（Excel 対応）
- PDF: 日本語フォント対応

### 権限
- 個人: 本人 + 上位ロール
- 部署: MANAGER（配下）+ ADMIN
- 全社: COMPANY_ADMIN + SUPER_ADMIN

## テスト

### ReportService テスト
- [ ] generateMonthlyReport: 勤怠データから集計値が正しく計算される
- [ ] generateMonthlyReport: 残業時間が正しく計算される
- [ ] exportCsv: CSV 形式で出力される（ヘッダー・行数）
- [ ] exportPdf: PDF バイナリが生成される

### OvertimeService テスト
- [ ] calculateMonthlyOvertime: 所定超過分が計算される
- [ ] calculateMonthlyOvertime: 所定未満 → 残業0

### Controller テスト
- [ ] GET /reports/monthly: 200 + 集計レスポンス
- [ ] GET /reports/monthly/export?format=csv: 200 + CSV Content-Type
- [ ] GET /reports/monthly/export?format=pdf: 200 + PDF Content-Type
- [ ] EMPLOYEE が全社レポート → 403

## 完了条件

- [ ] 全テストが GREEN
- [ ] 月次集計が正しく計算される
- [ ] CSV/PDF ダウンロードが動作する
- [ ] フロントエンド: レポート画面でダウンロードボタンが動作する

## 依存

- Unit 0（Entity, Repository）
- Unit 1（Attendance データが存在すること）
