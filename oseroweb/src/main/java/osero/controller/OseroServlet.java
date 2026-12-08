package osero.controller;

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
@WebServlet("/Osero")
public class OseroServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	/**
	 * 初期盤面の構築をする
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		int[][] Board = new int[8][8];

		// 初期配置（中央の4石）
		Board[3][3] = -1; // 白
		Board[3][4] = 1; // 黒
		Board[4][3] = 1; // 黒
		Board[4][4] = -1; // 白

		int stone = 1;
		request.setAttribute("stone", stone);
		HttpSession session = request.getSession();
		session.setAttribute("board", Board);

		request.getRequestDispatcher("/WEB-INF/views/PlayOsero.jsp").forward(request, response);
	}

	/**
	 * 石を追加していく（細かな機能は後々ここに追加する)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		HttpSession session = request.getSession();

		int x = Integer.parseInt(request.getParameter("x"));
		int y = Integer.parseInt(request.getParameter("y"));
		int stone = Integer.parseInt(request.getParameter("turn"));
		int[][] Board = (int[][]) session.getAttribute("board");

		Board[x][y] = stone;
		stone *= -1;
		request.setAttribute("stone", stone);
		session.setAttribute("board", Board);

		request.getRequestDispatcher("/WEB-INF/views/PlayOsero.jsp").forward(request, response);
	}
}
