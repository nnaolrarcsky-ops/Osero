package osero.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import osero.model.CuiOsero;
import osero.model.Mtest.testdao.BoardHistory;
import osero.model.Mtest.testdao.TestMoveDAO;
import osero.model.Mtest.testdto.GameLogTest;
import osero.model.Mtest.testdto.MoveLogTest;

/**
 * Servlet implementation class GameReplay
 */
@WebServlet("/GameReplay")
public class GameReplay extends HttpServlet {
	private static final long serialVersionUID = 1L;

	/**
	 * @see HttpServlet#HttpServlet()
	 */
	public GameReplay() {
		super();
		// TODO Auto-generated constructor stub
	}

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse
	 *      response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");
		HttpSession session = request.getSession(); // とりあえず使うかもしれないからセッション

		//List<String> resultList = new ArrayList<String>();
		// 8*8のボードの設置（int型の8個入りの箱を8セット用意する）
		// 初期値は0(=空)
		int[][] Board = new int[8][8];
		// 再生でも次置ける場所が見たい場合は配置 boolean[][] area = new boolean[8][8]; // リバースチェックエリアの生成
		// CUIを実装する。CUI内のメソッドを実行するにはcui.を付ける
		CuiOsero cui = new CuiOsero(Board);

		// 初期配置（中央の4石を箱を指定していれる。）
		Board[3][3] = -1; // 白
		Board[3][4] = 1; // 黒
		Board[4][3] = 1; // 黒
		Board[4][4] = -1; // 白

		int stone = 0; // stone宣言

		// DAOから棋譜を取得
		TestMoveDAO dao = new TestMoveDAO();
		
		int gameId = 0;
		if(request.getParameter("gameId") == null || request.getParameter("gameId").isBlank() || request.getParameter("gameId").isEmpty()) {
			gameId = ((GameLogTest)session.getAttribute("game")).getGame_id();
			//何も指定がない場合、自動的に最新の棋譜を読み込む
		}else {
			gameId =
			Integer.parseInt(request.getParameter("gameId"));//JSPから送られてきたのものを仮でidと表記している
		}

		int moves = 0;
		if(request.getParameter("move") != null) {
			moves = Integer.parseInt(request.getParameter("move"));
		}
		List<MoveLogTest> result = dao.findId(gameId);
		
		BoardHistory bh = new BoardHistory();
		
		List<int[][]> boardHistory = new ArrayList<int[][]>();
		boardHistory.add(bh.addBoard(Board));

		// 1手目のユーザーIDを黒番として設定
		if (!result.isEmpty()) {// 追加
			String blackUser = result.getFirst().getUser_id();
			// 棋譜を1手ずつ再生
			for (MoveLogTest move : result) {

				int x = move.getX();
				int y = move.getY();

				// ユーザーIDから石の色を判定
				if (move.getUser_id().equals(blackUser)) {
					stone = 1; // 黒
				} else {
					stone = -1; // 白
				}

				// 石を置く
				cui.put(x, y, stone);

				// 石をひっくり返す
				cui.reverse(x, y, stone);
				
				// 1手進むごとに盤面を履歴に保存
				boardHistory.add(bh.addBoard(Board));
			}
		}// ここにelse文、指定されたidのリプレイはありませんのlogを作成する
		
		// セッションに盤面を保存
		session.setAttribute("board", boardHistory.get(moves));
		session.setAttribute("boardHistory", boardHistory);
		request.setAttribute("nextMove", moves++);

		// JSPにフォワード
		request.getRequestDispatcher("WEB-INF/views/GameReplay.jsp").forward(request, response);
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		// TODO Auto-generated method stub
		doGet(request, response);
	}
}

