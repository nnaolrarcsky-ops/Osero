<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ page import="java.util.List, java.util.Map"%>
<%!private static String esc(String v) {
		if (v == null)
			return "";
		return v.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
	}

	private static int num(Object o) {
		return (o instanceof Number) ? ((Number) o).intValue() : 0;
	}

	private static String calcRate(int w, int p) {
		return (p > 0) ? String.format("%.1f %%", w * 100.0 / p) : "-";
	}%>
<%
Map<String, Object> userInfo = (Map<String, Object>) request.getAttribute("userInfo");
String errorMessage = (String) request.getAttribute("errorMessage");
List<Map<String, Object>> kifuList = (List<Map<String, Object>>) request.getAttribute("kifuList");

// 通算戦績
int played = 0, wins = 0, loses = 0;
// モード別戦績（Servlet側で用意されていれば取得、未設定時は0または通算にフォールバック）
int localPlayed = 0, localWins = 0, localLoses = 0;
int cpuPlayed = 0, cpuWins = 0, cpuLoses = 0;
int onlinePlayed = 0, onlineWins = 0, onlineLoses = 0;

String userId = "", nickname = "";
if (userInfo != null) {
	played = num(userInfo.get("games_played") != null ? userInfo.get("games_played") : userInfo.get("gamesPlayed"));
	wins = num(userInfo.get("wins"));
	loses = num(userInfo.get("loses"));
	userId = String.valueOf(userInfo.get("userId"));
	nickname = String.valueOf(userInfo.get("nickname"));

	localPlayed = num(userInfo.get("local_played"));
	localWins = num(userInfo.get("local_wins"));
	localLoses = num(userInfo.get("local_loses"));

	cpuPlayed = num(userInfo.get("cpu_played"));
	cpuWins = num(userInfo.get("cpu_wins"));
	cpuLoses = num(userInfo.get("cpu_loses"));

	onlinePlayed = num(userInfo.get("online_played"));
	onlineWins = num(userInfo.get("online_wins"));
	onlineLoses = num(userInfo.get("online_loses"));
}

Object rankObj = request.getAttribute("myRank");
if (rankObj == null && userInfo != null)
	rankObj = userInfo.get("rank");
