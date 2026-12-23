package osero.controller;

import java.io.IOException;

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
		if(session.getAttribute("userId") == null) {
			request.setAttribute("log", "ログインしてください");
			request.getRequestDispatcher("/WEB-INF/views/Register.jsp").forward(request, response);
		}else {
			userId = (String)session.getAttribute("userId");
		}
		
		//万が一数値が入力されていない場合、はじき返す(formとの二重チェック)
		if(request.getParameter("number") == null || request.getParameter("number").isEmpty()) {
			request.setAttribute("log", "数値を入力してください");
			request.getRequestDispatcher("OnlineRoom.jsp").forward(request, response);
			return;
		}else {
			gameId = Integer.parseInt(request.getParameter("number"));
		}
		try(TestGameDAO dao = new TestGameDAO()){
			GameLogTest glt = dao.getGameInfo(gameId);
			
			//合言葉の不一致(glt = null)
			if(glt == null) {
				request.setAttribute("log", "選択した部屋は存在しません 別の合言葉を入力してください");
				request.getRequestDispatcher("OnlineRoom.jsp").forward(request, response);
				return;
			}
			//ユーザIDが参加待ち用のものでない、またはゲーム状態がマッチング待機でない場合、ログを出してフォームに戻る
			if((!glt.getUser1_id().equals("visiter") && !glt.getUser2_id().equals("visiter")) || glt.getResult() != 4) {
				request.setAttribute("log", "選択した部屋のマッチングは終了しています。別の合言葉を入力してください");
				request.getRequestDispatcher("OnlineRoom.jsp").forward(request, response);
				return;
			}
			
			//ゲーム情報更新 visiter->userID, result:4(マッチング待機中)->0(試合中)
			dao.findMatch(gameId, userId);
			session.setAttribute("gameId", gameId);
			glt = dao.getGameInfo(gameId);
			session.setAttribute("game", glt);
			
			//response.sendRedirect("/CPUOsero?matching=true");
			response.sendRedirect(request.getContextPath()+"/OnlineOsero");
			
			
		} catch (Exception e) {
			// TODO 自動生成された catch ブロック
			e.printStackTrace();
		}
	}

}
