<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>オンライン対戦準備</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/osero.css?v=2.0">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/mobile.css?v=1.0">
</head>
<body>
${log }<br>
<div class="page">
<div class="page-header">
	<a class="back-btn" href="${pageContext.request.contextPath}/CPUOsero">トップに戻る</a>
	<h3>オンライン対戦</h3>
	<% if ("true".equals(request.getParameter("showLogout"))) { %>
		<form action="${pageContext.request.contextPath}/Logout" method="post" class="header-logout">
			<button type="submit" class="small-btn">ログアウト</button>
		</form>
	<% } %>
</div>
<div class="page-body">
<form action="${pageContext.request.contextPath }/CreateRoom" method="POST">
<div class="form-row">
<label for="userId">プライベート対戦</label>
</div>
<div class="form-submit">
<input type="submit" value="部屋を作成" class="dialog-action-btn">
</div>
</form>
<br>
<form action="${pageContext.request.contextPath }/JoinRoom" method="post">
<div class="form-row">
<label for="userId">合言葉は以下で入力</label>
<input type="number" name="number" placeholder="合言葉をを入力" step="1" min="0", max="2147483647" required="required" ><br>
</div>
<div class="form-submit">
<input type="submit" value="部屋に参加" class="dialog-action-btn">
</div>
</form>
<form action="${pageContext.request.contextPath }/RandomMatch" method="post">
<div class="form-row">
<label for="userId">ランダム対戦を行う</label>
</div>
<div class="form-submit">
<input type="submit" value="ランダムマッチ" class="dialog-action-btn">
</div>
</form>
<br>
</div>
</div>
</body>
</html>