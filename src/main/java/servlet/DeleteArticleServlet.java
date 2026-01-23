package servlet;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import dao.Dao;

//記事を削除するサーブレット
@WebServlet("/DeleteArticleServlet")
public class DeleteArticleServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        //チェックボックスの値(articleIds)を配列で取得
        String[] idsToDelete = request.getParameterValues("articleIds");

        if (idsToDelete != null) {
            //Daoを使って削除を実行
            Dao dao = new Dao();
            dao.deleteArticles(idsToDelete);
        }

        //削除が終わったら一覧画面へリダイレクト
        response.sendRedirect("./ArticleListServlet");
    }
}