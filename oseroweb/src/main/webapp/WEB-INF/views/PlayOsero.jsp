<!-- サーブレットから受け取った盤面や手番のデータをもとに
オセロの画面をHTMLで組み立て、プレイヤーの操作
をサーブレットへ送り返す「View（表示担当）」のJSP -->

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
<!-- サーブレットから渡されたデータを表示 -->
	<%
	int[][] board = (int[][]) session.getAttribute("board");
	%>

	<p>
		現在のターン: <strong>${stone == 1 ? "黒" : "白"}</strong>
	</p>

	<table class="board">
		<%
		for (int i = 0; i < 8; i++) {
		%>
		<tr>
			<%
			for (int j = 0; j < 8; j++) {
			%>
			<td>
				<form action="${pageContext.request.contextPath}/Osero"
					method="post" class="cell-form">
					<input type="hidden" name="x" value="<%=i%>"> <input
						type="hidden" name="y" value="<%=j%>"> <input
						type="hidden" name="turn" value="${stone }">

					<button type="submit" class="cell-btn"
						<%=(board[i][j] != 0) ? "disabled" : ""%>>
						<%
						if (board[i][j] == 1) {
						%>
						<span class="stone black"></span>
						<%
						} else if (board[i][j] == -1) {
						%>
						<span class="stone white"></span>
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

</body>
</html>
