package osero.controller.Ctest;

import java.io.IOException;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import osero.model.Mtest.testdao.TestGameDAO;
import osero.model.Mtest.testdto.GameLogTest;

/**
 * Servlet implementation class TestNewGameServlet
 */
@WebServlet("/TestNewGameServlet")
public class TestNewGameServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public TestNewGameServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		TestGameDAO dao = new TestGameDAO();
		GameLogTest glt = new GameLogTest();
		try {
			glt = dao.newGame(1, 2);
		}catch (SQLException e) {
			e.printStackTrace();
		}
		
		response.getWriter().print(glt.getGame_id());
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		doGet(request, response);
	}

}
