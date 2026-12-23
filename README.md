# オセロWebアプリケーション（v2.0.0）

Webブラウザ上で「2人交互対戦」「CPU対戦（6段階）」「会員認証」「戦績・ランキング閲覧」「棋譜再生」ができるオセロWebアプリケーションです。

---

## 1. 主な機能

- **対局機能（交互対戦 / CPU対戦）**
  - 1画面で黒白交互に打つローカル対戦（`cpu=0`）と、Minimax探索＋盤面評価関数を用いた6段階のAI対戦（`cpu=1〜6`・先手/後手選択）に対応。
  - 座標付き8×8盤面（上端 `a〜h`、左端 `1〜8`）、着手可能マスの強調表示、最終着手石の枠線表示（プレイヤー赤枠・CPU青枠）。
  - クリック即時のJavaScript描画＆反転処理、ブラウザ「戻る」ボタン対策（`pageshow` リロード制御）、投了確認ダイアログ、終局時の石数差表示＆盤面・ログ確認機能を搭載。
- **会員認証・戦績管理**
  - ユーザー新規登録（英数字ID制約・重複チェック・登録後自動ログイン）、ログイン／ログアウト機能。
  - 会員情報確認画面（マイページ）にて、勝敗数・総対局数・勝率・現在の全体順位および過去の対局履歴一覧を表示。
- **棋譜保存・再生（リプレイ）**
  - 対局ごとの全着手座標をPostgreSQLに自動保存。
  - 棋譜閲覧画面の再生コントローラ（「最初」「1手前」「指定手数ジャンプ」「1手先」「最後」）により、任意の局面の盤面と累積ログを再現可能。
- **ランキング表示**
  - 対局画面の左カラムに「簡易全体ランキング（上位5名）」を常時表示。
  - ランキング専用画面にて全ユーザーの勝利数順一覧・勝率を表示し、ログインユーザー自身の行をハイライト表示（`#my-rank`）。

---

## 2. 技術スタック・開発環境

- **バックエンド**：Java（Jakarta Servlet / JSP）
- **フロントエンド**：HTML5 / CSS3 / JavaScript
- **APサーバー**：Apache Tomcat
- **データベース**：PostgreSQL（JDBC接続）
- **バージョン**：v2.0.0

---

## 3. 画面・URL一覧

| 画面ID | 画面名 | URLパターン | 対応JSP | 概要 |
|---|---|---|---|---|
| SCR-01 | 対局画面 | `/CPUOsero` | `PlayOsero.jsp` | 8×8盤面、対戦モード切替タブ、簡易ランキング、ログイン状態小窓、履歴ログ |
| SCR-02 | 新規登録画面 | `/Register` | `Register.jsp` | ID・パスワード・ニックネームの新規会員登録（完了後自動ログイン） |
| SCR-03 | 情報確認画面 | `/UserPage` | `UserPage.jsp` | 会員情報、勝敗数・勝率・現在順位、過去の対局履歴（棋譜選択テーブル） |
| SCR-04 | 棋譜閲覧画面 | `/GameReplayView` | `GameReplay.jsp` | 選択した棋譜の1手ずつ再生・指定手数ジャンプ閲覧 |
| SCR-05 | ランキング画面 | `/Ranking` | `Ranking.jsp` | 勝利数順の全体ランキング一覧、自ユーザー行の強調表示 |
| - | 認証・セッション制御 | `/Login`, `/Logout` | - | ログイン認証・ログアウト処理 |
| - | デザイン確認用 | - | `CssTester.jsp` | サブ画面（横幅1000px統一）含む全9パターンのレイアウト確認用JSP |

---

## 4. ディレクトリ・パッケージ構成

```text
Osero/
├── src/main/java/osero/
│   ├── controller/                 # Servlet（Controller層）
│   │   ├── CPUOseroServlet.java    # 対局進行・AI応答・パス・勝敗判定（/CPUOsero）
│   │   ├── LoginServlet.java       # ログイン認証（/Login）
│   │   ├── LogoutServlet.java      # ログアウト処理（/Logout）
│   │   ├── RegisterServlet.java    # 新規会員登録（/Register）
│   │   ├── UserPageServlet.java    # マイページ・戦績・棋譜一覧取得（/UserPage）
│   │   ├── GameReplayServlet.java  # 棋譜データ復元・再生制御（/GameReplayView）
│   │   └── RankingServlet.java     # ランキング集計・取得（/Ranking）
│   └── model/                      # ビジネスロジック・AI・DAO（Model層）
│       ├── Osero.java              # 盤面操作インターフェース
│       ├── CuiOsero.java           # 盤面管理・配置・反転・合法手・パス判定実装
│       ├── ai/                     # AIエンジン群
│       │   ├── OthelloAI.java      # 合法手取得・盤面コピー・シミュレーション共通処理
│       │   ├── WeakAI.java         # 弱AI
│       │   ├── StrongAI.java〜6    # Minimax探索AI（探索深度1〜5・評価関数別）
│       │   └── Evaluator.java      # 盤面・着手位置評価関数
│       ├── dao/                    # DBアクセス（UserDao, GameDao, MoveDao 等）
│       └── dto/                    # データ転送オブジェクト（GameLogTest 等）
├── src/main/webapp/
│   ├── css/
│   │   └── osero.css               # 全体共通スタイル（サブ画面横幅1000px統一）
│   └── WEB-INF/views/              # JSPファイル群（PlayOsero, Register, UserPage, GameReplay, Ranking 等）
├── docs/                           # 設計・テストドキュメント一式
│   ├── requirements/               # 要求分析書・要件定義書・ユースケース仕様書・イベントフロー
│   ├── ex-design/                  # 画面仕様書・画面遷移図・ワイヤーフレーム・システム構成図・DFD
│   ├── in-design/                  # シーケンス図・クラス図
│   └── test/                       # テスト仕様書・テスト手順書
├── CHANGELOG.md                    # バージョン別変更履歴
└── README.md                       # 本ファイル
```

---

## 5. セットアップ・起動手順

1. **データベースの準備（PostgreSQL）**
   - PostgreSQLを起動し、オセロ用のデータベースおよびテーブル（`users` / `games` / `moves`）を作成します。
   - DAOクラス内のDB接続設定（URL・ユーザー名・パスワード）を環境に合わせて設定します。
2. **アプリケーションのビルド・デプロイ**
   - Eclipse 等のIDEにプロジェクトをインポートし、Apache Tomcat サーバーへデプロイして起動します。
3. **ブラウザからアクセス**
   - 以下のURLへアクセスして対局画面（SCR-01）が表示されることを確認します。
   - `http://localhost:8080/（コンテキストルート）/CPUOsero`

---

## 6. 設計・テストドキュメント一覧

本プロジェクトの設計書およびテスト資料は `docs/` 配下に格納しています。

- **要件・仕様定義**
  - [要求分析書](docs/requirements/要求分析書.md)
  - [要件定義書（FR-01〜FR-28）](docs/requirements/要件定義書.md)
  - [ユースケース仕様書](docs/requirements/use-cases.md)
  - [イベントフロー](docs/requirements/イベントフロー.md)
- **外部設計・内部設計**
  - [画面仕様書（SCR-01〜SCR-05）](docs/ex-design/画面仕様書.md)
  - 画面遷移図 / ユースケース図 / システム構成図 / DFD（レベル0・1）
  - シーケンス図（対局・認証・棋譜再生・ランキング） / クラス図
- **テスト・変更履歴**
  - テスト仕様書（A〜Fグループ） / [テスト手順書](docs/test/テスト手順書.md)
  - [CHANGELOG.md](CHANGELOG.md)
