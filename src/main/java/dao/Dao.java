package dao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import beans.Article;
import beans.MyData;
import beans.User;

//DriverAccessorを継承
public class Dao extends DriverAccessor{

	//DBとのコネクションを入れる変数
	private Connection connection;


	public static final String UTF_8 = "UTF-8";
	public static final String MS932 = "MS932";

	public Dao(){
	}

	//ユーザidを入力すると，そのidを持つUserを返す
	public User getUserById(String id) {
		//返り値用Userを作成
		User user = new User();
		
		//コネクションを生成
		this.connection = this.createConnection();
		
		//Exceptionが発生するので，try-catch
		try{
			//SQL文の定義．?には，後で値を埋める．
			String sql = "select * from user where id = ?";
			//SQL文から，PreparedStatementを生成
			PreparedStatement stmt = this.connection.prepareStatement(sql);
			
			//SQL文の1個目の?に，文字列型のidを埋め込む．
			//SQLインジェクション攻撃への対策を自動で行ってくれる.
			stmt.setString(1, id);

			//SQL文を実行し，結果（ResultSet型）を受け取る．
			//結果があるタイプのSQL文（selectなど）はexecuteQuery()で実行し，そうでないもの(insertなど)はexecuteUpdate()で実行する．
			//executeUpdate()は，戻り値を受け取る必要はない．
			ResultSet rs = stmt.executeQuery();
			
			//rs,first() : 取得した結果の最初のレコードが存在するとtrue
			if(rs.first()){
				//結果rsから，"id"というカラムの値を取得し，userのIdにセット(カラム名は，mysqlからテーブル構造を参照)
				user.setId( rs.getString("id") );
				//rsから，"password"というカラムの値を取得し，userのpasswordにセット（以下，同様）
				user.setPassword( rs.getString("password") );
				user.setName( rs.getString("name") );
				user.setEntryDatetime( rs.getDate("entry_datetime") );
			}
			else{
				this.closeConnection(this.connection);
				return null;
			}

		}catch(SQLException e){
			this.closeConnection(this.connection);
			e.printStackTrace();
			return null;

		} finally {
			this.closeConnection(this.connection);
		}

		return user;
	}


	//Userを受け取り，DBに格納する
	public void insertUser(User user) {
		this.connection= this.createConnection();

		try{
			//SQL文を定義
			//?には後で値を入れる．now()は，現在時刻を返すmysqlの関数．
			String sql = "insert into user (id, password, name, entry_datetime) values(?, ?, ?, now())";
			//SQL文からPreparedStatementを生成
			PreparedStatement stmt = this.connection.prepareStatement(sql);

			//1個目の「?」に値をセット
			stmt.setString(1, user.getId() );
			//2個目の「?」に値をセット
			stmt.setString(2, user.getPassword());
			//3個目の「?」に値をセット
			stmt.setString(3, user.getName());

			//SQL文を実行
			stmt.executeUpdate();
			
			stmt.close();
			this.closeConnection(connection);
		}catch(SQLException e){
			this.closeConnection(connection);
			e.printStackTrace();
		} finally {
			this.closeConnection(connection);
		}
	}

	public Article getArticleById(int id) {
		Article article = new Article();
		this.connection = this.createConnection();
		try{
			String sql = "select * from article where id = ?";
			PreparedStatement stmt = this.connection.prepareStatement(sql);
			stmt.setInt(1, id);

			ResultSet rs = stmt.executeQuery();
			if(rs.first()){
				article.setId( rs.getInt("id") );
				article.setTitle( rs.getString("title") );
				article.setBody( rs.getString("body") );
				article.setEditorId( rs.getString("editor_id") );
				article.setEntryDatetime( rs.getTimestamp("entry_datetime") );
			}
			else{
				this.closeConnection(this.connection);
				return null;
			}

		}catch(SQLException e){
			this.closeConnection(this.connection);
			e.printStackTrace();
			return null;

		} finally {
			this.closeConnection(this.connection);
		}

		return article;
	}

	public Article getNewestArticleByEditorId(String editorId) {
		Article article = new Article();
		this.connection = this.createConnection();
		try{
			String sql = "select * from article where editor_id = ? order by entry_datetime desc";

			PreparedStatement stmt = this.connection.prepareStatement(sql);
			stmt.setString(1, editorId);

			ResultSet rs = stmt.executeQuery();
			if(rs.first()){
				article.setId( rs.getInt("id") );
				article.setTitle( rs.getString("title") );
				article.setBody( rs.getString("body") );
				article.setEditorId( rs.getString("editor_id") );
				article.setEntryDatetime( rs.getTimestamp("entry_datetime"));
			}
			else{
				this.closeConnection(this.connection);
				return null;
			}

		}catch(SQLException e){
			this.closeConnection(this.connection);
			e.printStackTrace();
			return null;

		} finally {
			this.closeConnection(this.connection);
		}

		return article;
	}


