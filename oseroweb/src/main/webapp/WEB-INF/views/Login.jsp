<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.Map" %>
<%
    Map<String, Object> userInfo = (Map<String, Object>) request.getAttribute("userInfo");
    String errorMessage = (String) request.getAttribute("errorMessage");
    String sessionUserId = (String) session.getAttribute("userId");
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>ログイン・ユーザーページ統合テスト</title>
</head>
<body>
    <h1>ログイン・ユーザー情報 動作確認ページ</h1>
    <!--CSS周りの参考になるようにそのままコミット(本来は動作確認用テストJSP)-->

    <% if (errorMessage != null) { %>
        <p style="color: red; font-weight: bold;"><%= errorMessage %></p>
    <% } %>

    <!-- ========================================== -->
    <!-- ① UserPage（ユーザー情報確認）の表示エリア -->
    <!-- ========================================== -->
    <div style="border: 2px solid #333; padding: 15px; margin-bottom: 20px; background-color: #f9f9f9;">
        <h2>【現在表示中のユーザー情報（UserPage機能）】</h2>
        <p>セッション内のログインID：<strong><%= (sessionUserId != null) ? sessionUserId : "未ログイン" %></strong></p>

        <% if (userInfo != null && !userInfo.isEmpty()) { %>
            <ul>
                <li>ユーザーID：<%= userInfo.get("userId") %></li>
                <li>ニックネーム：<%= userInfo.get("nickname") %></li>
                <li>総対戦数：<%= userInfo.get("gamesPlayed") %> 戦</li>
                <li>勝利数：<%= userInfo.get("wins") %> 勝</li>
                <li>敗北数：<%= userInfo.get("loses") %> 敗</li>
            </ul>
        <% } else { %>
            <p>※DBに該当ユーザーのデータがまだありません（下のフォームから新規登録してください）。</p>
        <% } %>
    </div>

    <!-- ========================================== -->
    <!-- ② Login（ログイン・新規登録）の操作エリア  -->
    <!-- ========================================== -->
    <div style="display: flex; gap: 40px;">
        <!-- ログインフォーム -->
        <div style="border: 1px solid #ccc; padding: 15px;">
            <h2>ログイン</h2>
            <form action="<%= request.getContextPath() %>/Login" method="post">
                <input type="hidden" name="action" value="login">
                <p>ユーザーID：<br><input type="text" name="userId" required></p>
                <p>パスワード：<br><input type="password" name="password" required></p>
                <button type="submit">ログインする</button>
            </form>
        </div>

        <!-- 新規登録フォーム -->
        <div style="border: 1px solid #ccc; padding: 15px;">
            <h2>新規ユーザー登録</h2>
            <form action="<%= request.getContextPath() %>/Login" method="post">
                <input type="hidden" name="action" value="register">
                <p>ユーザーID：<br><input type="text" name="userId" required></p>
                <p>ニックネーム：<br><input type="text" name="nickname" required></p>
                <p>パスワード：<br><input type="password" name="password" required></p>
                <button type="submit">登録して情報を表示</button>
            </form>
        </div>
    </div>

    <hr>
    <p><a href="<%= request.getContextPath() %>/Osero">▶ オセロ対局画面へ移動</a></p>


</body>
</html>