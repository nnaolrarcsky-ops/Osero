package osero.controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import osero.model.CuiOsero;

/**
 * オセロのゲーム画面の制御を行うサーブレット
 */
@WebServlet("/Osero")
public class OseroServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	// TODO 追加処理のクラスのインスタンス化

	/**
	 * 最初にリンクを開いたときに初期盤面の構築をする (初期からセッションに入れておくべき初期データは ここに追加していく)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		// 8*8のボードの設置（int型の8個入りの箱を8セット用意する）
		// 初期値は0(=空)
		int[][] Board = new int[8][8];
		boolean[][] area = new boolean[8][8];

		CuiOsero cui = new CuiOsero(Board); // CUIを実装する。CUI内のメソッドを実行するにはcui.を付ける
		// 初期配置（中央の4石を箱を指定していれる。）
		Board[3][3] = -1; // 白
		Board[3][4] = 1; // 黒
		Board[4][3] = 1; // 黒
		Board[4][4] = -1; // 白

		// 黒が先手と設定(最初に置かれる石の値を1と設定）
		int stone = 1;
		int pass = 0;
		/*
		 * TODO 初期盤面における先手が置ける場所・置けない場所の処理 [v0.4.0] で実装予定
		 */

		area = cui.checkPutableArea(stone);

		// 手番の設定をリクエストに（画面変わるまで）保存（切り替わっても残るのはJSP側にある）
		request.setAttribute("stone", stone);
		request.setAttribute("pass", pass);
		request.setAttribute("putableArea", area);
		HttpSession session = request.getSession();

		/*
		 * TODO JSP表示用の初期データ（パス時のメッセージやゲーム終了のフラグなど） をリクエストに保存する [v0.4.0〜v0.6.0] で実装予定
		 */

		// 盤面の設定をセッションに（ブラウザを閉じるまで）保存
		session.setAttribute("board", Board);

		// JSPにフォワード
		request.getRequestDispatcher("/WEB-INF/views/PlayOsero.jsp").forward(request, response);
	}

	/**
	 * 盤面に石を追加していく （追加機能は後々ここに追加する)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		HttpSession session = request.getSession();

		// JSP側から手番の情報を受け取る
		int stone = Integer.parseInt(request.getParameter("turn"));
		int pass = Integer.parseInt(request.getParameter("pass"));
		/*
		 * TODO 投了ボタンが押された時に 投了した側ではない方を勝利とする処理 [ｖ0.7.0] で実装予定
		 */

		// JSP側で置かれた石の座標を受け取る
		int x = Integer.parseInt(request.getParameter("x"));
		int y = Integer.parseInt(request.getParameter("y"));

		// セッションに保存された盤面設定を取り出す
		int[][] Board = (int[][]) session.getAttribute("board");
		CuiOsero cui = new CuiOsero(Board);
		boolean[][] area = new boolean[8][8]; // リバースチェックエリアの生成
		area = cui.checkPutableArea(stone); // エリアを読み込んでおけるエリア判定する

		// if (cui.checkPass(stone) == false) {// passチェック

		if (area[x][y] == true) {

			// 8*8のボード上に石を置く
			// Board[x][y] = stone;
			// setBoard
			cui.put(x, y, stone);
			pass = 0;

			/*
			 * TODO タテ、ヨコ、ナナメで挟んだ石をひっくり返す処理 [v0.3.0] で実装予定
			 */
			cui.reverse(x, y, stone);

			// 手番を相手に渡す
			stone *= -1;

		} else {
			System.out.println("そこにはおけません");// テスト用に配置
		}

		/*
		 * TODO 次の手番で置ける場所の判定 [v0.4.0] で実装予定
		 */

		/*
		 * TODO パスの判定・処理 （置けなければ手番を渡してメッセージ設定） [v0.4.0] で実装予定
		 */
		for(int i= 0; i<=1 ; i++) {
		if (pass >= 1) {
			if (cui.checkPass(stone) == true) { // passチェック
				System.out.println("勝敗判定");// テスト用に配置
			}

		} else {
			if (cui.checkPass(stone) == true) { // passチェック
				// 手番を相手に渡す
				stone *= -1;
				pass = 1;
				System.out.println("パスです");// テスト用に配置
			}
		}}
		
		area = cui.checkPutableArea(stone);
		/*
		 * TODO 終了の判定・処理 (2回連続でパスした場合の終了処理とメッセージ設定) [v0.6.0] で実装予定
		 */

		// 手番の設定をリクエストに盤面の設定をセッションに保存する
		request.setAttribute("stone", stone);
		session.setAttribute("board", Board);
		request.setAttribute("putableArea", area);

		request.setAttribute("pass", pass);

		/*
		 * TODO dogetで設定してあるJSP表示用のデータ （パス時のメッセージやゲーム終了のフラグなど） を更新してリクエストに保存する
		 * [v0.4.0〜v0.6.0] で実装予定
		 */

		// JSPにフォワードする
		request.getRequestDispatcher("/WEB-INF/views/PlayOsero.jsp").forward(request, response);
	}
}
