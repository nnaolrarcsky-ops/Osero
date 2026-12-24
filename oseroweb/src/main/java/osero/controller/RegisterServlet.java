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

@WebServlet("/Register")
public class RegisterServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	// 新規登録画面の表示
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		request.getRequestDispatcher("/WEB-INF/views/Register.jsp").forward(request, response);
	}

	// 新規登録の実行
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");
		String userId = request.getParameter("userId");
		String password = request.getParameter("password");
		String nickname = request.getParameter("nickname");

		try {
			UserDao userDao = new UserDao();
			// UserDaoのadduserを実行（ID重複時はSQLExceptionが発生する）
			userDao.adduser(userId, password, nickname);

			// 登録成功後、そのままログイン状態にしてオセロ画面へ移動
			Map<String, Object> userInfo = userDao.getUserInfo(userId);
			HttpSession session = request.getSession();
			session.setAttribute("userId", userId);
			session.setAttribute("userInfo", userInfo);
			response.sendRedirect(request.getContextPath() + "/CPUOsero");

		} catch (SQLException e) {
			e.printStackTrace();
			// 主キー重複（PostgreSQLエラーコード 23505）かそれ以外のDBエラーかを判別
			if ("23505".equals(e.getSQLState())) {//主キーの重複の判定
				request.setAttribute("errorMessage", "そのユーザーIDは既に使用されています");
			}else if("23514".equals(e.getSQLState())) {//UserIDに日本語が使われていないかの判定
				request.setAttribute("errorMessage", "UserIDには英数字のみを使用してください");
			} else {
				request.setAttribute("errorMessage", "登録中にデータベースエラーが発生しました");
			}
			request.getRequestDispatcher("/WEB-INF/views/Register.jsp").forward(request, response);
		}
	}
}
