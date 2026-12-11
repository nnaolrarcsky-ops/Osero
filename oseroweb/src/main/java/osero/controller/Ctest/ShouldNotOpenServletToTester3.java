package osero.controller.Ctest;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import osero.model.Mtest.ShouldNotOpenOsero;

/**
 * Servlet implementation class ShouldNotOpenServletToTester3
 */
@WebServlet("/OseroToTester3")
public class ShouldNotOpenServletToTester3 extends HttpServlet {
	private static final long serialVersionUID = 1L;
	
	ShouldNotOpenOsero snosero;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public ShouldNotOpenServletToTester3() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		snosero = new ShouldNotOpenOsero();

		/*		
		 * 
		 * 		本番環境ではコンストラクタで生成
		 * 		// 初期配置（中央の4石）
				Board[3][3] = -1; // 白
				Board[3][4] = 1; // 黒
				Board[4][3] = 1; // 黒
				Board[4][4] = -1; // 白
		*/
		
		
		int stone = 1;
		request.setAttribute("stone", stone);
		//request.setAttribute("board", snosero.getBoard());
		request.setAttribute("putableArea", snosero.checkPutableArea(stone));
		HttpSession session = request.getSession();
		session.setAttribute("board", snosero.getBoard());

		request.getRequestDispatcher("/Tester3.jsp").forward(request, response);
	}

	/**
	 * 石を追加していく（細かな機能は後々ここに追加する)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		/*		HttpSession session = request.getSession();
				snosero.setBoard((int[][]) session.getAttribute("board"));*/
		int passCounter = 0;
		String testlog = "";
		String result = "";
		String passLog = "";
		int stone = Integer.parseInt(request.getParameter("turn"));
		
		if(request.getParameter("surrender") != null) {
			//snosero.Surrender(stone);
			passLog = (-stone == 1 ? "黒" : "白") + "の勝利(サレンダー)";
			result = (-stone == 1 ? "黒" : "白") + "の勝利(サレンダー)";
		}else {
			int x = Integer.parseInt(request.getParameter("x"));
			int y = Integer.parseInt(request.getParameter("y"));
			//指定したマスに配置できる?(jsp側のボタン不可視と2重)
			if(snosero.checkPutableArea(stone)[x][y]) {
			//配置、反転プロセス
				snosero.put(x, y, stone);
				snosero.setBoard(snosero.reverse(x, y, stone));
				stone *= -1;
				//ログを設定、送信
				testlog = "(" + (x + 1) +", " + (y + 1) + ")に配置しました";
			}else {
				//ログを設定、送信
				testlog = "ここには配置できません";
			}
		}
		
		System.out.println(testlog);
		

		
		System.out.println(stone == 1 ? "黒のパス確認" : "白のパス確認");
		System.out.println(snosero.checkPass(stone));
		
		passCounter = 0;
		
		if(snosero.checkPass(stone)) {
			System.out.println("パス");
		}
		
		while(snosero.checkPass(stone)) {
			stone *= -1;
			passCounter++;
			passLog = "パスされました";
			//System.out.println(passlog);
			if(passCounter >= 2) {
				//ゲーム終了処理
				passLog = "ゲーム終了 ";
				passLog += snosero.result();
				result = snosero.result();
				//System.out.println(passlog);
				break;
			}
		}
		
		
		request.setAttribute("stone", stone);
		//盤面情報をjspにリクエストする
		request.setAttribute("board", snosero.getBoard());
		//jspに配置可能マスを表示させるための配列
		request.setAttribute("putableArea", snosero.checkPutableArea(stone));
		//jspにパス判定をリクエストする
		request.setAttribute("passLog", passLog);
		request.setAttribute("testlog", testlog);
		request.setAttribute("result", result);
		//オブジェクトを使う場合、セッションは不要か
		//session.setAttribute("board", snosero.getBoard());

		request.getRequestDispatcher("/Tester3.jsp").forward(request, response);
	}
}
