package osero.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import osero.model.dao.GameDao;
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
		String userId = (String) session.getAttribute("userId");

		// 未ログインならオセロ画面へ戻す
		if (userId == null) {
			response.sendRedirect(request.getContextPath() + "/CPUOsero");
			return;
		}

		try {
			UserDao userDao = new UserDao();
			// DBから最新の戦績を取得してリクエストとセッションにセットする
			Map<String, Object> userInfo = userDao.getUserInfo(userId);
			request.setAttribute("userInfo", userInfo);
			session.setAttribute("userInfo", userInfo);
			GameDao gameDao = new GameDao();
			List<Map<String, Object>> kifuList = gameDao.getKifuList(userId);
			request.setAttribute("kifuList", kifuList);
			
		} catch (SQLException e) {
			e.printStackTrace();
			request.setAttribute("errorMessage", "ユーザー情報の取得に失敗しました");
		}

		// ユーザー情報確認画面のJSPへフォワード
		request.getRequestDispatcher("/WEB-INF/views/UserPage.jsp").forward(request, response);//確認用テストに変更した
	}
}