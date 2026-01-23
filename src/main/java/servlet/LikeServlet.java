package servlet;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import dao.Dao;

@WebServlet("/LikeServlet")
public class LikeServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// 1. JSPから送られてきた記事IDを受け取る
		String idStr = request.getParameter("id");
		
		if (idStr != null && !idStr.isEmpty()) {
			try {
				int articleId = Integer.parseInt(idStr);
				
				// 2. DAOを使っていいね数を1増やす
				Dao dao = new Dao();
				dao.addLike(articleId); // ※Daoにこのメソッドが必要です
				
			} catch (NumberFormatException e) {
				e.printStackTrace();
			}
		}
		
		// 3. 処理が終わったら一覧画面（ArticleListServlet）に戻る
		response.sendRedirect("./ArticleListServlet");
	}
}