package osero.model.Mtest.testdao;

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
		List<String> resultList = new ArrayList<String>();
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

		//int gameId = Integer.parseInt(request.getParameter("id"));//JSPから送られてきたのものを仮でidと表記している
		
		int gameId = 23;

		List<MoveLogTest> result = dao.findId(gameId);

		// 1手目のユーザーIDを黒番として設定
		int blackUser = result.getFirst().getUser_id();

		// 棋譜を1手ずつ再生
		for (MoveLogTest move : result) {

		    int x = move.getX();
		    int y = move.getY();
		    
		    

		    // ユーザーIDから石の色を判定
		    if (move.getUser_id() == blackUser) {
		        stone = 1;  // 黒
		    } else {
		        stone = -1; // 白
		    }
		    
		    resultList.add((stone == 1 ?  "黒" : "白") + ": x = " + x + ", y = " + y);

		    // 石を置く
		    cui.put(x, y, stone);

		    // 石をひっくり返す
		    cui.reverse(x, y, stone);
		}
		
		String textArea = "";
		
		for(String text : resultList) {
			textArea += text + "\n";
		}

		// セッションに盤面を保存
		session.setAttribute("board", Board);
		
		// 盤面の設定をセッションに（ブラウザを閉じるまで）保存
		session.setAttribute("board", Board); // リクエストにする可能性大。再生させるならセッションのままがいいかも
		
		session.setAttribute("textArea", textArea);

		// JSPにフォワード
		request.getRequestDispatcher("/TestReplay.jsp").forward(request, response);
	}
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		// TODO Auto-generated method stub
		doGet(request, response);
	}

}
