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
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>PlayOsero</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/osero.css?v=2.0">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/mobile.css?v=1.0">
<% 
	Integer stoneObj = (Integer) session.getAttribute("stone");
	int stone = (stoneObj != null) ? stoneObj : 1;
	Integer myStoneObj = (Integer) session.getAttribute("myStone");
	int myStone = (myStoneObj != null) ? myStoneObj : 1;
	String result = (String) request.getAttribute("result");
	
	if((stone != myStone) && (result == null || result.isEmpty())){
%>	
<meta http-equiv="refresh" content="1;URL=${pageContext.request.contextPath }/OnlineOsero?waitingput=true">
<%} %>
</head>
<body>
<script>
    history.pushState(null, null, location.href);
    window.addEventListener('popstate', function () {
        history.pushState(null, null, location.href);
    });
    window.addEventListener('pageshow', function (event) {
        if (event.persisted) {
            location.reload();
        }
    });
</script>
	<%
	// サーブレットから渡される盤面・基本状態
	int[][] board = (int[][]) session.getAttribute("board");
	if (board == null) board = new int[8][8];

	Integer passObj = (Integer) session.getAttribute("pass");
	int pass = (passObj != null) ? passObj : 0;

	Integer movesObj = (Integer) session.getAttribute("moves");
	int moves = (movesObj != null) ? movesObj : 0;

	// CPUモード・強さ（0 = 交互対戦、1以上 = CPU対戦の強さレベル）
	Integer cpuObj = (Integer) request.getAttribute("cpu");
	if (cpuObj == null) cpuObj = (Integer) session.getAttribute("cpu");
	int cpu = (cpuObj != null) ? cpuObj : 99;
	cpu = 99;

	// プレイヤーの手番色（再戦時に先手/後手を引き継ぐ用。1=先手, -1=後手）
	Integer playerTurnObj = (Integer) request.getAttribute("playerTurn");
	if (playerTurnObj == null) playerTurnObj = (Integer) session.getAttribute("playerTurn");
	int playerTurn = (playerTurnObj != null) ? playerTurnObj : ((cpu != 0 && stone == -1) ? -1 : 1);

	// CPU対戦開始済みフラグ（未開始ならCPUタブ選択時に盤面操作をロック）
	Boolean cpuStartedObj = (Boolean) request.getAttribute("cpuStarted");
	if (cpuStartedObj == null) cpuStartedObj = (Boolean) session.getAttribute("cpuStarted");
	boolean cpuStarted = (cpuStartedObj != null) ? cpuStartedObj : (cpu != 0 && moves > 0);

	String passLog = (String) request.getAttribute("passLog");
	boolean[][] putableArea = (boolean[][]) session.getAttribute("putableArea");
	Integer lastX = (Integer) request.getAttribute("lastX");
	Integer lastY = (Integer) request.getAttribute("lastY");
	Integer cpuLastX = (Integer) request.getAttribute("cpuLastX");
	Integer cpuLastY = (Integer) request.getAttribute("cpuLastY");
	//String result = (String) request.getAttribute("result");
	boolean isGameEnded = (result != null && !result.trim().isEmpty());

	// ログイン情報（SCR-01-1 / SCR-01-2）
	String loginUserId = (String) session.getAttribute("userId");
	if (loginUserId == null) loginUserId = (String) session.getAttribute("UserId");
	Map<String, Object> userInfo = (Map<String, Object>) request.getAttribute("userInfo");
	if (userInfo == null) userInfo = (Map<String, Object>) session.getAttribute("userInfo");
	String nickname = (userInfo != null && userInfo.get("nickname") != null) ? String.valueOf(userInfo.get("nickname")) : null;
	String errorMessage = (String) request.getAttribute("errorMessage");

	// 手番ログ履歴
	List<String> moveLog = (List<String>) request.getAttribute("moveLog");
	if (moveLog == null) moveLog = (List<String>) session.getAttribute("moveLog");

	// 簡易ランキング用リスト（上位表示用）
	List<Map<String, Object>> rankingList = (List<Map<String, Object>>) request.getAttribute("rankingList");
	if (rankingList == null) rankingList = (List<Map<String, Object>>) session.getAttribute("rankingList");

	boolean isCpuTab = (cpu != 0 && cpu != 99);
	boolean isBoardLocked = (isCpuTab && !cpuStarted);
	%>

	<div class="wireframe-wrapper">
				<div class="side-left-column">
			<div class="mode-panel">
				<div class="mode-tabs">
					<button type="button" id="tab-pvp"
						class="mode-tab <%=!isCpuTab ? "active" : ""%>">交互対戦</button>
					<button type="button" id="tab-cpu"
						class="mode-tab <%=isCpuTab ? "active" : ""%>">CPU対戦</button>
				</div>

				<%-- 交互対戦タブ中身（ローカル対戦・オンライン対戦の2項目分割） --%>
				<div id="pane-pvp" class="mode-body"
					style="<%=!isCpuTab ? "" : "display:none;"%>">
					
					<%-- 1. ローカル対戦セクション --%>
					<div class="pvp-sub-box">
						<div class="pvp-sub-title">👥 ローカル対戦</div>
						<p class="mode-note">1つの画面を2人で交互に操作して対戦するモードです。</p>
						<% if (isCpuTab || cpu == 99) { %>
						<form action="${pageContext.request.contextPath}/CPUOsero"
							method="get" style="margin-top: 6px;">
							<input type="hidden" name="cpu" value="0">
							<input type="hidden" name="turn" value="1">
							<button type="submit" class="cpu-start-btn">ローカル対戦に切替</button>
						</form>
						<% } %>
					</div>

					<%-- 2. オンライン対戦セクション --%>
					<div class="pvp-sub-box" style="margin-top: 10px; padding-top: 10px; border-top: 1px dashed #b8cce0;">
						<div class="pvp-sub-title">🌐 オンライン対戦</div>
						<p class="mode-note">ログイン中の他プレイヤーと通信でリアルタイム対戦するモードです。</p>
						<div class="net-match-wrap" style="margin-top: 6px; position: relative;">
							<% if (loginUserId != null && !loginUserId.isEmpty()) { %>
								<form action="${pageContext.request.contextPath}/CreateRoom" method="get" style="margin: 0;">
									<input type="hidden" name="cpu" value="99">
									<input type="hidden" name="turn" value="1">
									<button type="submit" class="cpu-start-btn">オンライン対戦を開始</button>
								</form>
							<% } else { %>
								<button type="button" id="net-match-locked-btn" class="net-match-btn locked">オンライン対戦を開始</button>
								<div id="net-login-tooltip" class="net-login-tooltip">ログインが必要です</div>
							<% } %>
						</div>
					</div>
				</div>

				<%-- CPU対戦タブ中身 --%>
				<div id="pane-cpu" class="mode-body" style="<%=isCpuTab ? "" : "display:none;"%>">
					<form action="${pageContext.request.contextPath}/CPUOsero" method="get">
						<div class="cpu-row">
							<label for="cpu-select">CPUの強さ：</label>
							<select id="cpu-select" name="cpu">
								<% for (int lv = 1; lv <= 12; lv++) { %>
									<option value="<%=lv%>" <%=(cpu == lv || (cpu == 0 && lv == 6)) ? "selected" : ""%>>
										レベル<%=lv%><%=(lv == 12) ? "（非推奨）" : ""%>
									</option>
								<% } %>
							</select>
						</div>
						<div class="cpu-row">
							<label for="turn-select">あなたの手番：</label>
							<select id="turn-select" name="turn">
								<option value="1" <%=(playerTurn == 1) ? "selected" : ""%>>先　手</option>
								<option value="-1" <%=(playerTurn == -1) ? "selected" : ""%>>後　手</option>
							</select>
						</div>
						<button type="submit" class="cpu-start-btn">スタート</button>
					</form>
				</div>
			</div>

			<%-- ★中間スペース（CPU対戦時はずんだもん立ち絵、オンライン対戦時は右上の枠と同じ形式の対戦相手ボックスを表示） --%>
			<div id="left-middle-slot" class="left-middle-slot">
				<% if (cpu == 99) {
					Map<String, Object> oppInfo = (Map<String, Object>) request.getAttribute("opponentInfo");
					if (oppInfo == null) oppInfo = (Map<String, Object>) session.getAttribute("opponentInfo");
					String oppId = (oppInfo != null && oppInfo.get("userId") != null) ? String.valueOf(oppInfo.get("userId")) : "matching...";
					String oppName = (oppInfo != null && oppInfo.get("nickname") != null) ? String.valueOf(oppInfo.get("nickname")) : "対戦相手を検索中";
					Object oppWins = (oppInfo != null) ? oppInfo.get("wins") : null;
					Object oppLoses = (oppInfo != null) ? oppInfo.get("loses") : null;
					String oppStats = (oppWins != null && oppLoses != null) ? (oppWins + "勝 " + oppLoses + "敗") : "-";
				%>
				<div class="user-frame opponent-frame">
					<div class="opponent-badge">🌐 対戦相手</div>
					<dl>
						<dt>ユーザーID</dt>
						<dd><%=esc(oppId)%></dd>
						<dt>ニックネーム</dt>
						<dd><%=esc(oppName)%></dd>
						<dt>オンライン戦績</dt>
						<dd><%=esc(oppStats)%></dd>
					</dl>
				</div>
				<% } %>
			</div>
			<%-- 簡易全体ランキング（上位5名まで表示） --%>
			<div class="mini-ranking">
				<div class="mini-ranking-header">
					<span>全体ランキング</span>
					<a href="${pageContext.request.contextPath}/Ranking">詳細 &gt;</a>
				</div>
				<% if (rankingList == null || rankingList.isEmpty()) { %>
					<p class="mini-ranking-empty">未実装です</p>
				<% } else { %>
					<ul class="mini-ranking-list">
						<%
						int limit = Math.min(rankingList.size(), 5);
						for (int idx = 0; idx < limit; idx++) {
							Map<String, Object> r = rankingList.get(idx);
							String rName = (r.get("nickname") != null) ? String.valueOf(r.get("nickname")) : String.valueOf(r.get("userId"));
							Object winsObj = r.get("wins");
							int rWins = (winsObj instanceof Number) ? ((Number) winsObj).intValue() : 0;
							String topClass = (idx == 0) ? "top-1" : (idx == 1) ? "top-2" : (idx == 2) ? "top-3" : "";
						%>
						<li>
							<span class="mini-rank-num <%= topClass %>"><%= idx + 1 %>位</span>
							<span class="mini-rank-name"><%= esc(rName) %></span>
							<span class="mini-rank-score"><%= rWins %>勝</span>
						</li>
						<% } %>
					</ul>
				<% } %>
			</div>
			<div>
			<button onclick="location.href='${pageContext.request.contextPath}/CreateRoom'">オンライン戦へ</button>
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
								boolean canPut = !isGameEnded && !isBoardLocked && (board[i][j] == 0) && (putableArea == null || putableArea[i][j]) && (myStone == stone);
								boolean showHint = !isGameEnded && !isBoardLocked && (board[i][j] == 0 && putableArea != null && putableArea[i][j]) && (myStone == stone);
								boolean isLastPlaced = (lastX != null && lastY != null && lastX == i && lastY == j);
								boolean isCpuLastPlaced = (cpuLastX != null && cpuLastY != null && cpuLastX == i && cpuLastY == j);
							%>
							<td data-x="<%=i%>" data-y="<%=j%>" data-stone="<%=board[i][j]%>">
								<form action="${pageContext.request.contextPath}/OnlineOsero"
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
											<span class="stone black <%= isLastPlaced ? "last-placed" : "" %> <%= isCpuLastPlaced ? "cpu-last-placed" : "" %>"></span>
										<%
										} else if (board[i][j] == -1) {
										%>
											<span class="stone white <%= isLastPlaced ? "last-placed" : "" %> <%= isCpuLastPlaced ? "cpu-last-placed" : "" %>"></span>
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

				<%-- 右側：UIエリア（小窓 → 手番表示 → 石数カウンター → ログ欄 → 投了/結果ボタン） --%>
		<div class="right-column">
			<%-- 自分のユーザー情報・現在モードの戦績ボックス --%>
			<div class="user-frame">
				<% if (loginUserId == null || loginUserId.isEmpty()) { %>
					<% if (errorMessage != null) { %>
						<p class="frame-error"><%=esc(errorMessage)%></p>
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
				<% } else {
					String modeLabel = (cpu == 99) ? "オンライン" : (cpu != 0 ? "CPU Lv." + cpu : "ローカル");
					Object mWins = userInfo != null ? userInfo.get("modeWins") : null;
					Object mLoses = userInfo != null ? userInfo.get("modeLoses") : null;
					if (mWins == null && userInfo != null) mWins = userInfo.get("wins");
					if (mLoses == null && userInfo != null) mLoses = userInfo.get("loses");
					int wVal = (mWins instanceof Number) ? ((Number) mWins).intValue() : 0;
					int lVal = (mLoses instanceof Number) ? ((Number) mLoses).intValue() : 0;
				%>
					<dl>
						<dt>ユーザーID</dt>
						<dd><%=esc(loginUserId)%></dd>
						<dt>ニックネーム</dt>
						<dd><%=(nickname != null) ? esc(nickname) : "-"%></dd>
						<dt><%=esc(modeLabel)%>戦績</dt>
						<dd><%=wVal%>勝 <%=lVal%>敗</dd>
					</dl>
					<div class="actions">
						<a href="${pageContext.request.contextPath}/UserPage">ユーザー情報確認はこちら</a>
					</div>
				<% } %>
			</div>

			<div class="turn-display">
				<span class="turn-color"><%=(stone == 1) ? "黒" : "白"%></span> の手番です
			</div>

			<%-- 現在の黒・白の石数と優勢表示（手番とログの間） --%>
			<div class="stone-counter-box" id="stone-counter-box">
				<div class="stone-counts">
					<span class="count-black">● 黒：<strong id="black-count">2</strong></span>
					<span class="count-white">○ 白：<strong id="white-count">2</strong></span>
				</div>
				<div class="stone-advantage" id="stone-advantage">互角（同数）</div>
			</div>

			<%-- ゲームログ --%>
			<ul class="log-box" id="log-box">
				<%
				boolean hasLog = false;
				if (moveLog != null) {
					for (String line : moveLog) {
						hasLog = true;
						boolean isPassLine = line.contains("パス");
				%>
				<li <%=isPassLine ? " class=\"pass\"" : ""%>><%=esc(line)%></li>
				<%
					}
				}
				if (passLog != null && !passLog.isEmpty() && (moveLog == null || !moveLog.contains(passLog))) {
					hasLog = true;
				%>
				<li class="pass"><%=esc(passLog)%></li>
				<%
				}
				if (!hasLog) {
				%>
				<li class="empty"><%=isBoardLocked ? "「スタート」を押すとCPU対戦が始まります" : "ここに手番の履歴が表示されます"%></li>
				<% } %>
			</ul>

			<div class="side-bottom">
				<button type="button" id="resign-btn" class="resign-btn"
					<%=isGameEnded ? "style=\"display: none;\"" : ""%>>投了 する</button>
				<button type="button" id="reopen-result-btn" class="resign-btn"
					<%=isGameEnded ? "" : "style=\"display: none;\""%>>結果を見る</button>
			</div>
		</div>
	<%-- ゲーム終了ポップアップ（すべて /CPUOsero に統一） --%>
	<dialog id="mydialog">
		<div class="dialog-header">終　了</div>
		<div class="dialog-body">
			<p id="result-text" class="result-message"><%= (result != null) ? result : "" %></p>
			<div class="dialog-buttons">
				<button type="button" id="view-board-btn" class="dialog-action-btn btn-cancel">盤面・ログを見る</button>
				<% if (isCpuTab) { %>
					<form action="${pageContext.request.contextPath}/CPUOsero" method="get" style="display:inline;">
						<input type="hidden" name="cpu" value="<%=cpu%>">
						<input type="hidden" name="turn" value="<%=playerTurn%>">
						<button type="submit" class="dialog-action-btn">再戦　する</button>
					</form>
				<% } else { %>
					<a href="${pageContext.request.contextPath}/OnlineOsero?rematch=true" class="dialog-action-btn" style="text-decoration: none;">再戦　する</a>
				<% } %>


			</div>
		</div>
	</dialog>

	<%-- 投了確認ポップアップ（すべて /CPUOsero に統一） --%>
	<dialog id="resign-dialog">
		<div class="dialog-header">投　了</div>
		<div class="dialog-body">
			<p class="confirm-message">
				<span class="turn-badge"><%= (stone == 1) ? "黒" : "白" %></span> が投了しますか？<br>
				<span class="sub-note">（相手の勝利となります）</span>
			</p>
			<div class="dialog-buttons">
				<form action="${pageContext.request.contextPath}/OnlineOsero" method="post" style="display:inline;">
					<input type="hidden" name="action" value="resign">
					<input type="hidden" name="turn" value="<%=stone%>">
					<input type="hidden" name="cpu" value="<%=cpu%>">
					<input type="hidden" name="playerTurn" value="<%=playerTurn%>">
					<button type="submit" id="confirm-resign-btn" class="dialog-action-btn btn-resign-confirm">投了　する</button>
				</form>
				<button type="button" id="cancel-resign-btn" class="dialog-action-btn btn-cancel">キャンセル</button>
			</div>
		</div>
	</dialog>
 <script type="text/javascript" defer="defer">
 window.addEventListener("DOMContentLoaded", () => {
		const logBox = document.getElementById("log-box");
		if (logBox) { logBox.scrollTop = logBox.scrollHeight; }

		// 黒・白の石数と優勢リアルタイム集計
		const updateStoneCounter = () => {
			const blackNum = document.querySelectorAll(".board .stone.black").length;
			const whiteNum = document.querySelectorAll(".board .stone.white").length;
			const bEl = document.getElementById("black-count");
			const wEl = document.getElementById("white-count");
			const advEl = document.getElementById("stone-advantage");
			if (bEl && wEl && advEl) {
				bEl.textContent = blackNum;
				wEl.textContent = whiteNum;
				const diff = Math.abs(blackNum - whiteNum);
				if (blackNum > whiteNum) {
					advEl.textContent = "黒 が優勢（+" + diff + "）";
					advEl.className = "stone-advantage adv-black";
				} else if (whiteNum > blackNum) {
					advEl.textContent = "白 が優勢（+" + diff + "）";
					advEl.className = "stone-advantage adv-white";
				} else {
					advEl.textContent = "互角（同数）";
					advEl.className = "stone-advantage adv-even";
				}
			}
		};
		updateStoneCounter();

		// 未ログイン時の「ネット対戦」ボタン押下時ツールチップ表示
		const lockedBtn = document.getElementById("net-match-locked-btn");
		const tooltip = document.getElementById("net-login-tooltip");
		if (lockedBtn && tooltip) {
			lockedBtn.addEventListener("click", () => {
				tooltip.classList.add("show");
				clearTimeout(lockedBtn._timer);
				lockedBtn._timer = setTimeout(() => tooltip.classList.remove("show"), 2200);
			});
		}

		// クリック即時の石配置＆ひっくり返し描画（ラグ解消）
		const currentTurnStone = <%= stone %>;
		const dirs = [[-1,-1],[-1,0],[-1,1],[0,-1],[0,1],[1,-1],[1,0],[1,1]];

		document.querySelectorAll(".cell-form").forEach(form => {
			form.addEventListener("submit", function (e) {
				if (form.dataset.submitted === "true") {
					e.preventDefault();
					return;
				}
				form.dataset.submitted = "true";

				const x = parseInt(form.querySelector('input[name="x"]').value, 10);
				const y = parseInt(form.querySelector('input[name="y"]').value, 10);
				if (isNaN(x) || isNaN(y) || x < 0 || x > 7) return;

				const grid = Array.from({ length: 8 }, () => Array(8).fill(0));
				document.querySelectorAll(".board td").forEach(td => {
					const r = parseInt(td.dataset.x, 10);
					const c = parseInt(td.dataset.y, 10);
					grid[r][c] = parseInt(td.dataset.stone, 10) || 0;
				});

				document.querySelectorAll(".last-placed, .cpu-last-placed").forEach(el => {
					el.classList.remove("last-placed", "cpu-last-placed");
				});
				document.querySelectorAll(".putable-btn").forEach(el => el.remove());

				const colorClass = (currentTurnStone === 1) ? "black" : "white";
				const targetBtn = form.querySelector(".cell-btn");
				targetBtn.innerHTML = '<span class="stone ' + colorClass + ' last-placed"></span>';
				grid[x][y] = currentTurnStone;

				dirs.forEach(([dx, dy]) => {
					let nx = x + dx, ny = y + dy;
					const toFlip = [];
					while (nx >= 0 && nx < 8 && ny >= 0 && ny < 8 && grid[nx][ny] === -currentTurnStone) {
						toFlip.push([nx, ny]);
						nx += dx;
						ny += dy;
					}
					if (toFlip.length > 0 && nx >= 0 && nx < 8 && ny >= 0 && ny < 8 && grid[nx][ny] === currentTurnStone) {
						toFlip.forEach(([fx, fy]) => {
							const td = document.querySelector('.board td[data-x="' + fx + '"][data-y="' + fy + '"]');
							const stoneEl = td ? td.querySelector(".stone") : null;
							if (stoneEl) {
								stoneEl.classList.remove("black", "white");
								stoneEl.classList.add(colorClass);
							}
						});
					}
				});

				const turnColorEl = document.querySelector(".turn-color");
				if (turnColorEl) {
					turnColorEl.textContent = (currentTurnStone === 1) ? "白" : "黒";
				}
			});
		});

		// SCR-01-3 タブ切り替え
		const tabPvp = document.getElementById("tab-pvp");
		const tabCpu = document.getElementById("tab-cpu");
		const panePvp = document.getElementById("pane-pvp");
		const paneCpu = document.getElementById("pane-cpu");
		const isCpuStarted = <%= cpuStarted %>;
		const isGameEnded = <%= isGameEnded %>;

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
		const resignBtn = document.getElementById("resign-btn");
		const reopenResultBtn = document.getElementById("reopen-result-btn");
		const viewBoardBtn = document.getElementById("view-board-btn");
		const resignDialog = document.getElementById("resign-dialog");
		const cancelResignBtn = document.getElementById("cancel-resign-btn");

		if (isGameEnded && resultDialog) {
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
		if (resultDialog) {
			resultDialog.addEventListener("cancel", (e) => e.preventDefault());
		}
	});
	</script>

</body>
</html>
		