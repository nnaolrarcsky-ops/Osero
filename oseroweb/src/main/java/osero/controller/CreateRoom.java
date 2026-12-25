package osero.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Random;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import osero.model.dao.TestGameDAO;
import osero.model.dto.GameLogTest;

/**
 * Servlet implementation class TestStartOnlineBattle
 */
@WebServlet("/CreateRoom")
public class CreateRoom extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public CreateRoom() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		if(request.getParameter("rematch") != null) {
			doPost(request, response);
			return;
		}
         request.getRequestDispatcher("/WEB-INF/views/OnlineRoom.jsp").forward(request, response);
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		HttpSession session = request.getSession();
		if(session.getAttribute("userId") == null) {
			request.getRequestDispatcher("/WEB-INF/views/Register.jsp").forward(request, response);
			return;
		}
        String playerId = (String) session.getAttribute("userId");
        
            TestGameDAO dao = new TestGameDAO();
            GameLogTest glt = new GameLogTest();
            try {
            		Random rand = new Random();
				glt = rand.nextInt(0, 2) == 0 ? dao.newGame(playerId, "visiter") : dao.newGame("visiter", playerId);
				dao.closeOldMatching(playerId);
				if(request.getAttribute("randomCreate") != null) {
					if((int)request.getAttribute("randomCreate") == 5) {
						dao.resultUpdate(5, glt.getGame_id());
						glt.setResult(5);
						request.setAttribute("randomCreate", null);
					}else {
						dao.resultUpdate(4, glt.getGame_id());
						glt.setResult(4);
					}
				}else {
					dao.resultUpdate(4, glt.getGame_id());
					glt.setResult(4);
				}
				System.out.println("新規ゲームを作成");
			} catch (SQLException e) {
				// TODO 自動生成された catch ブロック
				e.printStackTrace();
			}
         session.setAttribute("game", glt);
         session.setAttribute("gameId", glt.getGame_id());
         request.getRequestDispatcher("/WEB-INF/views/WaitingMatch.jsp").forward(request, response);
	}

}
