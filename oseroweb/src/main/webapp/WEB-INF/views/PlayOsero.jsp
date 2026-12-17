<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ page import="java.util.List, java.util.Map" %>
<%!
	// ユーザー入力（ニックネーム等）をHTMLに出すときのエスケープ
	private static String esc(String v) {
		if (v == null) return "";
		return v.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
	}
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>PlayOsero(仮)</title>
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/osero.css">
</head>
<body>
<script>
    // 現在の履歴を追加
    history.pushState(null, null, location.href);

    // 戻る操作を検知
    window.addEventListener('popstate', function () {

        // 現在の画面にとどまる
        history.pushState(null, null, location.href);

    });
</script>
	<%
	// サーブレットから渡されたデータを取得
	int[][] board = (int[][]) session.getAttribute("board");

	Integer stoneObj = (Integer) request.getAttribute("stone");
	int stone = (stoneObj != null) ? stoneObj : 1;
	
	Integer passObj = (Integer) request.getAttribute("pass");
	int pass = (passObj != null) ? passObj : 0;

	// パス時のコメント（変数名：passLog）
	String passLog = (String) request.getAttribute("passLog");

	// 置ける場所の判定配列
	boolean[][] putableArea = (boolean[][]) request.getAttribute("putableArea");

	// 1つ前の相手の手番で置かれた石の座標（強調表示用）
	Integer lastX = (Integer) request.getAttribute("lastX");
	Integer lastY = (Integer) request.getAttribute("lastY");

	// 終了判定文字列を取得
	String result = (String) request.getAttribute("result");
	boolean isGameEnded = (result != null && !result.trim().isEmpty());

	// ---- v1.1 追加 ----
	// 手数カウント（TestMoveLog.jsp 準拠。サーブレットが未対応なら null のまま）
	Integer moves = (Integer) request.getAttribute("moves");
	// ログイン状態（LoginServletがセッションに保存する userId）
	String loginUserId = (String) session.getAttribute("userId");
	// ログイン後の小窓に出すニックネーム用（UserDao.getUserInfo の結果。未設定ならIDのみ表示）
	Map<String, Object> userInfo = (Map<String, Object>) session.getAttribute("userInfo");
	String nickname = (userInfo != null && userInfo.get("nickname") != null) ? String.valueOf(userInfo.get("nickname")) : null;
	// ログイン失敗・登録失敗などのメッセージ（request または session から取得）
	String errorMessage = (String) request.getAttribute("errorMessage");
	if (errorMessage == null) {
		errorMessage = (String) session.getAttribute("errorMessage");
		if (errorMessage != null) {
			session.removeAttribute("errorMessage");
		}
	}
	// ログ欄に表示する履歴（時系列・古い順）。未設定の場合は passLog のみ表示
	List<String> moveLog = (List<String>) request.getAttribute("moveLog");
	if (moveLog == null) moveLog = (List<String>) session.getAttribute("moveLog");
	if (moveLog == null) {
		String textArea = (String) request.getAttribute("textArea");
		if (textArea != null && !textArea.trim().isEmpty()) {
			moveLog = java.util.Arrays.asList(textArea.split("\\r?\\n"));
		}
	}
	%>

	<div class="wireframe-wrapper">
		<%-- 左側：8x8 盤面 --%>
		<div class="left-column">
			<table class="board">
				<%
				for (int i = 0; i < 8; i++) {
				%>
				<tr>
					<%
					for (int j = 0; j < 8; j++) {
						boolean canPut = !isGameEnded && (board[i][j] == 0) && (putableArea == null || putableArea[i][j]);
						boolean showHint = !isGameEnded && (board[i][j] == 0 && putableArea != null && putableArea[i][j]);
						boolean isLastPlaced = (lastX != null && lastY != null && lastX == i && lastY == j);
					%>
					<td>
						<form action="${pageContext.request.contextPath}/Osero"
							method="post" class="cell-form">
							<input type="hidden" name="x" value="<%=i%>">
							<input type="hidden" name="y" value="<%=j%>">
							<input type="hidden" name="turn" value="<%=stone%>">
							<input type="hidden" name="pass" value="<%=pass%>">
							<% if (moves != null) { %><input type="hidden" name="moves" value="<%=moves%>"><% } %>

							<button type="submit" class="cell-btn" <%= (!canPut) ? "disabled" : "" %>>
								<%
								if (board[i][j] == 1) {
								%>
									<span class="stone black <%= isLastPlaced ? "last-placed" : "" %>"></span>
								<%
								} else if (board[i][j] == -1) {
								%>
									<span class="stone white <%= isLastPlaced ? "last-placed" : "" %>"></span>
								<%
								} else if (showHint) {
								%>
									<%-- 置ける場所：黄色系の半透明角丸四角 ＋ 中央に手番色のポッチ --%>
									<span class="putable-btn">
										<span class="putable-dot <%= (stone == 1) ? "black" : "white" %>"></span>
									</span>
								<%
								}
								%>
							</button>
						</form>
					</td>
					<%
					}
					%>
				</tr>
				<%
				}
				%>
			</table>
		</div>

		<%-- 右側：UIエリア（上から 小窓 → 手番表示 → ログ欄 → 投了/結果ボタン） --%>
		<div class="right-column">

			<%-- 小窓（SCR-01-1 ログイン前 / SCR-01-2 ログイン後） --%>
			<div class="user-frame">
				<% if (loginUserId == null) { %>
					<%-- SCR-01-1：ログイン前 --%>
					<% if (errorMessage != null) { %>
						<p class="frame-error"><%= esc(errorMessage) %></p>
					<% } %>
					<form action="${pageContext.request.contextPath}/Login" method="post">
						<input type="hidden" name="action" value="login">
						<div class="row">
							<label for="frame-userId">ユーザーID：</label>
							<input type="text" id="frame-userId" name="userId" required>
						</div>
						<div class="row">
							<label for="frame-password">パスワード：</label>
							<input type="password" id="frame-password" name="password" required>
						</div>
						<div class="actions">
							<a href="${pageContext.request.contextPath}/Register">新規登録はこちら</a>
							<button type="submit" class="small-btn">ログイン</button>
						</div>
					</form>
				<% } else { %>
					<%-- SCR-01-2：ログイン後 --%>
					<dl>
						<dt>ユーザーID</dt>
						<dd><%= esc(loginUserId) %></dd>
						<dt>ニックネーム</dt>
						<dd><%= (nickname != null) ? esc(nickname) : "-" %></dd>
					</dl>
					<div class="actions">
						<a href="${pageContext.request.contextPath}/UserPage">ユーザー情報確認はこちら</a>
						<form action="${pageContext.request.contextPath}/Logout" method="post">
							<button type="submit" class="small-btn">ログアウト</button>
						</form>
					</div>
				<% } %>
			</div>

			<%-- 手番表示 --%>
			<div class="turn-display">
				<span class="turn-color"><%= (stone == 1) ? "黒" : "白" %></span> の手番です
			</div>

			<%-- ログ欄（常時表示・スクロールでさかのぼれる） --%>
			<ul class="log-box" id="log-box">
				<%
				boolean hasLog = false;
				if (moveLog != null) {
					for (String line : moveLog) {
						hasLog = true;
						boolean isPassLine = line.contains("パス");
				%>
					<li<%= isPassLine ? " class=\"pass\"" : "" %>><%= esc(line) %></li>
				<%
					}
				}
				// moveLog に未反映のパス通知がある場合のみ末尾に追加
				if (passLog != null && !passLog.isEmpty() && (moveLog == null || !moveLog.contains(passLog))) {
					hasLog = true;
				%>
					<li class="pass"><%= esc(passLog) %></li>
				<%
				}
				if (!hasLog) {
				%>
					<li class="empty">ここに手番の履歴が表示されます</li>
				<% } %>
			</ul>

			<%-- 投了ボタン（ゲーム終了後は「結果を見る」ボタンに切り替え） --%>
	<div class="side-bottom">
		<button type="button" id="resign-btn" class="resign-btn" <%= isGameEnded ? "style=\"display: none;\"" : "" %>>投了 する</button>
		<button type="button" id="reopen-result-btn" class="resign-btn" <%= isGameEnded ? "" : "style=\"display: none;\"" %>>結果を見る</button>
	</div>
		</div>
	</div>

	<%-- SCR-03：ゲーム終了時のポップアップ --%>
	<dialog id="mydialog">
		<div class="dialog-header">終　了</div>
		<div class="dialog-body">
			<p id="result-text" class="result-message"><%= (result != null) ? result : "" %></p>
			<div class="dialog-buttons">
				<button type="button" id="view-board-btn" class="dialog-action-btn btn-cancel">盤面・ログを見る</button>
				<button type="button" class="dialog-action-btn" onclick="location.href='${pageContext.request.contextPath}/Osero'">再戦　する</button>
			</div>
		</div>
	</dialog>

	<%-- 投了確認のポップアップ（SCR-03準拠デザイン・サーブレット送信版） --%>
	<dialog id="resign-dialog">
		<div class="dialog-header">投　了</div>
		<div class="dialog-body">
			<p class="confirm-message">
				<span class="turn-badge"><%= (stone == 1) ? "黒" : "白" %></span> が投了しますか？<br>
				<span class="sub-note">（相手の勝利となります）</span>
			</p>
			<div class="dialog-buttons">
				<form action="${pageContext.request.contextPath}/Osero" method="post" style="display:inline;">
					<input type="hidden" name="action" value="resign">
					<input type="hidden" name="turn" value="<%=stone%>">
					<button type="submit" id="confirm-resign-btn" class="dialog-action-btn btn-resign-confirm">投了　する</button>
				</form>
				<button type="button" id="cancel-resign-btn" class="dialog-action-btn btn-cancel">キャンセル</button>
			</div>
		</div>
	</dialog>

	<script type="text/javascript" defer="defer">
	window.addEventListener("DOMContentLoaded", () => {
		// 0. ログ欄は常に最新行までスクロールしておく
		const logBox = document.getElementById("log-box");
		if (logBox) { logBox.scrollTop = logBox.scrollHeight; }

		const resultDialog = document.getElementById("mydialog");
		const resignBtn = document.getElementById("resign-btn");
		const reopenResultBtn = document.getElementById("reopen-result-btn");
		const viewBoardBtn = document.getElementById("view-board-btn");
		const resignDialog = document.getElementById("resign-dialog");
		const cancelResignBtn = document.getElementById("cancel-resign-btn");

		// ゲーム終了状態にする共通関数（投了ボタンを「結果を見る」に変更し、全マス操作を無効化）
		function enterGameEndedMode() {
			if (resignBtn) resignBtn.style.display = "none";
			if (reopenResultBtn) reopenResultBtn.style.display = "inline-block";
			document.querySelectorAll(".cell-btn").forEach(btn => {
				btn.disabled = true;
			});
		}

		// 1. ゲーム終了ポップアップの表示（サーブレットからresultが渡された場合）
		//（enterGameEndedMode と confirmResignBtn のブロックを削除し、新しく置き換え）
		const isGameEnded = <%= isGameEnded %>;
		if (isGameEnded && resultDialog) {
			resultDialog.showModal();
		}

		// 2. 「盤面・ログを見る」ボタンでポップアップを一時的に閉じる
		if (viewBoardBtn && resultDialog) {
			viewBoardBtn.addEventListener("click", () => {
				resultDialog.close();
			});
		}

		// 3. 右下の「結果を見る」ボタンで終了ポップアップを再表示
		if (reopenResultBtn && resultDialog) {
			reopenResultBtn.addEventListener("click", () => {
				resultDialog.showModal();
			});
		}

		// 4. 投了ボタンと確認ポップアップの処理
		if (resignBtn && resignDialog) {
			resignBtn.addEventListener("click", () => {
				resignDialog.showModal();
			});
		}
		//以下の文を他の箇所で記述のため削除
		<%-- if (confirmResignBtn && resignDialog && resultDialog) {
			confirmResignBtn.addEventListener("click", () => {
				resignDialog.close();
				const currentTurn = "<%= (stone == 1) ? "黒" : "白" %>";
				const winner = (currentTurn === "黒") ? "白" : "黒";
				resultText.innerHTML = winner + "　の勝利です<br><span class=\"sub-note\">（" + currentTurn + "が投了しました）</span>";
				enterGameEndedMode();
				resultDialog.showModal();
			});
		} --%>

		if (cancelResignBtn && resignDialog) {
			cancelResignBtn.addEventListener("click", () => {
							resignDialog.close();
			});
		}

		// Escキーによる終了ポップアップの意図しない閉じを防止
		if (resultDialog) {
			resultDialog.addEventListener("cancel", (e) => {
				e.preventDefault();
			});
		}
	});
	</script>

</body>
</html>