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
	<%
	// サーブレットから渡されたデータを取得
	int[][] board = (int[][]) session.getAttribute("board");

/* 	Integer stoneObj = (Integer) request.getAttribute("stone");
	int stone = (stoneObj != null) ? stoneObj : 1; */
	
	int stone = (int)request.getAttribute("stone");

	// パス時のコメント（変数名：passLog）
	String passLog = (String) request.getAttribute("passLog");

	// 置ける場所の判定配列
	boolean[][] putableArea = (boolean[][]) request.getAttribute("putableArea");

	// 1つ前の相手の手番で置かれた石の座標（強調表示用）
	Integer lastX = (Integer) request.getAttribute("lastX");
	Integer lastY = (Integer) request.getAttribute("lastY");
	
	//終了判定文字列を取得
	String result =(String) request.getAttribute("result");
	%>
	
		<!--  終了判定のダイアログ -->
	<dialog id="mydialog">
		<h2>ゲーム終了</h2>
		<h3><%=result %></h3>
		<button onclick="location.href='${pageContext.request.contextPath }/OseroToTester3'">再戦する</button>
	</dialog>
	<script type="text/javascript" defer="defer">
	window.addEventListener("DOMContentLoaded", () => {
		const dialog = document.getElementById("mydialog");
		const result = "${result }";
		if(result !== ""){
			dialog.showModal();
		}
	});
	</script>
	
	<div class="wireframe-wrapper">
		
		<!-- 左側：8x8 盤面 ＋ ボードの下部（左：投了ボタン、右：白ボックスのパスコメント） -->
		<div class="left-column">
								
			<table class="board">
				<%
				for (int j = 0; j < 8; j++) {
				%>
				<tr>
					<%
					for (int i = 0; i < 8; i++) {
						// putableArea が渡されていればその判定に従い、未実装(null)なら空きマスすべてを操作可能にする
						boolean canPut = (board[i][j] == 0) && (putableArea == null || putableArea[i][j]);
						boolean showHint = (board[i][j] == 0 && putableArea != null && putableArea[i][j]);
						boolean isLastPlaced = (lastX != null && lastY != null && lastX == i && lastY == j);
					%>
					<td>
						<form action="${pageContext.request.contextPath}/OseroToTester3"
							method="post" class="cell-form">
							<input type="hidden" name="x" value="<%=i%>">
							<input type="hidden" name="y" value="<%=j%>">
							<input type="hidden" name="turn" value="${stone }">
							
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
				<form action="${pageContext.request.contextPath}/OseroToTester3" method="POST">
				<input type="hidden" name="surrender" value="surrender">
				<input type="hidden" name="turn" value="${stone }">
				<button type="submit" class="resign-btn">投了 する</button>
				</form>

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