	public void insertArticle(Article article) {
		this.connection= this.createConnection();

		try{
			String sql = "insert into article (title, body, editor_id, entry_datetime) values(?, ?, ?, now())";
			PreparedStatement stmt = this.connection.prepareStatement(sql);

			stmt.setString(1, article.getTitle());
			stmt.setString(2, article.getBody());
			stmt.setString(3, article.getEditorId());

			stmt.executeUpdate();
			stmt.close();
			this.closeConnection(connection);
		}catch(SQLException e){
			this.closeConnection(connection);
			e.printStackTrace();
		} finally {
			this.closeConnection(connection);
		}
	}

	//すべての記事のリストを返す
	public List<Article> getArticleList() {
		this.connection= this.createConnection();
		
		//返り値用のリストを作成
		List<Article> articleList = new ArrayList<Article>();
		try{
			//SQL文：articleから全てのカラム，全てのデータを取得せよ．ただし，登録日時が降順（つまり，新しい順）になるように並べ替える
			String sql = "select * from article order by entry_datetime desc";
			//PreparedStatementを生成
			PreparedStatement stmt = this.connection.prepareStatement(sql);
			//SQL文を実行
			ResultSet rs = stmt.executeQuery();

			//1件以上の結果が存在するかチェック
			if(rs.first()){
				do{
					//DBから取得した値を引数としてArticleを作成
					Article s = new Article( rs.getInt("id"), rs.getString("title"), rs.getString("body"), rs.getString("editor_id"), rs.getTimestamp("entry_datetime") );
					//返り値用リストに追加
					articleList.add(s);
				}while(rs.next()); //最後の1件まで繰り返す
			}

		}catch(SQLException e){
			this.closeConnection(connection);
			e.printStackTrace();

		} finally {
			this.closeConnection(connection);
		}

		return articleList;
	}
	
	//Userを受け取り，同一userIdのデータをアップデートする
	public void updateUser(User user) {
		this.connection= this.createConnection();

		try{
			//SQL文を定義
			//?には後で値を入れる．
			String sql = "update user set password=?, name=? where id=?";
			//SQL文からPreparedStatementを生成
			PreparedStatement stmt = this.connection.prepareStatement(sql);

			//1個目の「?」に値をセット
			stmt.setString(1, user.getPassword() );
			//2個目の「?」に値をセット
			stmt.setString(2, user.getName());
			//3個目の「?」に値をセット
			stmt.setString(3, user.getId());

			//SQL文を実行
			stmt.executeUpdate();
			
			stmt.close();
			this.closeConnection(connection);
		}catch(SQLException e){
			this.closeConnection(connection);
			e.printStackTrace();
		} finally {
			this.closeConnection(connection);
		}
	}
	
	
	
	
	
	
	//自作部分1
//	public void insertMyData(String data) {
//		this.connection= this.createConnection();
//
//		try{
//			String sql = "insert into mydata (data, entry_datetime) values(?, now())";
//			PreparedStatement stmt = this.connection.prepareStatement(sql);
//
//			stmt.setString(1, data);
//			
//			stmt.executeUpdate();
//			stmt.close();
//		}catch(SQLException e){
//			this.closeConnection(connection);
//			e.printStackTrace();
//		} finally {
//			this.closeConnection(connection);
//		}
//	}

	//自作部分2
	public void insertMyData(String data,String data2) {
		this.connection= this.createConnection();

		try{
			String sql = "insert into mydata (data,data2 entry_datetime) values(?,?, now())";
			PreparedStatement stmt = this.connection.prepareStatement(sql);

			stmt.setString(1, data);
			stmt.setString(2,data2);
			
			stmt.executeUpdate();
			stmt.close();
		}catch(SQLException e){
			this.closeConnection(connection);
			e.printStackTrace();
		} finally {
			this.closeConnection(connection);
		}
	}
	
	
	//すべてのMyDataのリストを返す
		public List<MyData> getMyDataList() {
			this.connection= this.createConnection();
			
			//返り値用のリストを作成
			List<MyData> MyDataList = new ArrayList<MyData>();
			try{
				//SQL文：articleから全てのカラム，全てのデータを取得せよ．ただし，登録日時が降順（つまり，新しい順）になるように並べ替える
				String sql = "select * from mydata order by entry_datetime desc";
				//PreparedStatementを生成
				PreparedStatement stmt = this.connection.prepareStatement(sql);
				//SQL文を実行
				ResultSet rs = stmt.executeQuery();

				//1件以上の結果が存在するかチェック
				if(rs.first()){
					do{
						//DBから取得した値を引数としてMyDataを作成
						MyData md = new MyData( rs.getInt("id"), rs.getString("data"), rs.getString("data2"), rs.getTimestamp("entry_datetime") );
						//返り値用リストに追加
						MyDataList.add(md);
					}while(rs.next()); //最後の1件まで繰り返す
				}

			}catch(SQLException e){
				this.closeConnection(connection);
				e.printStackTrace();

			} finally {
				this.closeConnection(connection);
			}

			return MyDataList;
		}
		
		
		
