<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ page import="java.util.List, java.util.Map"%>
<%!
	private static String esc(String v) {
		if (v == null) return "";
		return v.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
	}
%>
<%
	List<Map<String, Object>> rankingList = (List<Map<String, Object>>) request.getAttribute("rankingList");
	String currentType = (String) request.getAttribute("currentType");
	if (currentType == null) currentType = "pc1";
	String rankingTitle = (String) request.getAttribute("rankingTitle");
	if (rankingTitle == null) rankingTitle = "ランキング";
	String errorMessage = (String) request.getAttribute("errorMessage");
	String loginUserId = (String) request.getAttribute("loginUserId");
	String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>ランキング（テスト表示）</title>
<link rel="stylesheet" href="<%= ctx %>/css/osero.css">
<style>
	.rank-tabs {
		position: relative;
		z-index: 10;
		display: flex;
		flex-wrap: wrap;
		gap: 8px;
		margin-bottom: 16px;
	}
	.rank-tabs a {
		display: inline-block;
		padding: 8px 14px;
		border: 1px solid #444;
		border-radius: 4px;
		text-decoration: none;
		color: #222;
		background: #f4f4f4;
		font-size: 14px;
	}
	.rank-tabs a.active {
		background: #2e7d32;
		color: #fff;
		border-color: #1b5e20;
		font-weight: bold;
	}
</style>

</head>
<body>
	<div class="page">
		<jsp:include page="/WEB-INF/views/common/PageHeader.jsp">
			<jsp:param name="title" value="ラ　ン　キ　ン　グ" />
			<jsp:param name="showLogout" value="true" />
		</jsp:include>

		<div class="page-body">
			<% if (errorMessage != null) { %>
				<p class="error-text"><%= esc(errorMessage) %></p>
			<% } %>

			<%-- 1. 対戦形式の切り替えボタン --%>
<div class="rank-tabs">
	<% for (int lv = 1; lv <= 12; lv++) {
		String key = "pc" + lv;
	%>
		<a href="<%= ctx %>/Ranking?type=<%= key %>" class="<%= key.equals(currentType) ? "active" : "" %>">CPU Lv<%= lv %></a>
	<% } %>
	<a href="<%= ctx %>/Ranking?type=cpu" class="<%= "cpu".equals(currentType) ? "active" : "" %>">CPU総合</a>
	<a href="<%= ctx %>/Ranking?type=online" class="<%= "online".equals(currentType) ? "active" : "" %>">オンライン対戦</a>
	<a href="<%= ctx %>/Ranking?type=local" class="<%= "local".equals(currentType) ? "active" : "" %>">交互対戦</a>
</div>

			<%-- 2. 選択中のランキング見出し --%>
			<h2><%= esc(rankingTitle) %></h2>

			<%-- 3. ランキング一覧テーブル --%>
			<table class="rank-table">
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
					<% if (rankingList == null || rankingList.isEmpty()) { %>
						<tr>
							<td colspan="6">ランキングデータがありません</td>
						</tr>
					<% } else {
						for (Map<String, Object> u : rankingList) {
							String uid = String.valueOf(u.get("userId"));
							boolean isMe = (loginUserId != null && loginUserId.equals(uid));
					%>
						<tr <%= isMe ? "id=\"my-rank\" class=\"my-row\"" : "" %>>
							<td><%= u.get("rank") %> 位</td>
							<td><%= esc(String.valueOf(u.get("nickname"))) %>（<%= esc(uid) %>）</td>
							<td><%= u.get("wins") %> 勝</td>
							<td><%= u.get("loses") %> 敗</td>
							<td><%= u.get("gamesPlayed") %> 戦</td>
							<td><%= esc(String.valueOf(u.get("winRate"))) %> %</td>
						</tr>
					<% 	}
					   } %>
				</tbody>
			</table>

			<%-- 4. 画面遷移ボタン --%>
			<div class="rank-actions">
				<a href="<%= ctx %>/UserPage" class="dialog-action-btn">ユーザーページへ戻る</a>
			</div>
		</div>
	</div>
</body>
</html>