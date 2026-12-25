<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta http-equiv="refresh" content="3;URL=${pageContext.request.contextPath }/WaitingMatch">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>マッチング中</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/osero.css?v=2.0">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/mobile.css?v=1.0">
</head>
<body>
<div class="page">
<div class="page-header">
	<h3>マッチング中</h3>
</div>
<div class="page-body">
<p>合言葉: ${gameId }</p>
<br>
<p>${log }</p>
<br>
<div class="form-submit">
<button onclick="location.href='${pageContext.request.contextPath}/CreateRoom'" >マッチング中断</button>
</div>
</div>
</div>


</body>
</html>