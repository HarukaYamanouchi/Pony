package servlet;

import java.util.HashMap;
import java.util.Map;

public class LikeMap {
    // 記事ごとのいいね数を保存する「共有の箱」（staticなMap）
    private static Map<Integer, Integer> counts = new HashMap<>();

    // いいね数を取得する
    public static int get(int articleId) {
        if (counts.containsKey(articleId)) {
            return counts.get(articleId);
        } else {
            return 0; // まだいいねがない場合は0を返す
        }
    }

    // いいねを追加する
    public static void add(int articleId) {
        int current = get(articleId);
        counts.put(articleId, current + 1);
    }
    
    // 全部のいいねデータを返す（一覧画面用）
    public static Map<Integer, Integer> getAll() {
        return counts;
    }
}