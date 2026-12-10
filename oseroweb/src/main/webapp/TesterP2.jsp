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
	// 【テスト用】初期配置から黒が(2,3)に1手置いた後の盤面を作成
	int[][] board = new int[8][8];
	board[2][3] = 1;  // ★1手前に黒が置いた石（強調表示の対象）
	board[3][3] = 1;  // 黒にひっくり返った石（強調しない）
	board[3][4] = 1;  // 初期黒
	board[4][3] = 1;  // 初期黒
	board[4][4] = -1; // 初期白

	// 1手進んだため現在は「白(-1)」の手番
	int stone = -1;

	// 【テスト用】1つ前の相手の手番で置かれた石の座標
	Integer lastX = 2;
	Integer lastY = 3;

	// 【テスト用】パス時のコメント表示（変数名：passLog）
	String passLog = "黒 の置ける場所がなかったため、パスしました";

	// 【テスト用】白の手番で置ける場所（3箇所）
	boolean[][] putableArea = new boolean[8][8];
	putableArea[2][2] = true;
	putableArea[2][4] = true;
	putableArea[4][2] = true;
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
						boolean isLastPlaced = (lastX != null && lastY != null && lastX == i && lastY == j);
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
									<span class="stone black <%= isLastPlaced ? "last-placed" : "" %>"></span>
								<%
								} else if (board[i][j] == -1) {
								%>
									<span class="stone white <%= isLastPlaced ? "last-placed" : "" %>"></span>
								<%
								} else if (canPut) {
								%>
									<!-- 置ける場所：黄色系の半透明角丸四角 ＋ 中央に手番色（白）のポッチ -->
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
