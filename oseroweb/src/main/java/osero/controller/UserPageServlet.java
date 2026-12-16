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

/**
 * 登録したユーザー情報を確認するサーブレット（クラス図の「ユーザーページServlet」）
 */
@WebServlet("/UserPage")
public class UserPageServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		HttpSession session = request.getSession();

		// セッションからログイン中のUserID(String型)を取得（テスト時は未ログインなら仮の値を使用）
		String userId = (String) session.getAttribute("userId");
		if (userId == null || userId.isEmpty()) {
			userId = "test01"; // ※動作確認用にDBへ登録したUserIDに合わせて変更してください
		}

		UserDao userDao = new UserDao();

		try {
			// DAOユーザーにuserIdを渡して登録情報・戦績を取得
			Map<String, Object> userInfo = userDao.getUserInfo(userId);
			request.setAttribute("userInfo", userInfo);

		} catch (SQLException e) {
			e.printStackTrace();
			request.setAttribute("errorMessage", "ユーザー情報の取得に失敗しました。");
		}

		// ユーザー情報確認画面のJSPへフォワード
		request.getRequestDispatcher("/WEB-INF/views/Login.jsp").forward(request, response);//確認用テストに変更した
	}
}