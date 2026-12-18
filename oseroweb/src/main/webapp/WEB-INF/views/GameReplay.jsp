<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ page import="java.util.List, java.util.Map" %>
<%!
	private static String esc(String v) {
		if (v == null) return "";
		return v.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
	}
%>
<%
	// ---- GameReplay（TestReplay.jsp と同じ受け渡し）----
	// session : board（表示する盤面 int[][]）, boardHistory（手ごとの盤面 List<int[][]>。0番目=初期配置）
	// request : nextMove, stone, lastX, lastY, passLog, textArea（ログ全文・改行区切り）
	// ※以下は任意。あれば表示に使う: userInfo(Map), kifuInfo(String), gameId
	int[][] board = (int[][]) session.getAttribute("board");
	if (board == null) {
		board = new int[8][8];
	}
	List<int[][]> boardHistory = (List<int[][]>) session.getAttribute("boardHistory");

	// 現在表示中の手数。TestReplay.jsp では <option> を (i == nextMove + 1) で選択状態にしているため同じ扱い
	Integer nextMoveObj = (Integer) request.getAttribute("nextMove");
	int current = (nextMoveObj != null) ? nextMoveObj + 1 : 0;
	int last = (boardHistory != null && boardHistory.size() > 0) ? boardHistory.size() - 1 : 0;
	if (current < 0) current = 0;
	if (current > last) current = last;

	Integer stoneObj = (Integer) request.getAttribute("stone");
	int stone = (stoneObj != null) ? stoneObj : 1;
	Integer lastX = (Integer) request.getAttribute("lastX");
	Integer lastY = (Integer) request.getAttribute("lastY");
	String passLog = (String) request.getAttribute("passLog");
	String textArea = (String) request.getAttribute("textArea");
	String kifuInfo = (String) request.getAttribute("kifuInfo");
	Map<String, Object> userInfo = (Map<String, Object>) request.getAttribute("userInfo");
	Object gameId = request.getAttribute("gameId");

	// 手数移動のリンク先（GameReplay?move=n）。gameId があれば付ける
	String base = request.getContextPath() + "/GameReplayView?"
			+ (gameId != null ? "gameId=" + gameId + "&" : "") + "move=";
	boolean atFirst = (current <= 0);
	boolean atLast = (current >= last);

	// ログ欄の行（passLog が textArea に含まれていなければ末尾に足す）
	String[] logLines = (textArea != null && !textArea.trim().isEmpty()) ? textArea.split("\\r?\\n") : new String[0];
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>棋譜閲覧</title>
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/osero.css?v=2.0">
</head>
<body>
	<%-- SCR-04：棋譜閲覧画面（基本は対局画面と同じ外観。盤面は操作不可） --%>
	<div class="page wide">
		<jsp:include page="/WEB-INF/views/common/PageHeader.jsp">
			<jsp:param name="title" value="棋　譜　閲　覧" />
		</jsp:include>
		<div class="page-body">
	<div class="kifu-wrapper">
		<div class="kifu-main">

			<%-- 左：情報確認画面へ戻る（SCR-01へ戻るボタンは共通ヘッダ） --%>
			<div class="kifu-left">
				<a class="back-btn" href="${pageContext.request.contextPath}/UserPage">情報確認<br>画面に戻る</a>
			</div>

			<%-- 中央：盤面（上：a〜h、左：1〜8 座標付き） --%>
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
									int v = board[i][j];
									boolean isLast = (lastX != null && lastY != null && lastX == i && lastY == j);
								%>
								<td>
									<% if (v == 1) { %>
										<span class="stone black <%= isLast ? "last-placed" : "" %>"></span>
									<% } else if (v == -1) { %>
										<span class="stone white <%= isLast ? "last-placed" : "" %>"></span>
									<% } %>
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


			<%-- 右：UIエリア（対局画面と同じ並び：情報欄 → 手番 → ログ） --%>
			<div class="right-column">
				<div class="user-frame">
					<dl>
						<dt>ユーザーID</dt>
						<dd><%= (userInfo != null) ? esc(String.valueOf(userInfo.get("userId"))) : "-" %></dd>
						<dt>ニックネーム</dt>
						<dd><%= (userInfo != null) ? esc(String.valueOf(userInfo.get("nickname"))) : "-" %></dd>
					</dl>
					<p class="kifu-info"><%= esc(kifuInfo) %></p>
				</div>

				<div class="turn-display">
					<span class="turn-color"><%= (stone == 1) ? "黒" : "白" %></span> の手番です
				</div>

				<ul class="log-box" id="log-box">
					<%
					boolean hasLog = false;
					for (String line : logLines) {
						if (line.trim().isEmpty()) continue;
						hasLog = true;
					%>
						<li<%= line.contains("パス") ? " class=\"pass\"" : "" %>><%= esc(line) %></li>
					<%
					}
					if (passLog != null && !passLog.isEmpty() && (textArea == null || !textArea.contains(passLog))) {
						hasLog = true;
					%>
						<li class="pass"><%= esc(passLog) %></li>
					<%
					}
					if (!hasLog) {
					%>
						<li class="empty">（初期配置）</li>
					<% } %>
				</ul>
			</div>
		</div>

		<%-- 手番操作バー：盤面を boardHistory の手数に合わせて動かす --%>
		<div class="kifu-nav">
			<a href="<%= base %>0" class="<%= atFirst ? "disabled" : "" %>">&lt;&lt; 最初</a>
			<a href="<%= base + (current - 1) %>" class="<%= atFirst ? "disabled" : "" %>">&lt; 1手前</a>

			<form action="${pageContext.request.contextPath}/GameReplayView" method="get">
				<% if (gameId != null) { %><input type="hidden" name="gameId" value="<%= gameId %>"><% } %>
				<input type="number" name="move" min="0" max="<%= last %>" value="<%= current %>" required>
				<button type="submit">手目に飛ぶ</button>
			</form>

			<a href="<%= base + (current + 1) %>" class="<%= atLast ? "disabled" : "" %>">1手先 &gt;</a>
			<a href="<%= base + last %>" class="<%= atLast ? "disabled" : "" %>">最後 &gt;&gt;</a>
			<span class="count"><%= current %> / <%= last %> 手</span>
		</div>
	</div>
		</div>
	</div>

	<script>
	// ログ欄は最新行までスクロール
	(function () {
		var box = document.getElementById("log-box");
		if (box) { box.scrollTop = box.scrollHeight; }
	})();
	</script>

	
</body>
</html>
