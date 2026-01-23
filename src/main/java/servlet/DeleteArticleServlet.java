package servlet;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import dao.Dao;

@WebServlet("/DeleteArticleServlet")
public class DeleteArticleServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // 1. チェックボックスの値(articleIds)を配列で取得
        String[] idsToDelete = request.getParameterValues("articleIds");

        if (idsToDelete != null) {
            // 2. Daoを使って削除を実行
            Dao dao = new Dao();
            dao.deleteArticles(idsToDelete);
        }

        // 3. 削除が終わったら一覧画面へリダイレクト
        // (ArticleListServletが一覧を表示している前提です)
        response.sendRedirect("./ArticleListServlet");
    }
}