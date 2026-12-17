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

import osero.model.CuiOsero;
import osero.model.dao.MoveDao;
import osero.model.dao.UserDao;

@WebServlet("/GameReplayView")
public class GameReplayServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		HttpSession session = request.getSession();

		// 1. gameId を取得
		String gameIdStr = request.getParameter("gameId");
		if (gameIdStr == null || gameIdStr.isEmpty()) {
			response.sendRedirect(request.getContextPath() + "/UserPage");
			return;
		}
		int gameId = Integer.parseInt(gameIdStr);

		// 2. 表示したい手数（move）を取得（指定なし・初回遷移時は 0手目＝初期配置）
		int targetMove = 0;
		String moveStr = request.getParameter("move");
		if (moveStr != null && !moveStr.isEmpty()) {
			try {
				targetMove = Integer.parseInt(moveStr);
			} catch (NumberFormatException e) {
				targetMove = 0;
			}
		}

		try {
			MoveDao moveDao = new MoveDao();
			List<int[]> moves = moveDao.getMoves(gameId);

			// 3. 初期盤面（0手目）から全手数分の履歴・手番・座標・ログを復元する
			List<int[][]> boardHistory = new ArrayList<>();
			List<Integer> turnHistory = new ArrayList<>();
			List<int[]> lastPosHistory = new ArrayList<>();
			List<String> logHistory = new ArrayList<>();

			// 0手目（初期配置）
			int[][] currentBoard = new int[8][8];
			currentBoard[3][3] = -1;
			currentBoard[3][4] = 1;
			currentBoard[4][3] = 1;
			currentBoard[4][4] = -1;

			int stone = 1; // 黒が先手
			boardHistory.add(copyBoard(currentBoard));
			turnHistory.add(stone);
			lastPosHistory.add(null);
			logHistory.add("");

			StringBuilder cumulativeLog = new StringBuilder();
			CuiOsero cui = new CuiOsero(currentBoard);

			for (int i = 0; i < moves.size(); i++) {
				// もし現在の手番（stone）がどこにも置けない状態なら自動でパスして相手番へ
				if (cui.checkPass(stone)) {
					String passedColor = (stone == 1) ? "黒" : "白";
					cumulativeLog.append(passedColor).append(" がパスしました\n");
					stone *= -1;
				}

				int x = moves.get(i)[0];
				int y = moves.get(i)[1];
				String colorName = (stone == 1) ? "黒" : "白";

				// 石を置いてひっくり返す
				cui.put(x, y, stone);
				cui.reverse(x, y, stone);

				cumulativeLog.append((i + 1)).append("手目: ")
						.append(colorName).append(" (").append(x).append(", ").append(y).append(")\n");

				// 次の手番へ交代（次の相手がパスになる場合も反映）
				stone *= -1;
				if (cui.checkPass(stone)) {
					int nextStone = stone * -1;
					if (!cui.checkPass(nextStone)) {
						String passedColor = (stone == 1) ? "黒" : "白";
						cumulativeLog.append(passedColor).append(" がパスしました\n");
						stone = nextStone;
					}
				}

				// この手番終了時点の状態を履歴に保存
				boardHistory.add(copyBoard(currentBoard));
				turnHistory.add(stone);
				lastPosHistory.add(new int[] { x, y });
				logHistory.add(cumulativeLog.toString());
			}

			// 4. 指定された手数（targetMove）を範囲内に収める
			int maxMove = boardHistory.size() - 1;
			if (targetMove < 0) targetMove = 0;
			if (targetMove > maxMove) targetMove = maxMove;

			// 5. GameReplay.jsp が期待する変数名でデータをセットする
			session.setAttribute("board", boardHistory.get(targetMove));
			session.setAttribute("boardHistory", boardHistory);

			// GameReplay.jsp 側で current = nextMove + 1 としているため targetMove - 1 を渡す
			request.setAttribute("nextMove", targetMove - 1);
			request.setAttribute("stone", turnHistory.get(targetMove));

			int[] lastPos = lastPosHistory.get(targetMove);
			if (lastPos != null) {
				request.setAttribute("lastX", lastPos[0]);
				request.setAttribute("lastY", lastPos[1]);
			}

			request.setAttribute("textArea", logHistory.get(targetMove));
			request.setAttribute("gameId", gameId);
			request.setAttribute("kifuInfo", "対局ID: " + gameId + "（全" + maxMove + "手）");

			// ログイン中のユーザー情報も右上の小窓用にセット
			String userId = (String) session.getAttribute("userId");
			if (userId != null) {
				UserDao userDao = new UserDao();
				Map<String, Object> userInfo = userDao.getUserInfo(userId);
				request.setAttribute("userInfo", userInfo);
			}

		} catch (SQLException e) {
			e.printStackTrace();
		}

		request.getRequestDispatcher("/WEB-INF/views/GameReplay.jsp").forward(request, response);
	}

	// 8x8盤面のディープコピー用ヘルパーメソッド
	private int[][] copyBoard(int[][] src) {
		int[][] dst = new int[8][8];
		for (int i = 0; i < 8; i++) {
			System.arraycopy(src[i], 0, dst[i], 0, 8);
		}
		return dst;
	}
}