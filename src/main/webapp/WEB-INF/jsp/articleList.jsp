<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@page import="java.util.*"%>
<%@page import="java.text.SimpleDateFormat" %>
<%@ page import ="beans.Article" %>
<%@page import="java.sql.Timestamp"%>
<%@page import="java.util.Map"%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Article list page</title>
</head>
<body>
    <h1>記事一覧</h1>
    <%-- ★追加ここから：閲覧履歴機能 --%>
    <%-- セッションから記憶したタイトルを取り出す --%>
<% String lastTitle = (String)session.getAttribute("lastTitle"); %>

<% if(lastTitle != null) { %>
    <div style="background-color: #e3f2fd; padding: 10px; border-left: 5px solid #2196f3; margin-bottom: 15px;">
        最近チェックした記事： <strong><%= lastTitle %></strong>
        <a href="./ViewCountServlet?action=reset" style="margin-left: 20px; text-decoration: none;">
                <button type="button" style="background-color: #ef5350; color: white; border: none; padding: 2px 8px; border-radius: 4px; cursor: pointer;">
                    履歴をリセット
                </button>
            </a>
    </div>
<% } %>
<%-- ★追加ここまで：閲覧履歴機能 --%>
    <a href="./UpdateUserPageServletAns">ユーザ情報更新</a> | 
    <a href="./EntryArticlePageServlet">新規記事登録</a><br><br>

    <div style="background-color: #f0f0f0; padding: 15px; margin-bottom: 20px; border-radius: 5px;">
        <form action="./ArticleListServlet" method="GET">
            <label>キーワード検索：</label>
            <input type="text" name="keyword" placeholder="タイトルや本文で検索">
            <input type="submit" value="検索">
            <a href="./ArticleListServlet">リセット</a>
        </form>
    </div>
    <form action="./DeleteArticleServlet" method="POST">
        
        <% 
        List<Article> aList = (List<Article>)( request.getAttribute("articleList") ); 
        
        Map<Integer, Integer> likeMap = (Map<Integer, Integer>) request.getAttribute("likeMap");
        
        %>
        
        
        <%-- 検索結果が0件だった場合のメッセージ --%>
        <% if (aList == null || aList.isEmpty()) { %>
            <p>表示する記事がありません。</p>
        <% } else { %>

           <% for(Article a : aList){ %>
                <div style="border: 1px solid #ccc; padding: 10px; margin-bottom: 10px;">
                    <%-- 削除チェックボックス --%>
                    <input type="checkbox" name="articleIds" value="<%= a.getId() %>">
                    <strong>記事を削除する
                    
                    
                    
                    
                    
                    
                    
                    
                    
                    </strong><br>

                    <%-- 記事情報の表示 --%>
                    <label>タイトル：<br><%=a.getTitle()%></label> <br>
                    <label>本文：<br><%=a.getBody()%></label> <br>
                    <label>登録者：<br><%=a.getEditorId()%></label> <br>
                    
                    <% SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"); %>
                    <label>登録日時：<br><%=sdf.format( a.getEntryDatetime() )%></label> <br><br>

                    <%-- ★追加ここから：いいね機能 --%>
                    <div style="background-color: #fff0f5; display: inline-block; padding: 5px 10px; border-radius: 10px;">
                        <span style="color: red; font-size: 1.2em;">♥</span> 
                        <strong><%= (likeMap != null && likeMap.get(a.getId()) != null) ? likeMap.get(a.getId()) : 0 %></strong>
                        
                        <%-- いいねボタン（削除フォーム送信にならないよう、リンクで作成） --%>
                        <a href="./LikeServlet?id=<%= a.getId() %>" style="text-decoration: none; margin-left: 10px;">
                            <button type="button">いいね！</button>
                        </a>
                    </div>
                    <%-- ★追加ここまで --%>
                    <%-- ★閲覧履歴機能の追加 --%>
                    <div style="display: inline-block; margin-left: 10px;">
                        <a href="./ViewCountServlet?id=<%= a.getId() %>&title=<%= a.getTitle() %>" style="text-decoration: none;">
                            <button type="button" style="background-color: #e0f7fa; border: 1px solid #00acc1;">閲覧履歴に残す</button>
                            <%-- ★追加ここまで --%>
                        </a>
                    </div>
                </div>
            <% } %>

            <br>
            <input type="submit" value="選択した記事を一括削除する" 
                   onclick="return confirm('本当に削除してよろしいですか？');">
        <% } %>
    </form>
</body>
</html>