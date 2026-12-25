<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ page import="java.util.List, java.util.Map" %>
<%!
	private static String esc(String v) {
		if (v == null) return "";
		return v.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
	}

	private static int num(Object o) {
		return (o instanceof Number) ? ((Number) o).intValue() : 0;
	}
%>
<%
	List<Map<String, Object>> rankingList = (List<Map<String, Object>>) request.getAttribute("rankingList");
	String errorMessage = (String) request.getAttribute("errorMessage");
	String loginUserId = (String) session.getAttribute("userId");

	// 現在選択中のランキング種別（all / online / cpu / local）
	String currentMode = request.getParameter("mode");
	if (currentMode == null || currentMode.isEmpty()) {
		Object attrMode = request.getAttribute("mode");
		currentMode = (attrMode != null) ? String.valueOf(attrMode) : "all";
	}
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>全体ランキング</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/osero.css?v=2.0">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/mobile.css?v=1.0">
</head>
<body>
	<div class="page">
		<jsp:include page="/WEB-INF/views/common/PageHeader.jsp">
			<jsp:param name="title" value="ラ　ン　キ　ン　グ" />
		</jsp:include>

		<%-- ★ヘッダー直下・スクロール部分の上のランキング切替タブ --%>
		<div class="ranking-mode-tabs">
			<a href="${pageContext.request.contextPath}/Ranking?mode=all"
			   class="rank-tab <%= "all".equals(currentMode) ? "active" : "" %>">総合ランキング</a>
			<a href="${pageContext.request.contextPath}/Ranking?mode=online"
			   class="rank-tab <%= "online".equals(currentMode) ? "active" : "" %>">🌐 オンライン対戦</a>
			<a href="${pageContext.request.contextPath}/Ranking?mode=cpu"
			   class="rank-tab <%= "cpu".equals(currentMode) ? "active" : "" %>">🤖 CPU対戦</a>
			<a href="${pageContext.request.contextPath}/Ranking?mode=local"
			   class="rank-tab <%= "local".equals(currentMode) ? "active" : "" %>">👥 ローカル対戦</a>
		</div>

		<div class="page-body">
			<% if (errorMessage != null) { %>
				<p class="error-text"><%= esc(errorMessage) %></p>
			<% } %>

			<div class="record-scroll ranking-scroll">
				<table class="record-table ranking-table">
					<thead>
						<tr>
							<th>順位</th>
							<th>ニックネーム（ID）</th>
							<th>勝利数</th>
							<th>敗北数</th>
							<th>総対戦数</th>
							<th>勝率</th>
						</tr>
					</thead>
					<tbody>
						<%
						if (rankingList == null || rankingList.isEmpty()) {
						%>
							<tr><td colspan="6" class="none">ランキングデータはまだありません</td></tr>
						<%
						} else {
							int rank = 1;
							for (Map<String, Object> row : rankingList) {
								String uid = String.valueOf(row.get("userId"));
								String nick = (row.get("nickname") != null) ? String.valueOf(row.get("nickname")) : uid;
								int wins = num(row.get("wins"));
								int loses = num(row.get("loses"));
								int played = num(row.get("gamesPlayed"));
								String winRate = (played > 0) ? String.format("%.1f %%", wins * 100.0 / played) : "-";
								boolean isMe = (loginUserId != null && loginUserId.equals(uid));
								String rankClass = (rank == 1) ? "rank-1" : (rank == 2) ? "rank-2" : (rank == 3) ? "rank-3" : "";
						%>
							<tr <%= isMe ? "id=\"my-rank\" class=\"my-rank-row\"" : "" %>>
								<td><span class="rank-badge <%= rankClass %>"><%= rank %>位</span></td>
								<td>
									<strong><%= esc(nick) %></strong>
									<span class="sub-id">（<%= esc(uid) %>）</span>
									<% if (isMe) { %><span class="me-tag">あなた</span><% } %>
								</td>
								<td><%= wins %> 勝</td>
								<td><%= loses %> 敗</td>
								<td><%= played %> 戦</td>
								<td><strong><%= winRate %></strong></td>
							</tr>
						<%
								rank++;
							}
						}
						%>
					</tbody>
				</table>
			</div>

			<%-- ログイン中のみ表示：情報確認画面（SCR-03）へ戻るボタン --%>
			<% if (loginUserId != null && !loginUserId.isEmpty()) { %>
				<div class="records-actions">
					<a href="${pageContext.request.contextPath}/UserPage" class="dialog-action-btn btn-rank-jump">情報確認画面に戻る</a>
				</div>
			<% } %>
		</div>
	</div>
</body>
</html>

