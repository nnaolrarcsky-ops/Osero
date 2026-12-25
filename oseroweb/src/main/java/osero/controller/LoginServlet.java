package osero.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import osero.model.dao.UserDao;

@WebServlet("/Login")
public class LoginServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");
		String userId = request.getParameter("userId");
		String password = request.getParameter("password");

		HttpSession session = request.getSession();

		try {
			UserDao userDao = new UserDao();
			// 1. UserDaoのloginCheckで認証
			if (userDao.loginCheck(userId, password)) {
				// 2. 認証成功ならgetUserInfoでニックネーム等の情報を取得
				Map<String, Object> userInfo = userDao.getUserInfo(userId);
				session.setAttribute("userId", userId);
				session.setAttribute("userInfo", userInfo);
				response.sendRedirect(request.getContextPath() + "/CPUOsero");
			} else {
				// 認証失敗時
				session.setAttribute("errorMessage", "IDまたはパスワードが違います");
				response.sendRedirect(request.getContextPath() + "/CPUOsero");
			}
		} catch (SQLException e) {
			e.printStackTrace();
			session.setAttribute("errorMessage", "データベースエラーが発生しました");
			response.sendRedirect(request.getContextPath() + "/CPUOsero");
		}
	}
}