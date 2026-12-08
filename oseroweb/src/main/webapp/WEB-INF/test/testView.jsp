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
<form action="${pageContext.request.contextPath}/TestOseroServlet" method="post">
<input type="hidden" name="x" value="<%=0 %>">
<input type="hidden" name="y" value="<%=0 %>">
<input type="submit" value="<%=board[0][0] %>">
</form>
</body>
</html>