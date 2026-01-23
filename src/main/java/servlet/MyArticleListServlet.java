package servlet; // プロジェクトのパッケージ名に合わせて変更してください

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet; // 追加が必要
import javax.servlet.http.HttpServlet;      // 追加が必要
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import beans.Article;
import dao.Dao;

// ブラウザからアクセスするURLを指定します
@WebServlet("/MyArticleListServlet") 
public class MyArticleListServlet extends HttpServlet { // クラス宣言が必要
    private static final long serialVersionUID = 1L;

    // サーブレットが呼び出された時に実行されるメソッド
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // 検索窓から送られてくる値を取得
        request.setCharacterEncoding("UTF-8");
        String keyword = request.getParameter("keyword");
        
        Dao dao = new Dao();
        List<Article> aList;

        // キーワードが入力されているかどうかで呼ぶメソッドを変える
        if (keyword != null && !keyword.isEmpty()) {
            aList = dao.searchArticles(keyword); // DaoにsearchArticlesを追加していることが前提
        } else {
            aList = dao.getArticleList();
        }

        request.setAttribute("articleList", aList);
        
        // JSPのファイル名に合わせて変更してください
        request.getRequestDispatcher("ArticleList.jsp").forward(request, response);
    }
}