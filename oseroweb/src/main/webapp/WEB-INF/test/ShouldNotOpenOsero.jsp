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
	//int[][] board = (int[][]) session.getAttribute("board");
	int[][] board = (int[][]) request.getAttribute("board");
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
				<form action="${pageContext.request.contextPath}/SNOsero"
					method="post" class="cell-form">
					<input type="hidden" name="x" value="<%=i%>">
					<input type="hidden" name="y" value="<%=j%>"> 
					<input type="hidden" name="turn" value="${stone }">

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
