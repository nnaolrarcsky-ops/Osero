# オセロ v1.1.0 JSP/CSS（v1.0.0ベース）

## ファイル
- css/osero.css            既存CSSに v1.1 の差分を追記（石・ボード・ポップアップ等は既存のまま）
- WEB-INF/views/PlayOsero.jsp  既存を改修（右UIエリア追加：ログイン小窓／手番／ログ欄／投了）
- WEB-INF/views/Register.jsp   新規 SCR-02
- WEB-INF/views/UserPage.jsp   新規 SCR-03
- WEB-INF/views/GameReplay.jsp 新規 SCR-04（既存の /GameReplay に合わせた名称）
- WEB-INF/views/common/PageHeader.jsp  新規 SCR-02/03/04 共通ヘッダ（左に SCR-01 へ戻るボタン）
※ Login.jsp（動作確認用テストページ）は変更なし

## サーブレット側で必要な対応（JSPは未設定でも壊れない作り）
| 対象 | 内容 |
|---|---|
| /Register (新規) | GETで /WEB-INF/views/Register.jsp にforward |
| /Logout (新規) | session.invalidate() → /Osero へ redirect |
| /UserPage | forward先を Login.jsp → UserPage.jsp に変更。kifuList(List<Map> gameId,playedAt,result) を追加 |
| /GameReplay | forward先を TestReplay.jsp → GameReplay.jsp に。session: board, boardHistory / request: nextMove, stone, lastX, lastY, passLog, textArea（TestReplay.jsp と同じ）。任意で userInfo, kifuInfo, gameId |
| /Osero | request属性 userInfo（ログイン中のニックネーム用）、moves（手数・TestMoveLog.jsp準拠、あれば各マスのフォームで引き継ぎ）、ログは moveLog(List<String>・古い順) か textArea（改行区切り）のどちらかを追加 |
| LoginServlet | ログイン/登録後の redirect 先（現状 /UserPage）の見直し |
