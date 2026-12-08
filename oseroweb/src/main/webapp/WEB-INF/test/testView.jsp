<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>OseroWeb(仮)</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/osero.css">
</head>
<body>
<%
	int[][] board = (int[][])session.getAttribute("board"); 
	//request.setAttribute("testBoard", board);
%>

<%
	for(int i = 0; i < 8; i++){
		for(int j = 0; j < 8; j++){
%>
<table>
<form action="${pageContext.request.contextPath}/TestOseroServlet" method="post" style="display: inline">
<input type="hidden" name="x" value="<%=i %>">
<input type="hidden" name="y" value="<%=j %>">
<input type="hidden" name="turn" value="${stone }">
<input type="submit" value="<%=board[i][j] %>">
<!-- classにif文を挿入してCSSで盤面変化を表すか、valueにif文を挿入し、img srcで直接盤面画像を変更させるパターンを試す -->
</form>
</table>
<%} %>
<br>
<%} %>

</body>
