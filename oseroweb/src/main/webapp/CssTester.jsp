<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.*" %>
<%
	String view = request.getParameter("view");
	if (view == null) view = "play";

	String device = request.getParameter("device");
	if (device == null) device = "pc";
	boolean isInFrame = "1".equals(request.getParameter("in_frame"));

	if ("mobile".equals(device) && !isInFrame) {
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>CssTester - スマホ表示確認 (390px)</title>
<style>
	body {
		margin: 0; padding: 20px 0 75px; background: #2c353f;
		display: flex; flex-direction: column; align-items: center;
		font-family: "Meiryo", sans-serif;
	}
	.phone-bezel {
		width: 390px; height: 800px; background: #ffffff;
		border: 12px solid #11161b; border-radius: 36px;
		box-shadow: 0 12px 35px rgba(0, 0, 0, 0.5); overflow: hidden;
	}
	.phone-bezel iframe { width: 100%; height: 100%; border: none; display: block; }
	.phone-label { color: #cfd8dc; font-size: 12px; margin-bottom: 8px; }
	.preview-dock {
		position: fixed; bottom: 10px; left: 10px; z-index: 99999;
		background: rgba(26, 38, 52, 0.95); color: #fff;
		padding: 6px 10px; border-radius: 8px; font-size: 12px;
		box-shadow: 0 4px 12px rgba(0, 0, 0, 0.35);
		display: flex; flex-wrap: wrap; gap: 5px; align-items: center;
	}
	.preview-dock strong { color: #ffca28; margin-right: 4px; }
	.preview-dock a {
		color: #fff; background: #2b547e; border: 1px solid #4a76a8;
		padding: 4px 8px; border-radius: 4px; text-decoration: none; font-weight: bold;
	}
	.preview-dock a.active { background: #ffca28; color: #1a2634; border-color: #d4a017; }
	.preview-dock a.device-btn { background: #2e7d32; border-color: #4caf50; }
	.preview-dock a.device-btn.active { background: #66bb6a; color: #111; }
</style>
</head>
<body>
	<div class="phone-label">📱 スマホ表示プレビュー（幅 390px × 高さ 800px）</div>
	<div class="phone-bezel">
		<iframe src="CssTester.jsp?view=<%= view %>&device=mobile&in_frame=1"></iframe>
	</div>
	<div class="preview-dock">
		<strong>表示切替:</strong>
		<a href="CssTester.jsp?view=<%= view %>&device=pc" class="device-btn">💻 PC表示</a>
		<a href="CssTester.jsp?view=<%= view %>&device=mobile" class="device-btn active">📱 スマホ(390px)</a>
		<strong style="margin-left:8px;">画面:</strong>
		<a href="CssTester.jsp?view=play&device=mobile" class="<%= "play".equals(view) ? "active" : "" %>">SCR-01-1 交互/未ログイン</a>
		<a href="CssTester.jsp?view=login&device=mobile" class="<%= "login".equals(view) ? "active" : "" %>">SCR-01-2 ログイン後</a>
		<a href="CssTester.jsp?view=net_play&device=mobile" class="<%= "net_play".equals(view) ? "active" : "" %>">🌐 ネット対戦中</a>
		<a href="CssTester.jsp?view=cpu_init&device=mobile" class="<%= "cpu_init".equals(view) ? "active" : "" %>">SCR-01-3 CPU開始前</a>
		<a href="CssTester.jsp?view=cpu_play&device=mobile" class="<%= "cpu_play".equals(view) ? "active" : "" %>">SCR-01-3 CPU対局中</a>
		<a href="CssTester.jsp?view=end&device=mobile" class="<%= "end".equals(view) ? "active" : "" %>">SCR-01 終了POP</a>
		<a href="CssTester.jsp?view=register&device=mobile" class="<%= "register".equals(view) ? "active" : "" %>">SCR-02 新規登録</a>
		<a href="CssTester.jsp?view=user&device=mobile" class="<%= "user".equals(view) ? "active" : "" %>">SCR-03 情報確認</a>
		<a href="CssTester.jsp?view=replay&device=mobile" class="<%= "replay".equals(view) ? "active" : "" %>">SCR-04 棋譜閲覧</a>
		<a href="CssTester.jsp?view=ranking&device=mobile" class="<%= "ranking".equals(view) ? "active" : "" %>">ランキング</a>
	</div>
</body>
</html>
<%
		return;
	}

	// --- 共通ダミーデータ準備 ---
	int[][] board = new int[8][8];
	board[3][3] = 1;  board[3][4] = 1;
	board[4][3] = 1;  board[4][4] = -1;
	board[2][3] = 1;
	board[2][2] = -1;

	Map<String, Object> userInfo = new HashMap<>();
	userInfo.put("userId", "user01");
	userInfo.put("nickname", "オセロ太郎");
	userInfo.put("gamesPlayed", 12);
	userInfo.put("wins", 7);
	userInfo.put("loses", 5);

	// ネット対戦用の対戦相手ダミーデータ
	Map<String, Object> opponentInfo = new HashMap<>();
	opponentInfo.put("userId", "king99");
	opponentInfo.put("nickname", "オセロ王");
	opponentInfo.put("wins", 25);
	opponentInfo.put("loses", 3);

	List<Map<String, Object>> rankingList = new ArrayList<>();
	String[][] rankSeeds = {
		{"king99", "オセロ王", "25", "3", "28"},
		{"user01", "オセロ太郎", "7", "5", "12"},
		{"shiro_chan", "白石マスター", "6", "6", "12"},
		{"kuro_san", "黒石ビギナー", "4", "8", "12"},
		{"guest05", "チャレンジャー", "2", "10", "12"},
		{"rookie", "見習いプレイヤー", "1", "5", "6"}
	};
	for (String[] s : rankSeeds) {
		Map<String, Object> r = new HashMap<>();
		r.put("userId", s[0]);
		r.put("nickname", s[1]);
		r.put("wins", Integer.parseInt(s[2]));
		r.put("loses", Integer.parseInt(s[3]));
		r.put("gamesPlayed", Integer.parseInt(s[4]));
		rankingList.add(r);
	}
	List<String> moveLog = Arrays.asList(
		"-（1手目）黒 がd3に置きました",
		"-（2手目）白 がc3に置きました",
		"黒 の置ける場所がなかったため、パスしました",
		"-（3手目）白 がc5に置きました"
	);

	if ("login".equals(view) || "net_play".equals(view) || "cpu_play".equals(view) || "end".equals(view) || "ranking".equals(view)) {
		session.setAttribute("userId", "user01");
		session.setAttribute("userInfo", userInfo);
		request.setAttribute("userInfo", userInfo);
	} else {
		session.removeAttribute("userId");
		session.removeAttribute("userInfo");
	}

	if ("play".equals(view) || "login".equals(view) || "net_play".equals(view) || "cpu_init".equals(view) || "cpu_play".equals(view) || "end".equals(view)) {
		boolean[][] putable = new boolean[8][8];
		putable[2][2] = true; putable[2][4] = true; putable[4][2] = true;

		boolean isNet = "net_play".equals(view);
		boolean isCpu = "cpu_init".equals(view) || "cpu_play".equals(view) || "end".equals(view);
		boolean isStarted = isNet || "cpu_play".equals(view) || "end".equals(view);
		int cpuVal = isNet ? 99 : (isCpu ? 3 : 0);

		session.setAttribute("board", board);
		session.setAttribute("cpu", cpuVal);
		session.setAttribute("playerTurn", 1);
		session.setAttribute("cpuStarted", isStarted);

		if (isNet) {
			request.setAttribute("opponentInfo", opponentInfo);
			session.setAttribute("opponentInfo", opponentInfo);
		}

		request.setAttribute("cpu", cpuVal);
		request.setAttribute("playerTurn", 1);
		request.setAttribute("cpuStarted", isStarted);
		request.setAttribute("stone", -1);
		request.setAttribute("pass", 0);
		request.setAttribute("moves", isStarted ? 3 : 0);
		request.setAttribute("putableArea", putable);
		request.setAttribute("lastX", 2);
		request.setAttribute("lastY", 3);
		request.setAttribute("cpuLastX", 2);
		request.setAttribute("cpuLastY", 2);
		request.setAttribute("moveLog", "cpu_init".equals(view) ? new ArrayList<String>() : moveLog);
		request.setAttribute("passLog", "");
		request.setAttribute("result", "end".equals(view)
				? "黒　の勝利です<br><span class=\"sub-note\">黒 38個 － 白 26個（12個差）</span>"
				: "");
		request.setAttribute("rankingList", rankingList);

	} else if ("ranking".equals(view)) {
		request.setAttribute("rankingList", rankingList);

	} else if ("user".equals(view)) {
		request.setAttribute("userInfo", userInfo);
		List<Map<String, Object>> kifuList = new ArrayList<>();
		for (int i = 1; i <= 6; i++) {
			Map<String, Object> k = new HashMap<>();
			k.put("gameId", i);
			k.put("playedAt", "2026/12/18 11:0" + i);
			k.put("result", (i % 2 == 1) ? "勝ち" : "負け");
			kifuList.add(k);
		}
		request.setAttribute("kifuList", kifuList);

	} else if ("replay".equals(view)) {
		session.setAttribute("board", board);
		session.setAttribute("boardHistory", Arrays.asList(board, board, board));
		request.setAttribute("nextMove", 0);
		request.setAttribute("stone", -1);
		request.setAttribute("lastX", 2);
		request.setAttribute("lastY", 3);
		request.setAttribute("textArea", String.join("\n", moveLog));
		request.setAttribute("userInfo", userInfo);
		request.setAttribute("kifuInfo", "2026/12/18 11:01 対局（全2手）");
		request.setAttribute("gameId", 1);
	}
%>

<% if ("register".equals(view)) { %>
	<jsp:include page="/WEB-INF/views/Register.jsp" />
<% } else if ("user".equals(view)) { %>
	<jsp:include page="/WEB-INF/views/UserPage.jsp" />
<% } else if ("replay".equals(view)) { %>
	<jsp:include page="/WEB-INF/views/GameReplay.jsp" />
<% } else if ("ranking".equals(view)) { %>
	<jsp:include page="/WEB-INF/views/Ranking.jsp" />
<% } else { %>
	<jsp:include page="/WEB-INF/views/PlayOsero.jsp" />
<% } %>

<link rel="stylesheet" href="${pageContext.request.contextPath}/css/mobile.css?v=1.0">

<% if (!isInFrame) { %>
<style>
	.preview-dock {
		position: fixed; bottom: 10px; left: 10px; z-index: 99999;
		background: rgba(26, 38, 52, 0.92); color: #fff;
		padding: 6px 10px; border-radius: 8px; font-size: 12px;
		box-shadow: 0 4px 12px rgba(0, 0, 0, 0.35);
		display: flex; flex-wrap: wrap; gap: 5px; align-items: center;
	}
	.preview-dock strong { color: #ffca28; margin-right: 4px; }
	.preview-dock a {
		color: #fff; background: #2b547e; border: 1px solid #4a76a8;
		padding: 4px 8px; border-radius: 4px; text-decoration: none; font-weight: bold;
	}
	.preview-dock a.active { background: #ffca28; color: #1a2634; border-color: #d4a017; }
	.preview-dock a.device-btn { background: #2e7d32; border-color: #4caf50; }
	.preview-dock a.device-btn.active { background: #66bb6a; color: #111; }
</style>

<div class="preview-dock">
	<strong>表示切替:</strong>
	<a href="CssTester.jsp?view=<%= view %>&device=pc" class="device-btn active">💻 PC表示</a>
	<a href="CssTester.jsp?view=<%= view %>&device=mobile" class="device-btn">📱 スマホ(390px)</a>
	<strong style="margin-left:8px;">画面:</strong>
	<a href="CssTester.jsp?view=play&device=pc" class="<%= "play".equals(view) ? "active" : "" %>">SCR-01-1 交互/未ログイン</a>
	<a href="CssTester.jsp?view=login&device=pc" class="<%= "login".equals(view) ? "active" : "" %>">SCR-01-2 ログイン後</a>
	<a href="CssTester.jsp?view=net_play&device=pc" class="<%= "net_play".equals(view) ? "active" : "" %>">🌐 ネット対戦中</a>
	<a href="CssTester.jsp?view=cpu_init&device=pc" class="<%= "cpu_init".equals(view) ? "active" : "" %>">SCR-01-3 CPU開始前</a>
	<a href="CssTester.jsp?view=cpu_play&device=pc" class="<%= "cpu_play".equals(view) ? "active" : "" %>">SCR-01-3 CPU対局中</a>
	<a href="CssTester.jsp?view=end&device=pc" class="<%= "end".equals(view) ? "active" : "" %>">SCR-01 終了POP</a>
	<a href="CssTester.jsp?view=register&device=pc" class="<%= "register".equals(view) ? "active" : "" %>">SCR-02 新規登録</a>
	<a href="CssTester.jsp?view=user&device=pc" class="<%= "user".equals(view) ? "active" : "" %>">SCR-03 情報確認</a>
	<a href="CssTester.jsp?view=replay&device=pc" class="<%= "replay".equals(view) ? "active" : "" %>">SCR-04 棋譜閲覧</a>
	<a href="CssTester.jsp?view=ranking&device=pc" class="<%= "ranking".equals(view) ? "active" : "" %>">SCR-05 ランキング</a>
</div>
<% } %>
	