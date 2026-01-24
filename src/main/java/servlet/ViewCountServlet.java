package servlet;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Servlet implementation class ViewCountServlet
 */
@WebServlet("/ViewCountServlet")
public class ViewCountServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public ViewCountServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String title = request.getParameter("title");
        String action = request.getParameter("action"); // 追加：命令を受け取る

        if ("reset".equals(action)) {
            // 命令がresetなら、セッションから履歴を削除する
            request.getSession().removeAttribute("lastTitle");
        } else if (title != null && !title.isEmpty()) {
            // タイトルがあれば保存する（これまでの機能）
            request.getSession().setAttribute("lastTitle", title);
        }
        
        response.sendRedirect("./ArticleListServlet");
    }

    
    

    
    
	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		doGet(request, response);
	}

}