	//指定した複数の記事を削除するメソッド
	public void deleteArticles(String[] ids) {
		if (ids == null || ids.length == 0) return;

		this.connection = this.createConnection();
		try {
			//削除用のSQL
			String sql = "DELETE FROM article WHERE id = ?";
			PreparedStatement stmt = this.connection.prepareStatement(sql);

			for (String id : ids) {
				//文字列のIDを数値(int)に変換してセット
				stmt.setInt(1, Integer.parseInt(id));
				//実行
				stmt.executeUpdate();
			}
			
			stmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			this.closeConnection(this.connection);
		}
	}
	
	// 指定したキーワードで記事を検索するメソッド
	public List<Article> searchArticles(String keyword) {
		this.connection = this.createConnection();
		List<Article> articleList = new ArrayList<Article>();
		
		try {
			// LIKE演算子を使用して、タイトルにキーワードが含まれるものを検索
			// %キーワード% とすることで部分一致になります
			String sql = "SELECT * FROM article WHERE title LIKE ? OR body LIKE ? ORDER BY entry_datetime DESC";
			PreparedStatement stmt = this.connection.prepareStatement(sql);
			
			// % でキーワードを囲む
			String searchWord = "%" + keyword + "%";
			stmt.setString(1, searchWord);
			stmt.setString(2, searchWord);
			
			ResultSet rs = stmt.executeQuery();

			if (rs.first()) {
				do {
					Article a = new Article(
						rs.getInt("id"),
						rs.getString("title"),
						rs.getString("body"),
						rs.getString("editor_id"),
						rs.getTimestamp("entry_datetime")
					);
					articleList.add(a);
				} while (rs.next());
			}
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			this.closeConnection(connection);
		}
		return articleList;
	}
	
// 記事のいいね数を1増やすメソッド
	public void addLike(int articleId) {
		Connection con = null;
		PreparedStatement ps = null;
		
		try {
			// DB接続
			DriverAccessor da = new DriverAccessor();
			con = da.createConnection();
			
			// いいね数を+1するSQL
			String sql = "UPDATE article SET likes = likes + 1 WHERE id = ?";
			
			ps = con.prepareStatement(sql);
			ps.setInt(1, articleId);
			
			// SQL実行
			ps.executeUpdate();
			
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			// 接続を切る
			closeConnection(con);
		}
	}
	
	// 記事IDといいね数のペアをすべて取得するメソッド
	public Map<Integer, Integer> getLikeCounts() {
		Map<Integer, Integer> map = new HashMap<>();
		Connection con = null;
		PreparedStatement ps = null;
		ResultSet rs = null;

		try {
			DriverAccessor da = new DriverAccessor();
			con = da.createConnection();
			
			// 全記事のIDといいね数を取得
			String sql = "SELECT id, likes FROM article";
			ps = con.prepareStatement(sql);
			rs = ps.executeQuery();
			
			while(rs.next()) {
				// Mapに「ID」と「いいね数」をペアで入れる
				map.put(rs.getInt("id"), rs.getInt("likes"));
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				if (rs != null) rs.close();
				if (ps != null) ps.close();
				if (con != null) con.close();
			} catch (Exception e) {}
		}
		return map;
	}
	
	// 指定したキーワードで記事のタイトルまたは本文を絞り込み検索する
	  public List<Article> getArticleListByKeyword(String keyword) {
	    this.connection = this.createConnection();
	    List<Article> articleList = new ArrayList<Article>();
	    
	    try {
	      // LIKE演算子を使用して、タイトルまたは本文にキーワードが含まれるものを検索
	      // 日時の降順（新しい順）で取得
	      String sql = "SELECT * FROM article WHERE title LIKE ? OR body LIKE ? ORDER BY entry_datetime DESC";
	      PreparedStatement stmt = this.connection.prepareStatement(sql);
	      
	      // % でキーワードを囲むことで部分一致検索にする
	      String searchWord = "%" + keyword + "%";
	      stmt.setString(1, searchWord);
	      stmt.setString(2, searchWord);
	      
	      ResultSet rs = stmt.executeQuery();

	      // 結果が存在する場合、リストに追加していく
	      if (rs.first()) {
	        do {
	          Article a = new Article(
	            rs.getInt("id"), 
	            rs.getString("title"), 
	            rs.getString("body"), 
	            rs.getString("editor_id"), 
	            rs.getTimestamp("entry_datetime")
	          );
	          articleList.add(a);
	        } while (rs.next());
	      }
	    } catch (SQLException e) {
	      e.printStackTrace();
	    } finally {
	      this.closeConnection(this.connection);
	    }
	    return articleList;
	  }
}



