<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%-- SCR-02/03/04 共通ヘッダ：左に SCR-01（対局画面 /Osero）へ戻るボタン、中央にタイトル
     使い方: <jsp:include page="/WEB-INF/views/common/PageHeader.jsp"><jsp:param name="title" value="情　報　確　認" /></jsp:include> --%>
<div class="page-header">
	<a class="back-btn" href="${pageContext.request.contextPath}/Osero">トップに戻る</a>
	<%= request.getParameter("title") != null ? request.getParameter("title").replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;") : "" %>
</div>
