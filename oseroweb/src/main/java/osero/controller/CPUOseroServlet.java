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
// TODO 追加処理のクラスをここにインポートしていく
import osero.model.ai.OthelloAI;
import osero.model.ai.StrongAI;
import osero.model.ai.StrongAI2;
import osero.model.ai.StrongAI3;
import osero.model.ai.StrongAI4;
import osero.model.ai.StrongAI5;
import osero.model.ai.StrongAI6;
import osero.model.ai.WeakAI;
import osero.model.dao.GameDao;
import osero.model.dao.TestGameDAO;
import osero.model.dao.TestMoveDAO;
import osero.model.dao.UserDao;
import osero.model.dto.GameLogTest;

/**
 * オセロのゲーム画面の制御を行うサーブレット
 */
@WebServlet("/CPUOsero")
public class CPUOseroServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	// TODO 追加処理のクラスのインスタンス化
	private final OthelloAI ai = new OthelloAI();

	// 弱AI
	private final WeakAI weakAI = new WeakAI();

	// 強AI

	private final StrongAI strongAI = new StrongAI();
	private final StrongAI2 strongAI2 = new StrongAI2();
	private final StrongAI3 strongAI3 = new StrongAI3();
	private final StrongAI4 strongAI4 = new StrongAI4();
	private final StrongAI5 strongAI5 = new StrongAI5();
	private final StrongAI6 strongAI6 = new StrongAI6();

	/**
	 * 最初にリンクを開いたとき、または「再戦 する」を押したときに初期盤面の構築をする (初期からセッションに入れておくべき初期データはここに追加していく)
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
		Board[3][4] = 1; // 黒
		Board[4][3] = 1; // 黒
		Board[4][4] = -1; // 白

		// 黒が先手と設定(最初に置かれる石の値を1と設定）
		int stone;
		if(request.getParameter("turn") != null) {
			stone = Integer.parseInt(request.getParameter("turn"));
		}else {
			stone = 1;
		}
		
		int pass = 0;

		// [v0.4.0] 初期盤面における先手が置ける場所・置けない場所の処理
		area = cui.checkPutableArea(stone);

		// 手番の設定をリクエストに（画面変わるまで）保存（切り替わっても残るのはJSP側にある）
		request.setAttribute("stone", stone);
		request.setAttribute("pass", pass);
		request.setAttribute("putableArea", area);

		// [v0.4.0〜v0.6.0] JSP表示用の初期データ（パス時のメッセージやゲーム終了のメッセージ）をリクエストに保存する
		request.setAttribute("passLog", "");
		request.setAttribute("result", "");

		HttpSession session = request.getSession();
		
		session.setAttribute("playerStone", stone);

		// 盤面の設定をセッションに（ブラウザを閉じるまで）保存
		session.setAttribute("board", Board);
		
		//CPU判定をし、新着ゲームを作成
		int cpu = 0;
		request.setAttribute("cpuStarted", true);
		if(request.getParameter("cpu") != null) {
			cpu = Integer.parseInt(request.getParameter("cpu"));
			if(cpu == 0) {
				request.setAttribute("cpuStated", false);
			}
		}else {
			cpu = 0;
			request.setAttribute("cpuStarted", false);
			
		}
		
		// 1ゲームごとに新しい対局ID・gameIDを発行し,セッションに保存
		try {
			TestGameDAO gameDAO = new TestGameDAO();
			GameLogTest glt;
			if(cpu != 0) {
				//cpuなら先行後攻判定をして、新規ゲームを作成
				if(session.getAttribute("userId") == null || ((String)session.getAttribute("userId")).isEmpty()) {
					glt = stone == 1 ?  gameDAO.newGame("guest01", "cpu") : gameDAO.newGame("cpu", "guest02");
				}else {
					String user = (String)session.getAttribute("userId");
				    glt = stone == 1 ?  gameDAO.newGame(user, "cpu") : gameDAO.newGame("cpu", user);
				}
			}else {
				//交互配置なら、ログインユーザをゲスト1として新規登録
				if(session.getAttribute("userId") == null || ((String)session.getAttribute("userId")).isEmpty()) {
					glt = gameDAO.newGame("guest01", "guest02");
				}else {
					String user = (String)session.getAttribute("userId");
				    glt = gameDAO.newGame(user, "guest02");
				}
			}
			session.setAttribute("game", glt);
			session.setAttribute("gameId", glt.getGame_id());
		} catch (SQLException e) {
			e.printStackTrace();
			session.setAttribute("game", null);
		}
		int moves = 0; 
		request.setAttribute("moves", moves);
		int cpustone = -stone;
		
		if (stone == -1) {
			moves++;
			executeAI(Board, cpustone, request, moves, cpu);
			
			List<String> moveLog = new ArrayList<String>();
			try {
				TestMoveDAO moveDao = new TestMoveDAO();


				//Integer gameIdObj = (Integer) session.getAttribute("gameId");
				GameLogTest glt = (GameLogTest)session.getAttribute("game");
				//int gameId = (gameIdObj != null) ? gameIdObj : 1;
				//int userId = 1;

				moveLog = moveDao.getMoveLog(glt.getGame_id());
				session.setAttribute("moveLog", moveLog);
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		session.setAttribute("cpu", cpu);
		
		request.setAttribute("putableArea", cui.checkPutableArea(stone));
		// JSPにフォワード
		request.getRequestDispatcher("/WEB-INF/views/PlayOsero.jsp").forward(request, response);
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
					userDao.updateStats(loginUserId, false, true);
					GameDao gameDao = new GameDao();
					Integer gameIdObj = (Integer) session.getAttribute("gameId");
					int gameId = (gameIdObj != null) ? gameIdObj : 1;
					//CPU戦か否かで終了判定を分岐
					if((int)session.getAttribute("cpu") == 0) {
						gameDao.finishGame(gameId, loginUserId, "guest", 3);
					}else {
						if((int)session.getAttribute("playerStone") == 1){
							gameDao.finishGame(gameId, loginUserId, "cpu", 3);
						}else {
							gameDao.finishGame(gameId, "cpu", loginUserId, 3);
						}
					}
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
			


			request.getRequestDispatcher("/WEB-INF/views/PlayOsero.jsp").forward(request, response);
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
		// cpuの石を確定
		// 送られてきた石と逆の石がCPUの石になる
		int cpustone = -stone;

		// cpu対戦かを確認する

		String cpuParam = request.getParameter("cpu");
		int cpu = (cpuParam == null || cpuParam.isEmpty())
		        ? 0 //cpuが入っていなかったり、空だったら0
		        : Integer.parseInt(cpuParam);
		// プレイヤーが石を置く

		// CPU対戦で白番スタートの場合はx,yに99が入る
		if (x != 99 | y != 99) {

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

			if (cpu == 0) { // ローカル対人の場合、ここでパス処理をする為追加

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
									//boolean isWin = result.contains("黒"); 黒をプレイヤーとした場合
									
									boolean isWin = result.substring(0, 2).contains("黒");
									
									boolean isDraw = result.contains("引き分け");
									userDao.updateStats(loginUserId, isWin, isDraw);
									GameDao gameDao = new GameDao();
									Integer gameIdObj = (Integer) session.getAttribute("gameId");
									int gameId = (gameIdObj != null) ? gameIdObj : 1;
									int resultCode = isDraw ? 2 : (isWin ? 1 : -1);
									gameDao.finishGame(gameId, loginUserId, "guest", resultCode);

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
			}

			// 通常処理

		}

		if (cpu == 99) {
			// ********************
			// ネット対戦の場合はここに書く
			// ********************
		} else if (cpu != 0) {

			if (cui.checkPass(cpustone) == false) {// 置ける場合はfalse
				// CPUが石を置く処理
				// AIがパスする必要があるか確認
				moves++;
				executeAI(Board, cpustone, request, moves, cpu);
				

				// *****************

				// CPUが置けたので連続パスをリセット
				pass = 0;

			} else {
				passLog = "AIの置ける場所がなかったため、パスしました";
				pass++;// 置けないのでパス
			}
			// CPUが置いた後プレイヤーが置けない間はCPUの処理を繰り返す
			while (cui.checkPass(stone) == true) {
				pass++;
				// CPUが置けるか確認
				if (cui.checkPass(cpustone) == false) {

					// CPUが石を置く処理
					// *****************
					moves++;
					executeAI(Board, cpustone, request, moves , cpu);

					// CPUが置けたので連続パスをリセット
					pass = 0;
					

				} else {

					// CPUも置けない場合
					passLog = "AIの置ける場所がなかったため、パスしました";
					pass++;

				}

				// 両者とも置けないので終了
				if (pass >= 2) {
					// [v0.6.0] 盤面の黒石・白石をカウントして勝敗メッセージをセット
					result = judgeWinner(Board);
					passLog = ""; // ゲーム終了時はパス表示を消す
					
					// ログイン中ならDBの戦績とセッション情報を更新
					String loginUserId = (String) session.getAttribute("userId");
					if (loginUserId != null && !loginUserId.isEmpty()) {
						try {
							UserDao userDao = new UserDao();
							//boolean isWin = result.contains("黒"); 黒をプレイヤーとした場合
							boolean isWin = 
									(((int)session.getAttribute("playerStone") == 1) ? result.substring(0, 2).contains("黒") : result.substring(0, 2).contains("白"));
							boolean isDraw = result.contains("引き分け");
							userDao.updateStats(loginUserId, isWin, isDraw);
							GameDao gameDao = new GameDao();
							Integer gameIdObj = (Integer) session.getAttribute("gameId");
							int gameId = (gameIdObj != null) ? gameIdObj : 1;
							int resultCode = isDraw ? 2 : (isWin ? 1 : -1);
							
							if((int)session.getAttribute("playerStone") == 1) {
								gameDao.finishGame(gameId, loginUserId, "cpu", resultCode);
							}else {
								gameDao.finishGame(gameId, "cpu", loginUserId, resultCode);
							}

							// セッション内のuserInfoも最新状態に更新しておく
							Map<String, Object> updatedInfo = userDao.getUserInfo(loginUserId);
							session.setAttribute("userInfo", updatedInfo);
						} catch (SQLException e) {
							e.printStackTrace();
						}
					}
					
					break;
				}

			}
		}
		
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
		request.setAttribute("stone", stone);
		session.setAttribute("board", Board);
		request.setAttribute("putableArea", area);
		request.setAttribute("pass", pass);
		request.setAttribute("moves", moves);
		request.setAttribute("cpuStarted", true);

		// [v0.4.0〜v0.6.0] JSP表示用のデータ（パス時のメッセージやゲーム終了のメッセージ）をリクエストに保存する
		request.setAttribute("moveLog", moveLog);
		request.setAttribute("passLog", passLog);
		request.setAttribute("result", result);

		// JSPにフォワードする
		request.getRequestDispatcher("/WEB-INF/views/PlayOsero.jsp").forward(request, response);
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


	/**
	 * AIの手番を実行する
	 */
	private boolean executeAI(int[][] board, int stone, HttpServletRequest request, int moves , int cpu) {
		
		int[] move = strongAI6.selectBestMove(board, stone);//とりあえず一番強いのを初期値
		
		switch(cpu) {
			
			case 1:
				move = strongAI.selectBestMove(board, stone);
				break;
			case 2:
				move = strongAI2.selectBestMove(board, stone);
				break;
			case 3:
				move = strongAI3.selectBestMove(board, stone);
				break;
			case 4:
				move = strongAI4.selectBestMove(board, stone);
				break;
			case 5:
				move = strongAI5.selectBestMove(board, stone);
				break;
			case 6:
				move = strongAI6.selectBestMove(board, stone);
				break;
			default:
				move = strongAI6.selectBestMove(board, stone);
				break;
		
		
		}
		
		

		// 置ける場所がなければパス
		if (move == null) {
			return false;
		}

		// AIが石を置く
		CuiOsero cui = new CuiOsero(board);

		cui.put(move[0], move[1], stone);
		cui.reverse(move[0], move[1], stone);
		request.setAttribute("cpuLastX", move[0]);
		request.setAttribute("cpuLastY", move[1]);
		
		try {
			TestMoveDAO moveDao = new TestMoveDAO();
			
			HttpSession session = request.getSession();

			//Integer gameIdObj = (Integer) session.getAttribute("gameId");
			GameLogTest glt = (GameLogTest)session.getAttribute("game");
			//int gameId = (gameIdObj != null) ? gameIdObj : 1;
			//int userId = 1;

			moveDao.addMove((stone == 1 ? glt.getUser1_id() : glt.getUser2_id()), glt.getGame_id(), moves, move[0], move[1]);
		} catch (SQLException e) {
			e.printStackTrace();
		}
		

		return true;
	}
}
