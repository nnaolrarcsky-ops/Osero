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

		//リクエストパラメータから表示する対戦形式を取得（"cpu" / "online" / "local"）
		String type = request.getParameter("type");
		if (type == null || (!type.equals("cpu") && !type.equals("online") && !type.equals("local"))) {
			//パラメータ未指定（ユーザーページからの初回アクセス時）や不正な値の場合は "cpu" を初期表示にする
			type = "cpu";
		}

		List<Map<String, Object>> rankingList = new ArrayList<>();

		try {
			UserDao userDao = new UserDao();
			// 指定された対戦形式（type）に応じたランキング一覧を取得
			// ※どの形式を選んでも、返却されるMapのキー名（rank, nickname, wins等）は共通
			rankingList = userDao.getRankingList(type);
		} catch (SQLException e) {
			e.printStackTrace();
			request.setAttribute("errorMessage", "ランキングデータの取得に失敗しました。");
		}

		// JSP側で一覧表示と、現在選択中のタブ判定に使うデータをセット
		request.setAttribute("rankingList", rankingList);// JSP側で一覧表示するためのデータ(ユーザーIDや勝利数など)
		request.setAttribute("currentType", type);// JSP側で「現在どのタブが選択されているか」を判定するための識別子

		// ランキング画面へフォワード
		request.getRequestDispatcher("/WEB-INF/views/Ranking.jsp").forward(request, response);
	}
}