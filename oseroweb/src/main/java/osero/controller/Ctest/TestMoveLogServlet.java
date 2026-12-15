package osero.controller.Ctest;

import java.io.IOException;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import osero.model.CuiOsero;
import osero.model.Mtest.testdao.GameLog;
import osero.model.Mtest.testdao.TestGameDAO;
import osero.model.Mtest.testdao.TestMoveDAO;
import osero.model.Mtest.testdto.GameLogTest;

/**
 * Servlet implementation class TestMoveLogServlet
 */
@WebServlet("/TestMoveLog")
public class TestMoveLogServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public TestMoveLogServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

    	/**
    	 * 最初にリンクを開いたとき、または「再戦　する」を押したときに初期盤面の構築をする
    	 * (初期からセッションに入れておくべき初期データはここに追加していく)
    	 */
    	protected void doGet(HttpServletRequest request, HttpServletResponse response)
    			throws ServletException, IOException {

    		// 8*8のボードの設置（int型の8個入りの箱を8セット用意する）
    		// 初期値は0(=空)
    		int[][] Board = new int[8][8];
    		boolean[][] area = new boolean[8][8];

    		// CUIを実装する。CUI内のメソッドを実行するにはcui.を付ける
    		CuiOsero cui = new CuiOsero(Board);

    		// 初期配置（中央の4石を箱を指定していれる。）
    		Board[3][3] = -1; // 白
    		Board[3][4] = 1;  // 黒
    		Board[4][3] = 1;  // 黒
    		Board[4][4] = -1; // 白

    		// 黒が先手と設定(最初に置かれる石の値を1と設定） 初期手数1を設定
    		int stone = 1;
    		int pass = 0;
    		int moves = 1;

    		// [v0.4.0] 初期盤面における先手が置ける場所・置けない場所の処理
    		area = cui.checkPutableArea(stone);

    		// 手番の設定をリクエストに（画面変わるまで）保存（切り替わっても残るのはJSP側にある）
    		request.setAttribute("stone", stone);
    		request.setAttribute("pass", pass);
    		request.setAttribute("putableArea", area);
    		request.setAttribute("moves", moves);

    		// [v0.4.0〜v0.6.0] JSP表示用の初期データ（パス時のメッセージやゲーム終了のメッセージ）をリクエストに保存する
    		request.setAttribute("passLog", "");
    		request.setAttribute("result", "");

    		HttpSession session = request.getSession();

    		// 盤面の設定をセッションに（ブラウザを閉じるまで）保存
    		session.setAttribute("board", Board);
    		
    		// 1ゲームごとに新しい対局ID・gameIDを発行し,セッションに保存
    		try {
    			GameLog gameDAO = new TestGameDAO();
    			GameLogTest glt =  gameDAO.newGame(1, 2);
    			session.setAttribute("game", glt);
    		} catch (SQLException e) {
    			e.printStackTrace();
    			session.setAttribute("game", null);
    		}
    		
    		// JSPにフォワード
    		request.getRequestDispatcher("/TestMoveLog.jsp").forward(request, response);
    	}

    	/**
    	 * 盤面に石を追加していく（ひっくり返し・パス判定・勝敗判定）
    	 * （追加機能は後々ここに追加する）
    	 */
    	protected void doPost(HttpServletRequest request, HttpServletResponse response)
    			throws ServletException, IOException {
    		request.setCharacterEncoding("UTF-8");
    		HttpSession session = request.getSession();

    		// セッションに保存された盤面設定を取り出す
    		int[][] Board = (int[][]) session.getAttribute("board");
    		// セッション切れや直接POSTアクセスされた場合は初期画面（doGet）へ戻す
    		if (Board == null) {
    			response.sendRedirect(request.getContextPath() + "/Osero");
    			return;
    		}

    		// JSP側から手番の情報を受け取る
    		int stone = Integer.parseInt(request.getParameter("turn"));
    		int pass = Integer.parseInt(request.getParameter("pass"));
    		int moves = Integer.parseInt(request.getParameter("moves"));

    		// JSP側で置かれた石の座標を受け取る
    		int x = Integer.parseInt(request.getParameter("x"));
    		int y = Integer.parseInt(request.getParameter("y"));

    		CuiOsero cui = new CuiOsero(Board);
    		boolean[][] area = new boolean[8][8]; // リバースチェックエリアの生成
    		area = cui.checkPutableArea(stone);   // エリアを読み込んでおけるエリア判定する

    		// JSP表示用のメッセージ変数を初期化
    		String passLog = "";
    		String result = "";

    		// 指定されたマスが置ける場所（true）であれば石を置く処理を実行
    		if (area[x][y] == true) {

    			// 8*8のボード上に石を置く
    			cui.put(x, y, stone);
    			pass = 0; // 石を置けたので連続パスカウントをリセット

    			// [v0.3.0] タテ、ヨコ、ナナメで挟んだ石をひっくり返す処理
    			cui.reverse(x, y, stone);
    			
    			// DAOを呼び出し,1手分の座標をDBに保存する処理を追加
    			try {
    				TestMoveDAO mDao = new TestMoveDAO();

    				//Integer gameIdObj = (Integer) session.getAttribute("gameId");
    				GameLogTest glt = (GameLogTest)session.getAttribute("game");
    				//int gameId = (gameIdObj != null) ? gameIdObj : 1;
    				//int userId = 1;

    				mDao.addMove((stone == 1 ? glt.getUser1_id() : glt.getUser2_id()), glt.getGame_id(), moves, x, y);
    			} catch (SQLException e) {
    				e.printStackTrace();
    			}
    			moves++;
    			// [v0.8.0] 1つ前の手番で置かれた石の座標を保存（JSP側での赤枠強調表示用）
    			request.setAttribute("lastX", x);
    			request.setAttribute("lastY", y);

    			// 手番を相手に渡す
    			stone *= -1;

    		} else {
    			System.out.println("そこにはおけません"); // テスト用に配置
    		}

    		// [v0.4.0〜v0.6.0] パスの判定・処理（置けなければ手番を渡してメッセージ設定）
    		// 1周目で相手がパスになった場合、2周目で自分も置けるか（2回連続パスか）を確認する
    		for (int i = 0; i <= 1; i++) {
    			if (pass >= 1) {
    				// すでに1回パスしている状態で、次の手番も置けない場合（2回連続パス・または全マス埋まり）
    				if (cui.checkPass(stone) == true) {
    					// [v0.6.0] 盤面の黒石・白石をカウントして勝敗メッセージをセット
    					result = judgeWinner(Board);
    					passLog = ""; // ゲーム終了時はパス表示を消す
    					break;
    				}
    			} else {
    				// 通常状態で、次の手番がどこにも置けない場合（1回目のパス）
    				if (cui.checkPass(stone) == true) {
    					String passedColor = (stone == 1) ? "黒" : "白";
    					// 手番を相手に渡す
    					stone *= -1;
    					pass = 1;
    					// パス時のメッセージを設定（SCR-02仕様書準拠）
    					passLog = passedColor + " の置ける場所がなかったため、パスしました";
    				}
    			}
    		}

    		// [v0.4.0] 次の手番で置ける場所の判定
    		// ※ゲーム終了時（resultに文字が入った場合）は全マスfalseにして操作をロックする
    		if (result.isEmpty()) {
    			area = cui.checkPutableArea(stone);
    		} else {
    			area = new boolean[8][8];
    		}
    		// 手番の設定をリクエストに、盤面の設定をセッションに保存する
    		request.setAttribute("stone", stone);
    		session.setAttribute("board", Board);
    		request.setAttribute("putableArea", area);
    		request.setAttribute("pass", pass);
    		request.setAttribute("moves", moves);

    		// [v0.4.0〜v0.6.0] JSP表示用のデータ（パス時のメッセージやゲーム終了のメッセージ）をリクエストに保存する
    		request.setAttribute("passLog", passLog);
    		request.setAttribute("result", result);

    		// JSPにフォワードする
    		request.getRequestDispatcher("/TestMoveLog.jsp").forward(request, response);
    	}

    	/**
    	 * [v0.6.0] 盤面の黒石・白石をカウントして勝敗文字列を返すヘルパーメソッド（黒勝ち・白勝ち・引き分け）
    	 */
    	private String judgeWinner(int[][] board) {
    		int blackCount = 0;
    		int whiteCount = 0;

    		for (int i = 0; i < 8; i++) {
    			for (int j = 0; j < 8; j++) {
    				if (board[i][j] == 1) {
    					blackCount++;
    				} else if (board[i][j] == -1) {
    					whiteCount++;
    				}
    			}
    		}

    		if (blackCount > whiteCount) {
    			return "黒　の勝利です";
					
    		} else if (whiteCount > blackCount) {
    			return "白　の勝利です";
    		} else {
    			return "引き分けです";
    		}
    	}
    }
