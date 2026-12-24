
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
	}%>
<%
// UserPageServlet が userInfo（userId / nickname / gamesPlayed / wins / loses）をセット済み
Map<String, Object> userInfo = (Map<String, Object>) request.getAttribute("userInfo");
String errorMessage = (String) request.getAttribute("errorMessage");

// 棋譜一覧（要サーブレット側対応）: 各要素は Map で
//   gameId : 対局ID / playedAt : 対戦日時（文字列）/ result : 勝敗（"勝ち" or "負け" など表示用文字列）
List<Map<String, Object>> kifuList = (List<Map<String, Object>>) request.getAttribute("kifuList");

int played = 0, wins = 0, loses = 0;
String userId = "", nickname = "";
if (userInfo != null) {
	played = num(userInfo.get("games_played"));//"gamesPlayed"
	wins = num(userInfo.get("wins"));
	loses = num(userInfo.get("loses"));
	userId = String.valueOf(userInfo.get("userId"));
	nickname = String.valueOf(userInfo.get("nickname"));
}
String winRate = (played > 0) ? String.format("%.1f %%", wins * 100.0 / played) : "-";

// 自身の順位を取得（request属性 "myRank" または userInfo内の "rank" から取得）
Object rankObj = request.getAttribute("myRank");
if (rankObj == null && userInfo != null)
	rankObj = userInfo.get("rank");
String myRankText = (rankObj != null) ? rankObj + " 位" : "-";
%>


<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>情報確認</title>
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/osero.css">
</head>
<body>
	<%-- SCR-03：情報確認画面 --%>
	<div class="page">
		<jsp:include page="/WEB-INF/views/common/PageHeader.jsp">
			<jsp:param name="title" value="情　報　確　認" />
			<jsp:param name="showLogout" value="true" />
		</jsp:include>


		<div class="page-body">
			<%
			if (errorMessage != null) {
			%>
			<p class="error-text"><%=esc(errorMessage)%></p>
			<%
			}
			%>

			<div class="info-layout">
				<%-- 左：登録情報と戦績 --%>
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

						<%-- パスワードは表示しない（秘匿） --%>
						<div class="item">
							<dt>パスワード：</dt>
							<dd>●●●●●●（秘匿）</dd>
						</div>
						<div class="item">
							<dt>総対戦数：</dt>
							<dd><%=played%>
								戦
							</dd>
						</div>
						<div class="item">
							<dt>勝利数：</dt>
							<dd><%=wins%>
								勝
							</dd>
						</div>
						<div class="item">
							<dt>敗北数：</dt>
							<dd><%=loses%>
								敗
							</dd>
						</div>
						<div class="item">
							<dt>勝 率：</dt>
							<dd><%=winRate%></dd>
						</div>
						<div class="item">
							<dt>現在の順位：</dt>
							<dd>
								<strong><%=esc(myRankText)%></strong>
							</dd>
						</div>
					</dl>

				</div>

				<%-- 右：棋譜記録（選んで「棋譜を確認する」で SCR-04 へ） --%>
				<div class="records">
					<form action="${pageContext.request.contextPath}/GameReplayView"
						method="get">
						<div class="record-scroll">
							<table class="record-table">
								<thead>
									<tr>
										<th>ID</th>
										<th>対戦の日時</th>
										<th>勝敗</th>
										<th></th>
									</tr>
								</thead>
								<tbody>
									<%
									if (kifuList == null || kifuList.isEmpty()) {
									%>
									<tr>
										<td colspan="4" class="none">棋譜記録はまだありません</td>
									</tr>
									<%
									} else {
									for (Map<String, Object> k : kifuList) {
										String gid = String.valueOf(k.get("gameId"));
									%>
									<tr>
										<td><%=esc(gid)%></td>
										<td><%=esc(String.valueOf(k.get("playedAt")))%></td>
										<td><%=esc(String.valueOf(k.get("result")))%></td>
										<td><label class="pick"> <input type="radio"
												name="gameId" value="<%=esc(gid)%>" required> <span>選択</span>
										</label></td>
									</tr>
									<%
									}
									}
									%>
								</tbody>
							</table>
						</div>

						<div class="records-actions">
							<a href="${pageContext.request.contextPath}/Ranking#my-rank" class="dialog-action-btn btn-rank-jump">ランキングで自分の位置を見る</a>
							<button type="submit" class="dialog-action-btn">棋譜を確認する</button>
						</div>

					</form>
				</div>
			</div>
		</div>
	</div>

	<script>
		// 選択中の行を黄色で強調
		document.querySelectorAll('.pick input').forEach(
				function(r) {
					r.addEventListener('change', function() {
						document.querySelectorAll('.record-table tr.selected')
								.forEach(function(t) {
									t.classList.remove('selected');
								});
						r.closest('tr').classList.add('selected');
					});
				});
	</script>
</body>
</html>
