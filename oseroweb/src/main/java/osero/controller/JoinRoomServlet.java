package osero.controller;

import java.io.IOException;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import osero.model.dao.TestGameDAO;
import osero.model.dto.GameLogTest;

/**
 * Servlet implementation class JoinRoomServlet
 */
@WebServlet("/JoinRoom")
public class JoinRoomServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public JoinRoomServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		if(request.getParameter("rematch") != null) {
			HttpSession session = request.getSession();
			while(true) {
				//再マッチング用の処理
				GameLogTest glt = (GameLogTest)session.getAttribute("game");
				TestGameDAO dao = new TestGameDAO();
				try {
					//前回先手だった人が存在し、マッチング待機中のゲームを探索
					GameLogTest newGlt = dao.reMatchPrepare(glt.getUser1_id());
					
					//セッションのゲームIDよりDB新規のゲームIDが大きい、かつマッチング待機中の場合 
					if(newGlt != null) {
						if (glt.getGame_id() < newGlt.getGame_id() && newGlt.getResult() == 4){
							//データ更新
							dao.findMatch(newGlt.getGame_id(), (String)session.getAttribute("userId"));
							//更新後のデータを挿入
							newGlt = dao.getGameInfo(newGlt.getGame_id());
							//過去のオンライン戦を閉じる
							dao.closeOldMatching((String)session.getAttribute("userId"));
							//セッション更新
							session.setAttribute("game", newGlt);
							session.setAttribute("gameId", newGlt.getGame_id());
							System.out.println(newGlt.getGame_id()+"で再戦");
							//オンライン戦に戻る
							response.sendRedirect(request.getContextPath()+"/OnlineOsero");
							return;
						}
					}
				} catch (SQLException e) {
					// TODO 自動生成された catch ブロック
					e.printStackTrace();
				}
			}
		}
		response.getWriter().append("Served at: ").append(request.getContextPath());
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		int gameId;
		HttpSession session = request.getSession();
		String userId = "";
		//未ログインを弾く
		if(session.getAttribute("userId") == null) {
			request.setAttribute("log", "ログインしてください");
			request.getRequestDispatcher("/WEB-INF/views/Register.jsp").forward(request, response);
			return;
		}else {
			userId = (String)session.getAttribute("userId");
		}
		
		//万が一数値が入力されていない場合、はじき返す(formとの二重チェック)
		if(request.getParameter("number") == null || request.getParameter("number").isEmpty()) {
			if(request.getAttribute("randomJoin") != null) {
				gameId = (int)request.getAttribute("randomJoin");
			}else {
				request.setAttribute("log", "数値を入力してください");
				request.getRequestDispatcher("/WEB-INF/views/OnlineRoom.jsp").forward(request, response);
				return;
			}
		}else {
			gameId = Integer.parseInt(request.getParameter("number"));
		}
		try(TestGameDAO dao = new TestGameDAO()){
			GameLogTest glt = dao.getGameInfo(gameId);
			
			//合言葉の不一致(glt = null)
			if(glt == null) {
				request.setAttribute("log", "選択した部屋は存在しません 別の合言葉を入力してください");
				request.getRequestDispatcher("/WEB-INF/views/OnlineRoom.jsp").forward(request, response);
				return;
			}
			//ユーザIDが参加待ち用のものでない、またはゲーム状態がマッチング待機でない場合、ログを出してフォームに戻る
			if((!glt.getUser1_id().equals("visiter") && !glt.getUser2_id().equals("visiter")) || (glt.getResult() != 4 && glt.getResult() != 5)) {
				request.setAttribute("log", "選択した部屋のマッチングは終了しています。別の合言葉を入力してください");
				request.getRequestDispatcher("/WEB-INF/views/OnlineRoom.jsp").forward(request, response);
				return;
			}
			
			//ゲーム情報更新 visiter->userID, result:4(マッチング待機中)->0(試合中)
			dao.findMatch(gameId, userId);
			session.setAttribute("gameId", gameId);
			//過去のオンライン戦を閉じる
			dao.closeOldMatching((String)session.getAttribute("userId"));
			
			glt = dao.getGameInfo(gameId);
			session.setAttribute("game", glt);
			
			//response.sendRedirect("/CPUOsero?matching=true");
			response.sendRedirect(request.getContextPath()+"/OnlineOsero");
			return;
			
			
		} catch (Exception e) {
			// TODO 自動生成された catch ブロック
			e.printStackTrace();
		}
	}

}
