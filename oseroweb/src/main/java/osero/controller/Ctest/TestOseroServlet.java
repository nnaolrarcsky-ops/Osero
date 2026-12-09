package osero.controller.Ctest;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Servlet implementation class TestOseroServlet
 */
@WebServlet("/TestOseroServlet")
public class TestOseroServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public TestOseroServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		int[][] testBoard = new int[8][8];
		int stone = 1;
		request.setAttribute("stone", stone);
		HttpSession session = request.getSession();
		session.setAttribute("board", testBoard);
		request.getRequestDispatcher("WEB-INF/test/testView.jsp").forward(request, response);
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		HttpSession session = request.getSession();
		
		int x = Integer.parseInt(request.getParameter("x"));
		int y = Integer.parseInt(request.getParameter("y"));
		int stone = Integer.parseInt(request.getParameter("turn"));
		int[][] testBoard = (int[][])session.getAttribute("board");
		
		testBoard[x][y] = stone;
		stone *= -1;
		request.setAttribute("stone", stone);
		session.setAttribute("board", testBoard);
		request.getRequestDispatcher("WEB-INF/test/testView.jsp").forward(request, response);
	}

}
