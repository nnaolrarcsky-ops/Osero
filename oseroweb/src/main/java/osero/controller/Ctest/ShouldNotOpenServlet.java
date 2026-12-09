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
 * Servlet implementation class ShouldNotOpenServlet
 */
@WebServlet("/SNOsero")
public class ShouldNotOpenServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	
	ShouldNotOpenOsero snosero;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public ShouldNotOpenServlet() {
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

		request.getRequestDispatcher("/WEB-INF/test/ShouldNotOpenOsero.jsp").forward(request, response);
	}

	/**
	 * 石を追加していく（細かな機能は後々ここに追加する)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		HttpSession session = request.getSession();
		snosero.setBoard((int[][]) session.getAttribute("board"));
		int x = Integer.parseInt(request.getParameter("x"));
		int y = Integer.parseInt(request.getParameter("y"));
		int stone = Integer.parseInt(request.getParameter("turn"));
		int passCounter = 0;
		
		
		//指定したマスに配置できる?(jsp側のボタン不可視と2重)
		if(snosero.checkPutableArea(stone)[x][y]) {
		//配置、反転プロセス
			snosero.put(x + 1, y + 1, stone);
			snosero.setBoard(snosero.reverse(x + 1, y + 1, stone));
			stone *= -1;
			//ログを設定、送信
			String testlog = "配置しました";
		}else {
			//ログを設定、送信
			String testlog = "ここには配置できません";
		}
		
		String passlog = "";
		
		while(snosero.checkPass(stone)) {
			stone *= -1;
			passCounter++;
			passlog = "パスされました";
			if(passCounter >= 2) {
				//ゲーム終了処理
				passlog = "ゲーム終了";
				break;
			}
		}
		
		request.setAttribute("stone", stone);
		//盤面情報をjspにリクエストする
		//request.setAttribute("board", snosero.getBoard());
		//jspに配置可能マスを表示させるための配列
		request.setAttribute("putableArea", snosero.checkPutableArea(stone));
		//jspにパス判定をリクエストする
		request.setAttribute("pass", passlog);
		
		//オブジェクトを使う場合、セッションは不要か
		session.setAttribute("board", snosero.getBoard());

		request.getRequestDispatcher("/WEB-INF/test/ShouldNotOpenOsero.jsp").forward(request, response);
	}
}
