<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Insert title here</title>
</head>
<body>
${log }<br>
<form action="${pageContext.request.contextPath }/CreateRoom" method="POST">
<input type="submit" value="部屋を作成">
</form>
<form action="${pageContext.request.contextPath }/JoinRoom" method="post">
<input type="number" name="number" placeholder="合言葉をを入力" step="1" min="0", max="2147483647" required="required">
<input type="submit" value="部屋に参加">
</form>
</body>
</html>