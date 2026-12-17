<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.*" %>
<%
	String view = request.getParameter("view");
	if (view == null) view = "play";

	// --- ダミーデータ準備 ---
	int[][] board = new int[8][8];
	board[3][3] = 1;  board[3][4] = 1;
	board[4][3] = 1;  board[4][4] = -1;
	board[2][3] = 1;

	Map<String, Object> userInfo = new HashMap<>();
	userInfo.put("userId", "user01");
	userInfo.put("nickname", "オセロ太郎");
	userInfo.put("gamesPlayed", 12);
	userInfo.put("wins", 7);
	userInfo.put("loses", 5);

	// v2.0.0仕様（a1〜h8座標形式）のダミーログ
	List<String> moveLog = Arrays.asList(
		"-（1手目）黒 がd3に置きました",
		"-（2手目）白 がc3に置きました",
		"黒 の置ける場所がなかったため、パスしました",
		"-（3手目）白 がc5に置きました"
	);

	// ログイン状態切り替え
	if ("login".equals(view) || "cpu_play".equals(view) || "end".equals(view)) {
		session.setAttribute("userId", "user01");
		session.setAttribute("userInfo", userInfo);
		request.setAttribute("userInfo", userInfo);
	} else {
		session.removeAttribute("userId");
		session.removeAttribute("userInfo");
	}

	// 画面別パラメータ設定
	if ("play".equals(view) || "login".equals(view) || "cpu_init".equals(view) || "cpu_play".equals(view) || "end".equals(view)) {
		boolean[][] putable = new boolean[8][8];
		putable[2][2] = true; putable[2][4] = true; putable[4][2] = true;

		boolean isCpu = "cpu_init".equals(view) || "cpu_play".equals(view) || "end".equals(view);
		boolean isStarted = "cpu_play".equals(view) || "end".equals(view);

		session.setAttribute("board", board);
		session.setAttribute("cpu", isCpu ? 3 : 0);
		session.setAttribute("playerTurn", 1);
		session.setAttribute("cpuStarted", isStarted);

		request.setAttribute("cpu", isCpu ? 3 : 0);
		request.setAttribute("playerTurn", 1);
		request.setAttribute("cpuStarted", isStarted);
		request.setAttribute("stone", -1);
		request.setAttribute("pass", 0);
		request.setAttribute("moves", isStarted ? 3 : 0);
		request.setAttribute("putableArea", putable);
		request.setAttribute("lastX", 2);
		request.setAttribute("lastY", 3);
		request.setAttribute("moveLog", "cpu_init".equals(view) ? new ArrayList<String>() : moveLog);
		request.setAttribute("passLog", "");
		request.setAttribute("result", "end".equals(view) ? "黒　の勝利です" : "");

	} else if ("user".equals(view)) {
		request.setAttribute("userInfo", userInfo);
		List<Map<String, Object>> kifuList = new ArrayList<>();
		for (int i = 1; i <= 6; i++) {
			Map<String, Object> k = new HashMap<>();
			k.put("gameId", i);
			k.put("playedAt", "2026/12/17 15:0" + i);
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
		request.setAttribute("kifuInfo", "2026/12/17 15:01 対局（全2手）");
		request.setAttribute("gameId", 1);
	}
%>

<%-- 対象JSPの読み込み（※ファイル名が異なる場合はここだけ変更） --%>
<% if ("register".equals(view)) { %>
	<jsp:include page="/WEB-INF/views/Register.jsp" />
<% } else if ("user".equals(view)) { %>
	<jsp:include page="/WEB-INF/views/UserPage.jsp" />
<% } else if ("replay".equals(view)) { %>
	<jsp:include page="/WEB-INF/views/GameReplay.jsp" />
<% } else { %>
	<jsp:include page="/WEB-INF/views/PlayOsero.jsp" />
<% } %>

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
	.preview-dock a:hover { background: #3a6a9c; }
	.preview-dock a.active { background: #ffca28; color: #1a2634; border-color: #d4a017; }
</style>

<div class="preview-dock">
	<strong>CSS確認:</strong>
	<a href="CssTester.jsp?view=play" class="<%= "play".equals(view) ? "active" : "" %>">SCR-01-1 交互/未ログイン</a>
	<a href="CssTester.jsp?view=login" class="<%= "login".equals(view) ? "active" : "" %>">SCR-01-2 ログイン後</a>
	<a href="CssTester.jsp?view=cpu_init" class="<%= "cpu_init".equals(view) ? "active" : "" %>">SCR-01-3 CPU開始前</a>
	<a href="CssTester.jsp?view=cpu_play" class="<%= "cpu_play".equals(view) ? "active" : "" %>">SCR-01-3 CPU対局中</a>
	<a href="CssTester.jsp?view=end" class="<%= "end".equals(view) ? "active" : "" %>">SCR-01 終了POP</a>
	<a href="CssTester.jsp?view=register" class="<%= "register".equals(view) ? "active" : "" %>">SCR-02 新規登録</a>
	<a href="CssTester.jsp?view=user" class="<%= "user".equals(view) ? "active" : "" %>">SCR-03 情報確認</a>
	<a href="CssTester.jsp?view=replay" class="<%= "replay".equals(view) ? "active" : "" %>">SCR-04 棋譜閲覧</a>
</div>
