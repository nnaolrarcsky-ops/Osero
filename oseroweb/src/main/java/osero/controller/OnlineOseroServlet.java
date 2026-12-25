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
import osero.model.dao.GameDao;
import osero.model.dao.MoveDao;
import osero.model.dao.TestGameDAO;
import osero.model.dao.TestMoveDAO;
import osero.model.dao.UserDao;
import osero.model.dto.GameLogTest;

/**
 * Servlet implementation class OnlineOseroServlet
 */
@WebServlet("/OnlineOsero")
public class OnlineOseroServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	//仮: クラス変数で勝敗データを管理
	public static String result = "";
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public OnlineOseroServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
    
    	/**
    	 * 最初にリンクを開いたとき、または「再戦 する」を押したときに初期盤面の構築をする (初期からセッションに入れておくべき初期データはここに追加していく)
    	 */
    	protected void doGet(HttpServletRequest request, HttpServletResponse response)
    			throws ServletException, IOException {
       	HttpSession session = request.getSession();
       	
		GameLogTest glt = (GameLogTest)session.getAttribute("game");
		//誤送信->indexへ
		if(glt == null) {
			request.getRequestDispatcher("index.jsp").forward(request, response);
			return;
		}
		
		//オンライン再戦処理
		if(request.getParameter("rematch") != null) {
			//自分が先手なら部屋を再作成
			if(glt.getUser1_id().equals((String)session.getAttribute("userId"))){
				request.getRequestDispatcher("/CreateRoom?rematch=true").forward(request, response);
				return;
				//後手なら参加待ち(JoinRoomのrematch=trueの処理へ移行)
			}else if(glt.getUser2_id().equals((String)session.getAttribute("userId"))) {
				request.getRequestDispatcher("/JoinRoom?rematch=true").forward(request, response);
				return;
			}
		}
    		/*
    		 * オンライン戦の処理:SendRedirectにパラメータを設定して盤面を読み込み続ける処理を行う
    		 */
		if(request.getParameter("waitingput") != null) {
			//初期案:無限リダイレクト
	    		if(request.getParameter("waitingput").equals("true")) {
	    			//セッションから盤面を呼び出し
	    			int[][] board = (int[][])session.getAttribute("board");
	    			int myStone = (int)session.getAttribute("myStone");
	    			int enemyStone = (int)session.getAttribute("enemyStone");
	    			int gameId = (int)session.getAttribute("gameId");
	    			glt = (GameLogTest)session.getAttribute("game");
	    			
	    			CuiOsero cui = new CuiOsero(board);
	    			try{
	    				MoveDao dao = new MoveDao();
	    				TestGameDAO gDao = new TestGameDAO();
	    				//自分が最後に配置した時の手番と全体の手番が異なるか
	    				while(true) {
	    					//盤面更新を無限ループで待機する
		    				if((int)session.getAttribute("moves") != (dao.getMoves(gameId).size())){
		    					//異なる場合、相手が配置している->棋譜を読み込み、盤面を更新する
		    					int[] moves = dao.getMoves((int)session.getAttribute("gameId")).getLast();
		    					cui.put(moves[0], moves[1], enemyStone);
		    					board = cui.reverse(moves[0], moves[1], (int)session.getAttribute("enemyStone"));
		    					session.setAttribute("board", board);
		    					
		    					//パス判定
		    					if(cui.checkPass(myStone)) {
		    						int pass = (int)session.getAttribute("pass");
		    						pass++;
		    						session.setAttribute("pass", pass);
		    						request.setAttribute("passLog", myStone+"がパスしました");
		    					}else {
		    						//石を自分の色に変更
		    						session.setAttribute("stone", myStone);
		    						//配置可能エリアを自分の色に変更
		    						session.setAttribute("putableArea", cui.checkPutableArea(myStone));
		    					}
		    					//手番をDBの最新に合わせる
		    					session.setAttribute("moves", dao.getMoves((int)session.getAttribute("gameId")).size());
		    					break;
		    				}else {
		    					session.setAttribute("putableArea", new boolean[8][8]);
		    				}
		    				glt = gDao.getGameInfo(gameId);
		    				//ゲスト側: 勝敗判定を自動チェックして、文字列のみ出力
	    					if(cui.checkPass(myStone) && cui.checkPass(enemyStone) || glt.getResult() == 3) {
	    						//投了なら投了ポップ、正常終了なら判定ポップを出力
	    						String result = glt.getResult() == 3 ? ((myStone == 1 ? "黒" : "白")
	    								+ "　の勝利です<br><span class=\"sub-note\">"
	    								+ "（" + (enemyStone == 1 ? "黒" : "白") + "が投了しました）</span>" )
	    								: judgeWinner(board);
	    						
	    						request.setAttribute("result", result);
	    						request.setAttribute("passLog", "");
	    						//盤面ロック
	    						session.setAttribute("putableArea", new boolean[8][8]);
	    						gDao.close();
	    						break;
	    					}

	    				}
	    				List<String> moveLog = new ArrayList<String>();
    	    				TestMoveDAO moveDao = new TestMoveDAO();

    	    				//Integer gameIdObj = (Integer) session.getAttribute("gameId");
    	    				//glt = (GameLogTest)session.getAttribute("game");
    	    				//int gameId = (gameIdObj != null) ? gameIdObj : 1;
    	    				//int userId = 1;
    	    				gDao.close();
    	    				moveLog = moveDao.getMoveLog(glt.getGame_id());
    	    				session.setAttribute("moveLog", moveLog);
	    			}catch (Exception e) {
					// TODO: handle exception
	    			}
	    		}
    			
    			request.getRequestDispatcher("/WEB-INF/views/OnlineOsero.jsp").forward(request, response);
    			return;
    		}
    		// 8*8のボードの設置（int型の8個入りの箱を8セット用意する）
    		// 初期値は0(=空)
    		int[][] Board = new int[8][8];
    		boolean[][] area = new boolean[8][8];
    		

    		// CUIを実装する。CUI内のメソッドを実行するにはcui.を付ける
    		CuiOsero cui = new CuiOsero(Board);

    		// 初期配置（中央の4石を箱を指定していれる。）
    		Board[3][3] = -1; // 白
    		Board[3][4] = 1; // 黒
    		Board[4][3] = 1; // 黒
    		Board[4][4] = -1; // 白

    		// 黒が先手と設定(最初に置かれる石の値を1と設定）
    		int stone = 1;
    		
    		int pass = 0;
    		
    		glt = (GameLogTest)session.getAttribute("game");
    			//ユーザ1は現在ログイン中のユーザと一致するか
    			boolean isMyStoneBlack = glt.getUser1_id().equals((String)session.getAttribute("userId"));
    			UserDao udao = new UserDao();
    			try {
    				if(isMyStoneBlack) {
    					session.setAttribute("opponentInfo", udao.getUserInfo(glt.getUser2_id()));
    				}else {
    					session.setAttribute("opponentInfo", udao.getUserInfo(glt.getUser1_id()));
    				}
			} catch (SQLException e) {
				// TODO 自動生成された catch ブロック
				e.printStackTrace();
			}
    			int myStone = isMyStoneBlack ? 1 : -1;
    			//myStone, enemyStoneを設定1
    			session.setAttribute("myStone", myStone);
    			session.setAttribute("enemyStone", -myStone);
    			System.out.println((String)session.getAttribute("userId")+"の色:"+myStone);

    		// [v0.4.0] 初期盤面における先手が置ける場所・置けない場所の処理
    		//area = cui.checkPutableArea(stone);

    		// 手番の設定をリクエストに（画面変わるまで）保存（切り替わっても残るのはJSP側にある）
    		session.setAttribute("stone", stone);
    		session.setAttribute("pass", pass);
    		//request.setAttribute("putableArea", area);

    		// [v0.4.0〜v0.6.0] JSP表示用の初期データ（パス時のメッセージやゲーム終了のメッセージ）をリクエストに保存する
    		request.setAttribute("passLog", "");
    		request.setAttribute("result", "");
    		
    		session.setAttribute("moves", 0);
    		
    		session.setAttribute("playerStone", stone);
    		// 盤面の設定をセッションに（ブラウザを閉じるまで）保存
    		session.setAttribute("board", Board);
    		if(isMyStoneBlack) {
    			session.setAttribute("putableArea", cui.checkPutableArea(stone));
    		}else {
    			session.setAttribute("putableArea", new boolean[8][8]);
    		}
    		// JSPにフォワード
    		request.getRequestDispatcher("/WEB-INF/views/OnlineOsero.jsp").forward(request, response);
    	}

    	/**
    	 * 盤面に石を追加していく（ひっくり返し・パス判定・勝敗判定） （追加機能は後々ここに追加する）
    	 */
    	protected void doPost(HttpServletRequest request, HttpServletResponse response)
    			throws ServletException, IOException {
    		request.setCharacterEncoding("UTF-8");
    		HttpSession session = request.getSession();
    		
    		String action = request.getParameter("action");
    		
    		int stone = Integer.parseInt(request.getParameter("turn"));
    		if ("resign".equals(action)) {
    			String currentTurn = (stone == 1) ? "黒" : "白";
    			String winner = (stone == 1) ? "白" : "黒";
    			String result = winner + "　の勝利です<br><span class=\"sub-note\">（" + currentTurn + "が投了しました）</span>";

    			// ログイン中なら「総対戦数」だけ +1 する（isWin=false, isDraw=true を渡す）
    			String loginUserId = (String) session.getAttribute("userId");
    			if (loginUserId != null && !loginUserId.isEmpty()) {
    				try {
    					UserDao userDao = new UserDao();
    					// isWin=false, isDraw=true にすることで総対戦数(games_played)だけ +1 する
					GameLogTest glt = new GameLogTest();
					boolean isBlackWin = stone == 1 ? false : true;	
					glt = (GameLogTest)session.getAttribute("game");
					userDao.updateStats(glt.getUser1_id(), 99, isBlackWin, false);
					userDao.updateStats(glt.getUser2_id(), 99, !isBlackWin,  false);
    					GameDao gameDao = new GameDao();
    					Integer gameIdObj = (Integer) session.getAttribute("gameId");
    					int gameId = (gameIdObj != null) ? gameIdObj : 1;
    					
    					//ゲーム終了
    					
    					gameDao.finishGame(gameId, glt.getUser1_id(), glt.getUser2_id(), 3);
    					//gameDao.addGameResult(gameId, loginUserId, "投了");
    					Map<String, Object> updatedInfo = userDao.getUserInfo(loginUserId);
    					session.setAttribute("userInfo", updatedInfo);
    				} catch (SQLException e) {
    					e.printStackTrace();
    				}
    			}

    			// 盤面操作をロックして終了ポップアップを表示させる
    			//int[][] board = new int[8][8];
    			request.setAttribute("stone", stone);
    			request.setAttribute("pass", 0);
    			request.setAttribute("putableArea", new boolean[8][8]);
    			request.setAttribute("passLog", "");
    			request.setAttribute("result", result);
    			request.setAttribute("moves", 0);
    			//session.setAttribute("board", board);
    			


    			request.getRequestDispatcher("/WEB-INF/views/OnlineOsero.jsp").forward(request, response);
    			//doGet(request, response);
    			return;
    		}

    		// セッションに保存された盤面設定を取り出す
    		int[][] Board = (int[][]) session.getAttribute("board");
    		// セッション切れや直接POSTアクセスされた場合は初期画面（doGet）へ戻す
    		if (Board == null) {
    			response.sendRedirect(request.getContextPath() + "/CPUOsero");
    			return;
    		}

    		// JSP側から手番の情報を受け取る
    		//int stone = Integer.parseInt(request.getParameter("turn"));
    		int pass = Integer.parseInt(request.getParameter("pass"));
    		pass = (int)session.getAttribute("pass");
    		int moves = Integer.parseInt(request.getParameter("moves"));

    		// JSP側で置かれた石の座標を受け取る
    		int x = Integer.parseInt(request.getParameter("x"));
    		int y = Integer.parseInt(request.getParameter("y"));

    		CuiOsero cui = new CuiOsero(Board);
    		boolean[][] area = new boolean[8][8]; // リバースチェックエリアの生成
    		area = cui.checkPutableArea(stone); // エリアを読み込んでおけるエリア判定する

    		// JSP表示用のメッセージ変数を初期化
    		String passLog = "";
    		String result = "";

    		// ここから下にその下を参考にして新しい文を書いていく
    		// プレイヤーが石を置く

    		// 指定されたマスが置ける場所（true）であれば石を置く処理を実行
    		if (area[x][y] == true) {

    			// 8*8のボード上に石を置く
    			cui.put(x, y, stone);
    			pass = 0; // 石を置けたので連続パスカウントをリセット

    			// [v0.3.0] タテ、ヨコ、ナナメで挟んだ石をひっくり返す処理
    			cui.reverse(x, y, stone);
    				

    			// DAOを呼び出し,1手分の座標をDBに保存する処理を追加
    			moves++;
    			try {
    				TestMoveDAO moveDao = new TestMoveDAO();
    				//Integer gameIdObj = (Integer) session.getAttribute("gameId");
    				GameLogTest glt = (GameLogTest)session.getAttribute("game");
    				//int gameId = (gameIdObj != null) ? gameIdObj : 1;
    				//int userId = 1;

    				moveDao.addMove((stone == 1 ? glt.getUser1_id() : glt.getUser2_id()), glt.getGame_id(), moves, x, y);
    			} catch (SQLException e) {
    				e.printStackTrace();
    			}
    			// [v0.8.0] 1つ前の手番で置かれた石の座標を保存（JSP側での赤枠強調表示用）
    			request.setAttribute("lastX", x);
    			request.setAttribute("lastY", y);
    		} else {
    				System.out.println("そこにはおけません"); // テスト用に配置
    		}
    		
		stone = -stone; // 手番の入れ替え
		// [v0.4.0〜v0.6.0] パスの判定・処理（置けなければ手番を渡してメッセージ設定）
		// 1周目で相手がパスになった場合、2周目で自分も置けるか（2回連続パスか）を確認する
		for (int i = 0; i <= 1; i++) {
			if (pass >= 1) {
				// すでに1回パスしている状態で、次の手番も置けない場合（2回連続パス・または全マス埋まり）
				if (cui.checkPass(stone) == true) {
					// [v0.6.0] 盤面の黒石・白石をカウントして勝敗メッセージをセット
					String judge = "引き分け";
					result = judgeWinner(Board);
					passLog = ""; // ゲーム終了時はパス表示を消す
							
					// ログイン中ならDBの戦績とセッション情報を更新
					String loginUserId = (String) session.getAttribute("userId");
					if (loginUserId != null && !loginUserId.isEmpty()) {
						try {
							UserDao userDao = new UserDao();
							GameLogTest glt = new GameLogTest();
							boolean isBlackWin = result.substring(0, 2).contains("黒");
							
							glt = (GameLogTest)session.getAttribute("game");
							boolean isDraw = result.contains("引き分け");
							userDao.updateStats(glt.getUser1_id(), 99, isBlackWin, isDraw);
							userDao.updateStats(glt.getUser2_id(), 99, !isBlackWin,  isDraw);
							GameDao gameDao = new GameDao();
							Integer gameIdObj = (Integer) session.getAttribute("gameId");
							int gameId = (gameIdObj != null) ? gameIdObj : 1;
							int resultCode = isDraw ? 2 : (isBlackWin ? 1 : -1);
							gameDao.finishGame(gameId, glt.getUser1_id(), glt.getUser2_id(), resultCode);
							// セッション内のuserInfoも最新状態に更新しておく
							Map<String, Object> updatedInfo = userDao.getUserInfo(loginUserId);
							session.setAttribute("userInfo", updatedInfo);
						} catch (SQLException e) {
									e.printStackTrace();
						}
					}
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

    			// ********************
    			// ネット対戦の場合はここに書く
    			// ********************
  
   
    		
    		//ログ表示
    		List<String> moveLog = new ArrayList<String>();
    		try {
    			TestMoveDAO moveDao = new TestMoveDAO();


    			//Integer gameIdObj = (Integer) session.getAttribute("gameId");
    			GameLogTest glt = (GameLogTest)session.getAttribute("game");
    			//int gameId = (gameIdObj != null) ? gameIdObj : 1;
    			//int userId = 1;

    			moveLog = moveDao.getMoveLog(glt.getGame_id());
    		} catch (SQLException e) {
    			e.printStackTrace();
    		}
    		
    		// [v0.4.0] 次の手番で置ける場所の判定
    		// ※ゲーム終了時（resultに文字が入った場合）は全マスfalseにして操作をロックする
    		if (result.isEmpty()) {
    			area = cui.checkPutableArea(stone);
    		} else {
    			area = new boolean[8][8];
    		}

    		// 手番の設定をリクエストに、盤面の設定をセッションに保存する
    		session.setAttribute("stone", stone);
    		session.setAttribute("board", Board);
    		session.setAttribute("putableArea", area);
    		session.setAttribute("pass", pass);
    		session.setAttribute("moves", moves);
    		request.setAttribute("cpuStarted", true);

    		// [v0.4.0〜v0.6.0] JSP表示用のデータ（パス時のメッセージやゲーム終了のメッセージ）をリクエストに保存する
    		request.setAttribute("moveLog", moveLog);
    		request.setAttribute("passLog", passLog);
    		request.setAttribute("result", result);

    		// JSPにフォワードする
    		request.getRequestDispatcher("/WEB-INF/views/OnlineOsero.jsp").forward(request, response);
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
    		String judge;
    		int diff = Math.abs(blackCount - whiteCount);
    		String scoreDetail = "<br><span class=\"sub-note\">黒 " + blackCount + "個 － 白 " + whiteCount + "個（" + diff + "個差）</span>";
    		//差分表示機能追加により勝敗保存機能が崩壊したため、勝敗判定を分割することで修正
    		if (blackCount > whiteCount) {
    			judge = "黒　の勝利です";
    			return judge + scoreDetail;
    		} else if (whiteCount > blackCount) {
    			judge = "白　の勝利です";
    			return judge + scoreDetail;
    		} else {
    			judge = "引き分けです";
    			return judge + "<br><span class=\"sub-note\">黒 " + blackCount + "個 － 白 " + whiteCount + "個</span>";
    		}
    	}
}
    	



    	