String myRankText = (rankObj != null) ? rankObj + " 位" : "-";
%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>情報確認</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/osero.css?v=2.0">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/mobile.css?v=1.0">
</head>
<body>
	<%-- SCR-03：情報確認画面 --%>
	<div class="page">
		<jsp:include page="/WEB-INF/views/common/PageHeader.jsp">
			<jsp:param name="title" value="情　報　確　認" />
			<jsp:param name="showLogout" value="true" />
		</jsp:include>

		<div class="page-body">
			<% if (errorMessage != null) { %>
				<p class="error-text"><%=esc(errorMessage)%></p>
			<% } %>

			<div class="info-layout">
				<%-- 左：登録情報と戦績（モード別タブ切替対応） --%>
				<div class="profile">
					<dl>
						<div class="item">
							<dt>ユーザーID：</dt>
							<dd><%=esc(userId)%></dd>
						</div>
						<div class="item">
							<dt>ニックネーム：</dt>
							<dd><%=esc(nickname)%></dd>
						</div>
						<div class="item">
							<dt>パスワード：</dt>
							<dd>●●●●●●（秘匿）</dd>
						</div>
					</dl>

					<%-- ★対戦モード切替タブ（戦績＆右側の棋譜一覧も連動して絞り込み） --%>
					<div class="mode-filter-tabs" style="margin-top: 14px;">
						<button type="button" class="filter-tab active" data-mode="all">通算</button>
						<button type="button" class="filter-tab" data-mode="local">ローカル</button>
						<button type="button" class="filter-tab" data-mode="cpu">CPU</button>
						<button type="button" class="filter-tab" data-mode="online">オンライン</button>
					</div>

					<dl id="stats-display">
						<div class="item">
							<dt>対戦数：</dt>
							<dd><span id="stat-played"><%=played%></span> 戦</dd>
						</div>
						<div class="item">
							<dt>勝利数：</dt>
							<dd><span id="stat-wins"><%=wins%></span> 勝</dd>
						</div>
						<div class="item">
							<dt>敗北数：</dt>
							<dd><span id="stat-loses"><%=loses%></span> 敗</dd>
						</div>
						<div class="item">
							<dt>勝 率：</dt>
							<dd id="stat-rate"><%=calcRate(wins, played)%></dd>
						</div>
						<div class="item">
							<dt>現在の順位：</dt>
							<dd><strong id="stat-rank"><%=esc(myRankText)%></strong></dd>
						</div>
					</dl>
				</div>

				<%-- 右：棋譜記録（IDの横に対戦の種類を表示） --%>
				<div class="records">
					<form action="${pageContext.request.contextPath}/GameReplayView" method="get">
						<div class="record-scroll">
							<table class="record-table">
								<thead>
									<tr>
										<th>ID / 対戦種別</th>
										<th>対戦の日時</th>
										<th>勝敗</th>
										<th></th>
									</tr>
								</thead>
								<tbody id="kifu-tbody">
									<% if (kifuList == null || kifuList.isEmpty()) { %>
										<tr>
											<td colspan="4" class="none">棋譜記録はまだありません</td>
										</tr>
									<% } else {
										for (Map<String, Object> k : kifuList) {
											String gid = String.valueOf(k.get("gameId"));
											// 対戦モード判別（Servlet側から modeName / cpu 等が渡されていれば判定、未設定時はローカル）
											String rawMode = (k.get("modeName") != null) ? String.valueOf(k.get("modeName")) : "";
											Object cpuValObj = k.get("cpu");
											int kCpu = (cpuValObj instanceof Number) ? ((Number) cpuValObj).intValue() : 0;

											String modeKey = "local";
											String modeBadge = "ローカル";
											if (!rawMode.isEmpty()) {
												modeBadge = rawMode;
												if (rawMode.contains("オンライン")) modeKey = "online";
												else if (rawMode.contains("CPU")) modeKey = "cpu";
											} else if (kCpu == 99) {
												modeKey = "online";
												modeBadge = "オンライン";
											} else if (kCpu > 0) {
												modeKey = "cpu";
												modeBadge = "CPU Lv." + kCpu;
											}
									%>
									<tr class="kifu-row" data-mode="<%=modeKey%>">
										<td>
											<strong><%=esc(gid)%></strong>
											<span class="game-mode-badge"><%=esc(modeBadge)%></span>
										</td>
										<td><%=esc(String.valueOf(k.get("playedAt")))%></td>
										<td><%=esc(String.valueOf(k.get("result")))%></td>
										<td>
											<label class="pick">
												<input type="radio" name="gameId" value="<%=esc(gid)%>" required>
												<span>選択</span>
											</label>
										</td>
									</tr>
									<% } } %>
								</tbody>
							</table>
						</div>

						<div class="records-actions">
							<a href="${pageContext.request.contextPath}/Ranking#my-rank" id="rank-jump-link" class="dialog-action-btn btn-rank-jump">ランキングで自分の位置を見る</a>
							<button type="submit" class="dialog-action-btn">棋譜を確認する</button>
						</div>
					</form>
				</div>
			</div>
		</div>
	</div>

	<script>
		// モード別戦績データ定義
		const statsMap = {
			all:    { played: <%=played%>,       wins: <%=wins%>,       loses: <%=loses%>,       rate: "<%=calcRate(wins, played)%>",             rank: "<%=esc(myRankText)%>" },
			local:  { played: <%=localPlayed%>,  wins: <%=localWins%>,  loses: <%=localLoses%>,  rate: "<%=calcRate(localWins, localPlayed)%>",   rank: "-" },
			cpu:    { played: <%=cpuPlayed%>,    wins: <%=cpuWins%>,    loses: <%=cpuLoses%>,    rate: "<%=calcRate(cpuWins, cpuPlayed)%>",       rank: "-" },
			online: { played: <%=onlinePlayed%>, wins: <%=onlineWins%>, loses: <%=onlineLoses%>, rate: "<%=calcRate(onlineWins, onlinePlayed)%>", rank: "-" }
		};

		// タブ切り替えイベント（戦績数値 ＋ 棋譜一覧の絞り込み ＋ ランキングリンクのmodeパラメータ連動）
		document.querySelectorAll('.filter-tab').forEach(tab => {
			tab.addEventListener('click', () => {
				document.querySelectorAll('.filter-tab').forEach(t => t.classList.remove('active'));
				tab.classList.add('active');

				const mode = tab.dataset.mode;
				const st = statsMap[mode] || statsMap.all;
				document.getElementById('stat-played').textContent = st.played;
				document.getElementById('stat-wins').textContent = st.wins;
				document.getElementById('stat-loses').textContent = st.loses;
				document.getElementById('stat-rate').textContent = st.rate;
				document.getElementById('stat-rank').textContent = st.rank;

				// 棋譜テーブルの行フィルタリング
				document.querySelectorAll('.kifu-row').forEach(row => {
					row.style.display = (mode === 'all' || row.dataset.mode === mode) ? '' : 'none';
				});

				// ランキング画面へのリンクにも選択中モードを引き継ぐ
				const rankLink = document.getElementById('rank-jump-link');
				if (rankLink) {
					rankLink.href = "${pageContext.request.contextPath}/Ranking?mode=" + mode + "#my-rank";
				}
			});
		});

		// 選択中の行を黄色で強調
		document.querySelectorAll('.pick input').forEach(function(r) {
			r.addEventListener('change', function() {
				document.querySelectorAll('.record-table tr.selected').forEach(function(t) {
					t.classList.remove('selected');
				});
				r.closest('tr').classList.add('selected');
			});
		});
	</script>
</body>
</html>
