<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Tester - PlayOsero(仮)</title>
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/osero.css">
</head>
<body>
	<%
	// 盤面取得（サーブレット未経由で直接開いた場合用の初期盤面）
	int[][] board = (int[][]) session.getAttribute("board");
	if (board == null) {
		board = new int[8][8];
		board[3][3] = -1; // 白
		board[3][4] = 1;  // 黒
		board[4][3] = 1;  // 黒
		board[4][4] = -1; // 白
	}

	Integer stoneObj = (Integer) request.getAttribute("stone");
	int stone = (stoneObj != null) ? stoneObj : 1;

	// 【テスト用】パス時のコメント表示（変数名：passLog）
	String passLog = "黒 の置ける場所がなかったため、パスしました";
	// String passLog = (String) request.getAttribute("passLog");

	// 【テスト用】置ける場所の強調表示
	boolean[][] putableArea = (boolean[][]) request.getAttribute("putableArea");
	if (putableArea == null) {
		putableArea = new boolean[8][8];
		// 初期配置（黒先手）で置ける4箇所をテスト用にONにする
		putableArea[2][3] = true;
		putableArea[3][2] = true;
		putableArea[4][5] = true;
		putableArea[5][4] = true;
	}
	%>

	<div class="wireframe-wrapper">
		<!-- 左側：8x8 盤面 ＋ ボードの下部（左：投了ボタン、右：白ボックスのパスコメント） -->
		<div class="left-column">
			<table class="board">
				<%
				for (int i = 0; i < 8; i++) {
				%>
				<tr>
					<%
					for (int j = 0; j < 8; j++) {
						boolean canPut = (board[i][j] == 0 && putableArea != null && putableArea[i][j]);
					%>
					<td>
						<form action="${pageContext.request.contextPath}/Osero"
							method="post" class="cell-form">
							<input type="hidden" name="x" value="<%=i%>">
							<input type="hidden" name="y" value="<%=j%>">
							<input type="hidden" name="turn" value="<%=stone%>">

							<button type="submit" class="cell-btn" <%= (board[i][j] != 0) ? "disabled" : "" %>>
								<%
								if (board[i][j] == 1) {
								%>
									<span class="stone black"></span>
								<%
								} else if (board[i][j] == -1) {
								%>
									<span class="stone white"></span>
								<%
								} else if (canPut) {
								%>
									<!-- 置ける場所：黄色系の半透明角丸四角 ＋ 中央に手番色のポッチ -->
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

			<!-- ボード下部：左に投了ボタン（ダミー）、右に白ボックスのパスコメント -->
			<div class="bottom-bar">
				<button type="button" class="resign-btn">投了 する</button>

				<div class="pass-message-area">
					<% if (passLog != null && !passLog.isEmpty()) { %>
						<div class="pass-box"><%= passLog %></div>
					<% } %>
				</div>
			</div>
		</div>

		<!-- 右側：右上（濃い青系ボックスの手番表示） -->
		<div class="right-column">
			<div class="turn-display">
				<span class="turn-color"><%= (stone == 1) ? "黒" : "白" %></span> の手番です
			</div>
		</div>
	</div>

</body>
</html>
