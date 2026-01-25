package servlet;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import beans.Article;
import dao.Dao;																			

//SampleBBS/ArticleListServletにアクセスすると，このサーブレットが動作
@WebServlet("/ArticleListServlet")
public class ArticleListServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	//コンストラクタ（省略可能）
    public ArticleListServlet() {
        super();
    }

    //POSTアクセスされた場合は，doGetに丸投げ
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		doGet(request,response);
	}
	
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
	    // 1. クエリパラメータ "keyword" を取得
	    request.setCharacterEncoding("UTF-8"); // 文字化け対策
	    String keyword = request.getParameter("keyword");

	    // 2. DBアクセスのためのクラスをインスタンス化
	    Dao dao = new Dao();
	    List<Article> articleList;

	    // 3. keywordの有無で呼び出すメソッドを分ける
	    if (keyword != null && !keyword.isEmpty()) {
	        // キーワードがある場合は絞り込み検索（DAOにこのメソッドを作成する必要があります）
	        articleList = dao.getArticleListByKeyword(keyword);
	    } else {
	        // キーワードがない場合は全件取得
	        articleList = dao.getArticleList();
	    }

	    // 4. requestに結果をセット
	    request.setAttribute("articleList", articleList);
	    
	    // いいね機能などの共通処理
	    Map<Integer, Integer> likeMap = LikeMap.getAll();
	    request.setAttribute("likeMap", likeMap);

	    // 5. JSPへフォワード
	    RequestDispatcher dispatcher = request.getRequestDispatcher("./WEB-INF/jsp/articleList.jsp");
	    dispatcher.forward(request, response);
	}

}
