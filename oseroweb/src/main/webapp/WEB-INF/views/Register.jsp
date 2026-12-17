<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%!
	private static String esc(String v) {
		if (v == null) return "";
		return v.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
	}
%>
<%
	// LoginServlet が登録失敗時にセットするメッセージ
	String errorMessage = (String) request.getAttribute("errorMessage");
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>新規登録</title>
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/osero.css">
</head>
<body>
	<%-- SCR-02：新規登録画面（SCR-01-1 の「新規登録はこちら」から遷移） --%>
	<div class="page">
		<jsp:include page="/WEB-INF/views/common/PageHeader.jsp">
			<jsp:param name="title" value="新　規　登　録" />
		</jsp:include>

		<div class="page-body">
			<% if (errorMessage != null) { %>
				<p class="error-text"><%= esc(errorMessage) %></p>
			<% } %>

			<%-- 既存の LoginServlet の action=register をそのまま利用 --%>
			<form action="${pageContext.request.contextPath}/Register" method="post">
				<input type="hidden" name="action" value="register">

				<div class="form-row">
					<label for="userId">ユーザーID：</label>
					<input type="text" id="userId" name="userId" required>
				</div>
				<div class="form-row">
					<label for="nickname">ニックネーム：</label>
					<input type="text" id="nickname" name="nickname" required>
				</div>
				<div class="form-row">
					<label for="password">パスワード：</label>
					<input type="password" id="password" name="password" required>
				</div>

				<div class="form-submit">
					<button type="submit" class="dialog-action-btn">登録完了</button>
				</div>
			</form>
		</div>
	</div>


</body>

</html>
