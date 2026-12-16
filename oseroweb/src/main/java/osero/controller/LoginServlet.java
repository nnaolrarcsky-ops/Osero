package osero.controller;

import java.io.IOException;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import osero.model.dao.UserDao;

/**
 * ログインおよび新規ユーザー登録を制御するサーブレット（クラス図の「ログインServlet」）
 */
@WebServlet("/Login")
public class LoginServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	/**
	 * ログイン画面を最初に開いたときの表示処理
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		request.getRequestDispatcher("/WEB-INF/views/Login.jsp").forward(request, response);
	}

	/**
	 * フォーム送信時：「ログイン」または「新規登録」を実行する
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");

		String action = request.getParameter("action"); // "login" または "register"
		String userId = request.getParameter("userId");
		String password = request.getParameter("password");

		UserDao userDao = new UserDao();
		HttpSession session = request.getSession();

		try {
			if ("register".equals(action)) {
				// --- 新規ユーザー登録処理（クラス図の adduser() を呼び出し） ---
				String nickname = request.getParameter("nickname");

				if (userId == null || userId.isBlank() || password == null || password.isBlank() || nickname == null || nickname.isBlank()) {
					request.setAttribute("errorMessage", "すべての項目を入力してください。");
					request.getRequestDispatcher("/WEB-INF/views/Login.jsp").forward(request, response);
					return;
				}

				userDao.adduser(userId, password, nickname);

				// 登録完了後、そのままログイン状態にしてユーザーページへ移動
				session.setAttribute("userId", userId);
				response.sendRedirect(request.getContextPath() + "/UserPage");

			} else {
				// --- ログイン認証処理 ---
				boolean isSuccess = userDao.loginCheck(userId, password);

				if (isSuccess) {
					// セッションにUserIDを保存（UserPageServlet等で利用）
					session.setAttribute("userId", userId);
					response.sendRedirect(request.getContextPath() + "/UserPage");
				} else {
					request.setAttribute("errorMessage", "ユーザーIDまたはパスワードが間違っています。");
					request.getRequestDispatcher("/WEB-INF/views/Login.jsp").forward(request, response);
				}
			}

		} catch (SQLException e) {
			e.printStackTrace();
			request.setAttribute("errorMessage", "データベースエラーが発生しました（すでに使われているIDの可能性があります）。");
			request.getRequestDispatcher("/WEB-INF/views/Login.jsp").forward(request, response);
		}
	}
}