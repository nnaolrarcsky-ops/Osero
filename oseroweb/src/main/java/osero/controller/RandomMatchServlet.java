package osero.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import osero.model.dao.TestGameDAO;
import osero.model.dto.GameLogTest;

/**
 * Servlet implementation class RandomMatchServlet
 */
@WebServlet("/RandomMatch")
public class RandomMatchServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public RandomMatchServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		request.getRequestDispatcher("/WEB-INF/views/OnlineRoom.jsp").forward(request, response);
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		while(true) {
			try{
				TestGameDAO dao = new TestGameDAO();
				List<GameLogTest> matchList = new ArrayList<GameLogTest>();
				matchList = dao.RandomPrepare();
				if(matchList == null) {
					request.setAttribute("randomCreate", 5);
					request.getRequestDispatcher("/CreateRoom").forward(request, response);
					return;
				}else {
					Random rand = new Random();
					int joinNum = rand.nextInt(0, matchList.size());
					request.setAttribute("randomJoin", matchList.get(joinNum).getGame_id());
					request.getRequestDispatcher("/JoinRoom").forward(request, response);;
					return;
					
				}
			}catch (Exception e) {
				// TODO: handle exception
				response.sendRedirect("/CreateRoom");
				return;
			}
		}
	}

}
