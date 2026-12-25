package osero.controller;

import java.sql.SQLException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import osero.model.CuiOsero;
import osero.model.ai.OseroAI;
import osero.model.dao.TestMoveDAO;
import osero.model.dto.GameLogTest;

public class CpuExecute {

	public int[][] cpuExecute(int[][] board, int stone, HttpServletRequest request, int moves, int cpu) {

		OseroAI AI = new OseroAI();

		int[] cpulvl = { 1, 0, 0 };// (depth>=1数字を上げると読み込み時間が長くなる推奨奇数&5まで, 1>=flvl>=0, 2>=wlvl>=0)
		switch (cpu) {
		case 1:
			cpulvl = new int[] { 1, 0, 0 };// 最弱 0は交互対戦用に使用する為使用禁止
			break;
		case 2:
			cpulvl = new int[] { 1, 1, 0 };
			break;
		case 3:
			cpulvl = new int[] { 1, 2, 2 };
			break;
		case 4:
			cpulvl = new int[] { 3, 0, 1 };
			break;
		case 5:
			cpulvl = new int[] { 3, 0, 2 };
			break;
		case 6:
			cpulvl = new int[] { 3, 1, 1 };
			break;
		case 7:
			cpulvl = new int[] { 3, 1, 2 };
			break;
		case 8:
			cpulvl = new int[] { 5, 0, 1 };
			break;
		case 9:
			cpulvl = new int[] { 5, 1, 1 };
			break;
		case 10:
			cpulvl = new int[] { 5, 1, 2 };
			break;
		case 11:
			cpulvl = new int[] { 7, 1, 2 };
			break;
		case 12:
			cpulvl = new int[] { 9, 1, 2 };
			break;
		default:
			cpulvl = new int[] { 1, 0, 0 };
			break;

		}

		int[] move = AI.selectBestMove(board, stone, cpulvl[0], cpulvl[1], cpulvl[2]);

		// AIが石を置く
		CuiOsero cui = new CuiOsero(board);

		cui.put(move[0], move[1], stone);
		cui.reverse(move[0], move[1], stone);
		request.setAttribute("cpuLastX", move[0]);
		request.setAttribute("cpuLastY", move[1]);

		try {
			TestMoveDAO moveDao = new TestMoveDAO();

			HttpSession session = request.getSession();

			// Integer gameIdObj = (Integer) session.getAttribute("gameId");
			GameLogTest glt = (GameLogTest) session.getAttribute("game");
			// int gameId = (gameIdObj != null) ? gameIdObj : 1;
			// int userId = 1;

			moveDao.addMove((stone == 1 ? glt.getUser1_id() : glt.getUser2_id()), glt.getGame_id(), moves, move[0],
					move[1]);
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return board;
	}
}
