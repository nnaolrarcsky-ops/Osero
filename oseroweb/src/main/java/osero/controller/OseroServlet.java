package osero.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import osero.model.CuiOsero;
import osero.model.dao.GameDao;
// TODO 追加処理のクラスをここにインポートしていく
import osero.model.dao.MoveDao;
import osero.model.dao.UserDao;

/**
 * オセロのゲーム画面の制御を行うサーブレット
 */
@WebServlet("/Osero")
public class OseroServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	// TODO 追加処理のクラスのインスタンス化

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

		// 黒が先手と設定(最初に置かれる石の値を1と設定）
		int stone = 1;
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

		// 盤面の設定をセッションに（ブラウザを閉じるまで）保存
		session.setAttribute("board", Board);
		
		// 1ゲームごとに新しい対局ID・gameIDを発行し,セッションに保存
		try {
			MoveDao moveDao = new MoveDao();
			int nextGameId = moveDao.getNextGameId();
			session.setAttribute("gameId", nextGameId);
			
			//ログイン中なら試合中(0)としてgamesテーブルに登録
			String loginUserId = (String) session.getAttribute("userId");
			if (loginUserId != null && !loginUserId.isEmpty()) {
				GameDao gameDao = new GameDao();
				gameDao.startGame(loginUserId, "guest");
			}else {
				GameDao gameDao = new GameDao();
				gameDao.startGame("guest01", "guest02");
			}
		} catch (SQLException e) {
			e.printStackTrace();
			session.setAttribute("gameId", 1);
		}
		request.setAttribute("cpu", 0);
		request.setAttribute("isStated", false);
		// JSPにフォワード
		request.getRequestDispatcher("/WEB-INF/views/PlayOsero.jsp").forward(request, response);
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
		// 投了ボタンが押された場合の処理
		String action = request.getParameter("action");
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
					gameDao.finishGame(gameId, loginUserId, "guest", 3);
					//gameDao.addGameResult(gameId, loginUserId, "投了");
					Map<String, Object> updatedInfo = userDao.getUserInfo(loginUserId);
					session.setAttribute("userInfo", updatedInfo);
				} catch (SQLException e) {
					e.printStackTrace();
				}
			}

			// 盤面操作をロックして終了ポップアップを表示させる
			request.setAttribute("stone", stone);
			request.setAttribute("pass", 0);
			request.setAttribute("putableArea", new boolean[8][8]);
			request.setAttribute("passLog", "");
			request.setAttribute("result", result);

			request.getRequestDispatcher("/WEB-INF/views/PlayOsero.jsp").forward(request, response);
			return;
		}
		int pass = Integer.parseInt(request.getParameter("pass"));
		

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
				MoveDao moveDao = new MoveDao();

				Integer gameIdObj = (Integer) session.getAttribute("gameId");
				int gameId = (gameIdObj != null) ? gameIdObj : 1;
				String userId = (String) session.getAttribute("userId");
				if(userId == null) {
					userId = stone == 1 ? "guest01" : "guest02";
				}

				moveDao.addmove(userId, gameId, x, y);
			} catch (SQLException e) {
				e.printStackTrace();
			}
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
					
					// ログイン中ならDBの戦績とセッション情報を更新
					String loginUserId = (String) session.getAttribute("userId");
					if (loginUserId != null && !loginUserId.isEmpty()) {
						try {
							UserDao userDao = new UserDao();
							boolean isWin = result.contains("黒"); // 黒をプレイヤーとした場合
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

		// [v0.4.0〜v0.6.0] JSP表示用のデータ（パス時のメッセージやゲーム終了のメッセージ）をリクエストに保存する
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

		int diff = Math.abs(blackCount - whiteCount);
		String scoreDetail = "<br><span class=\"sub-note\">黒 " + blackCount + "個 － 白 " + whiteCount + "個（" + diff + "個差）</span>";

		if (blackCount > whiteCount) {
			return "黒　の勝利です" + scoreDetail;
		} else if (whiteCount > blackCount) {
			return "白　の勝利です" + scoreDetail;
		} else {
			return "引き分けです<br><span class=\"sub-note\">黒 " + blackCount + "個 － 白 " + whiteCount + "個</span>";
		}
	}

}
