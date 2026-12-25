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
 * Servlet implementation class WaitingMatchServlet
 */
@WebServlet("/WaitingMatch")
public class WaitingMatchServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public WaitingMatchServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		HttpSession session = request.getSession();
		try(TestGameDAO dao = new TestGameDAO()){
			GameLogTest glt = dao.getGameInfo((int)session.getAttribute("gameId"));
			if(glt != null) {
				if(!glt.getUser1_id().equals("visiter") && !glt.getUser2_id().equals("visiter")) {
					session.setAttribute("gameId", glt.getGame_id());
					session.setAttribute("game", glt);
					
					response.sendRedirect(request.getContextPath()+"/OnlineOsero");
					return;
				}
			}
		}catch (Exception e) {
			e.printStackTrace();// TODO: handle exception
		}
		request.setAttribute("log", "マッチング中...");
		request.getRequestDispatcher("/WEB-INF/views/WaitingMatch.jsp").forward(request, response);
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		doGet(request, response);
	}

}
