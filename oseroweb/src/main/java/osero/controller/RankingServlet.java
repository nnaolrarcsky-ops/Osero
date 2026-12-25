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
import jakarta.servlet.http.HttpSession;

import osero.model.dao.UserDao;

@WebServlet("/Ranking")
public class RankingServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		//リクエストパラメータから表示する対戦形式を取得（"cpu" / "online" / "local"）
		String type = request.getParameter("type");
		if (type == null || !isValidType(type)) {
			// パラメータ未指定や不正な値の場合は "pc1"（または "cpu"）を初期表示にする
			type = "pc1";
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
		// 見出し表示用のタイトル文字列をセット（例：「CPU対戦（レベル1）ランキング」）
		request.setAttribute("rankingTitle", getTitleByType(type));
		// 自分の位置ハイライト（#my-rank）用にログイン中のユーザーIDをセット
		HttpSession session = request.getSession(false);
		if (session != null) {
			request.setAttribute("loginUserId", session.getAttribute("userId"));
			// ランキング画面へフォワード(テスト確認用jspへ接続。本実装はTestを消して)
			request.getRequestDispatcher("/WEB-INF/views/TestRanking.jsp").forward(request, response);
		}
	}

	// パラメータが "pc1"〜"pc12" / "cpu" / "online" / "local" のいずれかか判定
	private boolean isValidType(String type) {
		return type.matches("pc([1-9]|1[0-2])") || "cpu".equals(type) || "online".equals(type) || "local".equals(type);
	}

	// 選択された種別に応じた画面見出し文字列を返す
	private String getTitleByType(String type) {
		if (type.matches("pc([1-9]|1[0-2])")) {
			return "CPU対戦（レベル" + type.substring(2) + "）ランキング";
		} else if ("cpu".equals(type)) {
			return "CPU対戦（総合）ランキング";
		} else if ("online".equals(type)) {
			return "オンライン対戦ランキング";
		} else {
			return "交互対戦ランキング";
		}
	}
}