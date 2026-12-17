<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ page import="java.util.List, java.util.Map" %>
<%!
	private static String esc(String v) {
		if (v == null) return "";
		return v.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
	}
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>PlayOsero</title>
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/osero.css?v=2.0">
</head>
<body>
<script>
    history.pushState(null, null, location.href);
    window.addEventListener('popstate', function () {
        history.pushState(null, null, location.href);
    });
</script>
	<%
	// サーブレットから渡される盤面・基本状態
	int[][] board = (int[][]) session.getAttribute("board");
	if (board == null) board = new int[8][8];

	Integer stoneObj = (Integer) request.getAttribute("stone");
	int stone = (stoneObj != null) ? stoneObj : 1;

	Integer passObj = (Integer) request.getAttribute("pass");
	int pass = (passObj != null) ? passObj : 0;

	Integer movesObj = (Integer) request.getAttribute("moves");
	int moves = (movesObj != null) ? movesObj : 0;

	// CPUモード・強さ（0 = 交互対戦、1以上 = CPU対戦の強さレベル）
	Integer cpuObj = (Integer) request.getAttribute("cpu");
	if (cpuObj == null) cpuObj = (Integer) session.getAttribute("cpu");
	int cpu = (cpuObj != null) ? cpuObj : 0;

	// プレイヤーの手番色（再戦時に先手/後手を引き継ぐ用。1=先手, -1=後手）
	Integer playerTurnObj = (Integer) request.getAttribute("playerTurn");
	if (playerTurnObj == null) playerTurnObj = (Integer) session.getAttribute("playerTurn");
	int playerTurn = (playerTurnObj != null) ? playerTurnObj : ((cpu != 0 && stone == -1) ? -1 : 1);

	// CPU対戦開始済みフラグ（未開始ならCPUタブ選択時に盤面操作をロック）
	Boolean cpuStartedObj = (Boolean) request.getAttribute("cpuStarted");
	if (cpuStartedObj == null) cpuStartedObj = (Boolean) session.getAttribute("cpuStarted");
	boolean cpuStarted = (cpuStartedObj != null) ? cpuStartedObj : (cpu != 0 && moves > 0);

	String passLog = (String) request.getAttribute("passLog");
	boolean[][] putableArea = (boolean[][]) request.getAttribute("putableArea");
	Integer lastX = (Integer) request.getAttribute("lastX");
	Integer lastY = (Integer) request.getAttribute("lastY");
	String result = (String) request.getAttribute("result");

	// ログイン情報（SCR-01-1 / SCR-01-2）
	String loginUserId = (String) session.getAttribute("userId");
	if (loginUserId == null) loginUserId = (String) session.getAttribute("UserId");
	Map<String, Object> userInfo = (Map<String, Object>) request.getAttribute("userInfo");
	if (userInfo == null) userInfo = (Map<String, Object>) session.getAttribute("userInfo");
	String nickname = (userInfo != null && userInfo.get("nickname") != null) ? String.valueOf(userInfo.get("nickname")) : null;
	String errorMessage = (String) request.getAttribute("errorMessage");

	// 手番ログ履歴（TestMoveDAO.getMoveLog の結果等）
	List<String> moveLog = (List<String>) request.getAttribute("moveLog");
	if (moveLog == null) moveLog = (List<String>) session.getAttribute("moveLog");

	boolean isCpuTab = (cpu != 0);
	boolean isBoardLocked = (isCpuTab && !cpuStarted);
	%>

	<div class="wireframe-wrapper">
		<%-- SCR-01-3：左小窓（交互対戦 / CPU対戦 タブ切り替え） --%>
		<div class="mode-panel">
			<div class="mode-tabs">
				<button type="button" id="tab-pvp" class="mode-tab <%= !isCpuTab ? "active" : "" %>">交互対戦</button>
				<button type="button" id="tab-cpu" class="mode-tab <%= isCpuTab ? "active" : "" %>">CPU対戦</button>
			</div>

			<%-- 交互対戦タブ中身 --%>
			<div id="pane-pvp" class="mode-body" style="<%= !isCpuTab ? "" : "display:none;" %>">
				<p class="mode-note">1つの画面で黒・白交互に打つモードです。</p>
				<% if (isCpuTab) { %>
					<form action="${pageContext.request.contextPath}/CPUOsero" method="get" style="margin-top: 10px;">
						<button type="submit" class="cpu-start-btn">交互対戦に切替</button>
					</form>
				<% } %>
			</div>

			<%-- CPU対戦タブ中身（サーブレットへ cpu, turn, x=99, y=99 等を送信） --%>
			<div id="pane-cpu" class="mode-body" style="<%= isCpuTab ? "" : "display:none;" %>">
				<form action="${pageContext.request.contextPath}/CPUOsero" method="post">
					<input type="hidden" name="x" value="99">
					<input type="hidden" name="y" value="99">
					<input type="hidden" name="pass" value="0">
					<input type="hidden" name="moves" value="0">
					<input type="hidden" name="isStart" value="true">

					<div class="cpu-row">
						<label for="cpu-select">CPUの強さ：</label>
						<select id="cpu-select" name="cpu">
							<option value="1" <%= (cpu == 1) ? "selected" : "" %>>よわい</option>
							<option value="3" <%= (cpu == 3 || cpu == 0) ? "selected" : "" %>>ふつう</option>
							<option value="6" <%= (cpu == 6) ? "selected" : "" %>>つよい</option>
						</select>
					</div>
					<div class="cpu-row">
						<label for="turn-select">あなたの手番：</label>
						<select id="turn-select" name="turn">
							<option value="1" <%= (playerTurn == 1) ? "selected" : "" %>>先　手</option>
							<option value="-1" <%= (playerTurn == -1) ? "selected" : "" %>>後　手</option>
						</select>
					</div>
					<button type="submit" class="cpu-start-btn">スタート</button>
				</form>
			</div>
		</div>

		<%-- 中央：8x8 盤面（上：a〜h、左：1〜8 座標付き） --%>
		<div class="left-column">
			<div class="board-with-coords">
				<div class="coord-top">
					<span>a</span><span>b</span><span>c</span><span>d</span>
					<span>e</span><span>f</span><span>g</span><span>h</span>
				</div>
				<div class="coord-body">
					<div class="coord-left">
						<span>1</span><span>2</span><span>3</span><span>4</span>
						<span>5</span><span>6</span><span>7</span><span>8</span>
					</div>
					<table class="board">
						<%
						for (int i = 0; i < 8; i++) {
						%>
						<tr>
							<%
							for (int j = 0; j < 8; j++) {
								boolean canPut = !isBoardLocked && (board[i][j] == 0) && (putableArea == null || putableArea[i][j]);
								boolean showHint = !isBoardLocked && (board[i][j] == 0 && putableArea != null && putableArea[i][j]);
								boolean isLastPlaced = (lastX != null && lastY != null && lastX == i && lastY == j);
							%>
							<td>
								<form action="${pageContext.request.contextPath}/CPUOsero"
									method="post" class="cell-form">
									<input type="hidden" name="x" value="<%=i%>">
									<input type="hidden" name="y" value="<%=j%>">
									<input type="hidden" name="turn" value="<%=stone%>">
									<input type="hidden" name="pass" value="<%=pass%>">
									<input type="hidden" name="moves" value="<%=moves%>">
									<input type="hidden" name="cpu" value="<%=cpu%>">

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
			</div>
		</div>

		<%-- 右側：UIエリア（小窓 → 手番表示 → ログ欄 → 投了/結果ボタン） --%>
		<div class="right-column">

			<%-- 小窓（SCR-01-1 ログイン前 / SCR-01-2 ログイン後 ※ログアウトはSCR-03のみ） --%>
			<div class="user-frame">
				<% if (loginUserId == null || loginUserId.isEmpty()) { %>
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
					<dl>
						<dt>ユーザーID</dt>
						<dd><%= esc(loginUserId) %></dd>
						<dt>ニックネーム</dt>
						<dd><%= (nickname != null) ? esc(nickname) : "-" %></dd>
					</dl>
					<div class="actions">
						<a href="${pageContext.request.contextPath}/UserPage">ユーザー情報確認はこちら</a>
					</div>
				<% } %>
			</div>

			<%-- 手番表示 --%>
			<div class="turn-display">
				<span class="turn-color"><%= (stone == 1) ? "黒" : "白" %></span> の手番です
			</div>

			<%-- ログ欄 --%>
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
				if (passLog != null && !passLog.isEmpty() && (moveLog == null || !moveLog.contains(passLog))) {
					hasLog = true;
				%>
					<li class="pass"><%= esc(passLog) %></li>
				<%
				}
				if (!hasLog) {
				%>
					<li class="empty"><%= isBoardLocked ? "「スタート」を押すとCPU対戦が始まります" : "ここに手番の履歴が表示されます" %></li>
				<% } %>
			</ul>

			<%-- 投了 / 結果ボタン --%>
			<div class="side-bottom">
				<button type="button" id="resign-btn" class="resign-btn" <%= isBoardLocked ? "disabled" : "" %>>投了 する</button>
				<button type="button" id="reopen-result-btn" class="resign-btn" style="display: none;">結果を見る</button>
			</div>
		</div>
	</div>

	<%-- ゲーム終了ポップアップ（CPU対戦中は設定を引き継いで再戦、交互対戦は通常再戦） --%>
	<dialog id="mydialog">
		<div class="dialog-header">終　了</div>
		<div class="dialog-body">
			<p id="result-text" class="result-message"><%= (result != null) ? result : "" %></p>
			<div class="dialog-buttons">
				<button type="button" id="view-board-btn" class="dialog-action-btn btn-cancel">盤面・ログを見る</button>
				<% if (isCpuTab) { %>
					<form action="${pageContext.request.contextPath}/CPUOsero" method="post" style="margin: 0;">
						<input type="hidden" name="x" value="99">
						<input type="hidden" name="y" value="99">
						<input type="hidden" name="pass" value="0">
						<input type="hidden" name="moves" value="0">
						<input type="hidden" name="isStart" value="true">
						<input type="hidden" name="cpu" value="<%= cpu %>">
						<input type="hidden" name="turn" value="<%= playerTurn %>">
						<button type="submit" class="dialog-action-btn">再戦　する</button>
					</form>
				<% } else { %>
					<button type="button" class="dialog-action-btn" onclick="location.href='${pageContext.request.contextPath}/CPUOsero'">再戦　する</button>
				<% } %>
			</div>
		</div>
	</dialog>

	<%-- 投了確認ポップアップ --%>
	<dialog id="resign-dialog">
		<div class="dialog-header">投　了</div>
		<div class="dialog-body">
			<p class="confirm-message">
				<span class="turn-badge"><%= (stone == 1) ? "黒" : "白" %></span> が投了しますか？<br>
				<span class="sub-note">（相手の勝利となります）</span>
			</p>
			<div class="dialog-buttons">
				<button type="button" id="confirm-resign-btn" class="dialog-action-btn btn-resign-confirm">投了　する</button>
				<button type="button" id="cancel-resign-btn" class="dialog-action-btn btn-cancel">キャンセル</button>
			</div>
		</div>
	</dialog>

	<script type="text/javascript" defer="defer">
	window.addEventListener("DOMContentLoaded", () => {
		const logBox = document.getElementById("log-box");
		if (logBox) { logBox.scrollTop = logBox.scrollHeight; }

		// SCR-01-3 タブ切り替え（対局開始済み・ゲーム終了後は盤面ロック状態を維持）
		const tabPvp = document.getElementById("tab-pvp");
		const tabCpu = document.getElementById("tab-cpu");
		const panePvp = document.getElementById("pane-pvp");
		const paneCpu = document.getElementById("pane-cpu");
		const isCpuStarted = <%= cpuStarted %>;
		let isGameEnded = false;

		const putableCells = Array.from(document.querySelectorAll(".cell-btn")).filter(btn => !btn.disabled);

		if (tabPvp && tabCpu && panePvp && paneCpu) {
			tabPvp.addEventListener("click", () => {
				tabPvp.classList.add("active");
				tabCpu.classList.remove("active");
				panePvp.style.display = "";
				paneCpu.style.display = "none";
				if (!isCpuStarted && !isGameEnded) {
					putableCells.forEach(btn => btn.disabled = false);
					document.querySelectorAll(".putable-btn").forEach(el => el.style.display = "");
				}
			});

			tabCpu.addEventListener("click", () => {
				tabCpu.classList.add("active");
				tabPvp.classList.remove("active");
				paneCpu.style.display = "";
				panePvp.style.display = "none";
				if (!isCpuStarted && !isGameEnded) {
					putableCells.forEach(btn => btn.disabled = true);
					document.querySelectorAll(".putable-btn").forEach(el => el.style.display = "none");
				}
			});
		}

		// 終了・投了ポップアップ処理
		const resultDialog = document.getElementById("mydialog");
		const resultText = document.getElementById("result-text");
		const resignBtn = document.getElementById("resign-btn");
		const reopenResultBtn = document.getElementById("reopen-result-btn");
		const viewBoardBtn = document.getElementById("view-board-btn");
		const resignDialog = document.getElementById("resign-dialog");
		const cancelResignBtn = document.getElementById("cancel-resign-btn");
		const confirmResignBtn = document.getElementById("confirm-resign-btn");

		function enterGameEndedMode() {
			isGameEnded = true;
			if (resignBtn) resignBtn.style.display = "none";
			if (reopenResultBtn) reopenResultBtn.style.display = "inline-block";
			document.querySelectorAll(".cell-btn").forEach(btn => btn.disabled = true);
			document.querySelectorAll(".putable-btn").forEach(el => el.style.display = "none");
		}

		const result = "<%= (result != null) ? esc(result) : "" %>";
		if (result.trim() !== "") {
			enterGameEndedMode();
			resultDialog.showModal();
		}

		if (viewBoardBtn && resultDialog) {
			viewBoardBtn.addEventListener("click", () => resultDialog.close());
		}
		if (reopenResultBtn && resultDialog) {
			reopenResultBtn.addEventListener("click", () => resultDialog.showModal());
		}
		if (resignBtn && resignDialog) {
			resignBtn.addEventListener("click", () => resignDialog.showModal());
		}
		if (cancelResignBtn && resignDialog) {
			cancelResignBtn.addEventListener("click", () => resignDialog.close());
		}
		if (confirmResignBtn && resignDialog && resultDialog) {
			confirmResignBtn.addEventListener("click", () => {
				resignDialog.close();
				const currentTurn = "<%= (stone == 1) ? "黒" : "白" %>";
				const winner = (currentTurn === "黒") ? "白" : "黒";
				resultText.innerHTML = winner + "　の勝利です<br><span class=\"sub-note\">（" + currentTurn + "が投了しました）</span>";
				enterGameEndedMode();
				resultDialog.showModal();
			});
		}
		if (resultDialog) {
			resultDialog.addEventListener("cancel", (e) => e.preventDefault());
		}
	});
	</script>

</body>
</html>
