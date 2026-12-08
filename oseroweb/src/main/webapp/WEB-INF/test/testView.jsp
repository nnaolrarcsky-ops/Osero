<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Insert title here</title>
</head>
<body>
<%
	int[][] board = (int[][])request.getAttribute("testBoard"); 
%>

<%
	for(int i = 0; i < 8; i++){
		for(int j = 0; j < 8; j++){
%>
<form action="${pageContext.request.contextPath}/TestOseroServlet" method="post">
<input type="hidden" name="x" value="<%=i %>">
<input type="hidden" name="y" value="<%=j %>">
<input type="submit" value="<%=board[i][j] %>">
<%} %>
<br>
<%} %>
</form>
</body>
