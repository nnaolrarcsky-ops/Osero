<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<div class="page-header">
	<a class="back-btn" href="${pageContext.request.contextPath}/CPUOsero">トップに戻る</a>
	<%= request.getParameter("title") != null ? request.getParameter("title").replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;") : "" %>
	<% if ("true".equals(request.getParameter("showLogout"))) { %>
		<form action="${pageContext.request.contextPath}/Logout" method="post" class="header-logout">
			<button type="submit" class="small-btn">ログアウト</button>
		</form>
	<% } %>
</div>
