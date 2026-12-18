package osero.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import osero.model.dao.UserDao;

@WebServlet("/Ranking")
public class RankingServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		List<Map<String, Object>> rankingList = new ArrayList<>();

		try {
			UserDao userDao = new UserDao();
			rankingList = userDao.getRankingList();
		} catch (SQLException e) {
			e.printStackTrace();
			request.setAttribute("errorMessage", "ランキングデータの取得に失敗しました。");
		}

		// JSP側で一覧表示するためのデータをリクエストにセット
		request.setAttribute("rankingList", rankingList);

		// ランキング画面へフォワード
		request.getRequestDispatcher("/WEB-INF/views/Ranking.jsp").forward(request, response);
		//ランキングの.jspがまだないため「～～」表記
	}
}