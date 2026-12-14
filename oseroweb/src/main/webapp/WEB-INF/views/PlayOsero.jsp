<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>PlayOsero(仮)</title>
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/osero.css">
</head>
<body>
<script>
    // 現在の履歴を追加
    history.pushState(null, null, location.href);

    // 戻る操作を検知
    window.addEventListener('popstate', function () {

        // 現在の画面にとどまる
        history.pushState(null, null, location.href);

    });
</script>
	<%
	// サーブレットから渡されたデータを取得
	int[][] board = (int[][]) session.getAttribute("board");

	Integer stoneObj = (Integer) request.getAttribute("stone");
	int stone = (stoneObj != null) ? stoneObj : 1;
	
	Integer passObj = (Integer) request.getAttribute("pass");
	int pass = (passObj != null) ? passObj : 0;


	// パス時のコメント（変数名：passLog）
	String passLog = (String) request.getAttribute("passLog");

	// 置ける場所の判定配列
	boolean[][] putableArea = (boolean[][]) request.getAttribute("putableArea");

	// 1つ前の相手の手番で置かれた石の座標（強調表示用）
	Integer lastX = (Integer) request.getAttribute("lastX");
	Integer lastY = (Integer) request.getAttribute("lastY");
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
						// putableArea が渡されていればその判定に従い、未実装(null)なら空きマスすべてを操作可能にする
						boolean canPut = (board[i][j] == 0) && (putableArea == null || putableArea[i][j]);
						boolean showHint = (board[i][j] == 0 && putableArea != null && putableArea[i][j]);
						boolean isLastPlaced = (lastX != null && lastY != null && lastX == i && lastY == j);
					%>
					<td>
						<form action="${pageContext.request.contextPath}/Osero"
							method="post" class="cell-form">
							<input type="hidden" name="x" value="<%=i%>">
							<input type="hidden" name="y" value="<%=j%>">
							<input type="hidden" name="turn" value="<%=stone%>">
							<input type="hidden" name="pass" value="<%=pass%>">

							<button type="submit" class="cell-btn" <%= (!canPut) ? "disabled" : "" %>>
								<%
								if (board[i][j] == 1) {
								%>
									<span class="stone black <%= isLastPlaced ? "last-placed" : "" %>"></span>
								<%
								} else if (board[i][j] == -1) {
								%>
									<span class="stone white <%= isLastPlaced ? "last-placed" : "" %>"></span>
								<%
								} else if (showHint) {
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

			<!-- ボード下部：左に投了ボタン、右に白ボックスのパスコメント -->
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
