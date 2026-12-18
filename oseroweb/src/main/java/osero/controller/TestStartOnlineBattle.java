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

import osero.model.Mtest.testdao.TestGameDAO;
import osero.model.Mtest.testdto.GameLogTest;

/**
 * Servlet implementation class TestStartOnlineBattle
 */
@WebServlet("/TestStartOnlineBattle")
public class TestStartOnlineBattle extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public TestStartOnlineBattle() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		HttpSession session = request.getSession();
        String playerId = (String) session.getAttribute("user_id");

            if (playerId == null) {
                playerId = "guest1";
                session.setAttribute("user_id", playerId);
            }
            TestGameDAO dao = new TestGameDAO();
            GameLogTest glt = new GameLogTest();
            try {
            		Random rand = new Random();
				glt = rand.nextInt(0, 1) == 0 ? dao.newGame(playerId, "joiner") : dao.newGame("joiner", playerId);
			} catch (SQLException e) {
				// TODO 自動生成された catch ブロック
				e.printStackTrace();
			}
         session.setAttribute("game", glt);
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		doGet(request, response);
	}

}
