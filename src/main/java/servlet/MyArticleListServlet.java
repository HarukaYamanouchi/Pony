import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import beans.Article;
import dao.Dao;

protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    // 検索窓から送られてくる値を取得
    request.setCharacterEncoding("UTF-8");
    String keyword = request.getParameter("keyword");
    
    Dao dao = new Dao();
    List<Article> aList;

    // キーワードが入力されているかどうかで呼ぶメソッドを変える
    if (keyword != null && !keyword.isEmpty()) {
        aList = dao.searchArticles(keyword);
    } else {
        aList = dao.getArticleList();
    }

    request.setAttribute("articleList", aList);
    request.getRequestDispatcher("ArticleList.jsp").forward(request, response);
}