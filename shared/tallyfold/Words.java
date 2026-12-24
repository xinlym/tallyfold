package tallyfold;

import java.util.Locale;

public enum Words {
    EN, HANS, HANT, JA;

    private static final String[] IDS = {"", "en", "zh-Hans", "zh-Hant", "ja"};

    public static String id(int index) { return IDS[index]; }
    public static int index(String id) {
        for (int i = 1; i < IDS.length; i++) if (IDS[i].equals(id)) return i;
        return 0;
    }

    public static Words resolve(String id, Locale system) {
        int override = index(id);
        if (override != 0) return values()[override - 1];
        if ("ja".equals(system.getLanguage())) return JA;
        if (!"zh".equals(system.getLanguage())) return EN;
        if ("Hans".equals(system.getScript())) return HANS;
        String region = system.getCountry();
        return "Hant".equals(system.getScript()) || "TW".equals(region)
                || "HK".equals(region) || "MO".equals(region) ? HANT : HANS;
    }

    public enum Key {
        AUTO("Automatic", "跟随系统", "跟隨系統", "システム設定"),
        LANGUAGE("Language", "语言", "語言", "言語"),
        HINT("One item per line. Repeat items for each unit. Case matters.",
             "每行一件，多件请重复输入。区分大小写。", "每行一件，多件請重複輸入。區分大小寫。",
             "1 行に 1 点ずつ、数量分だけ入力します。大文字と小文字を区別します。"),
        EXPECTED("Expected", "应收", "應收", "入荷予定"),
        RECEIVED("Received", "实收", "實收", "入荷実績"),
        COMPARE("Compare", "对比", "比對", "照合"),
        MATCHED("Matched", "相符", "相符", "一致"),
        MISSING("Missing", "缺少", "短缺", "不足"),
        EXTRA("Extra", "多出", "多出", "超過"),
        COPY_MISSING("Copy missing", "复制缺少项", "複製短缺項目", "不足分をコピー"),
        COPY_EXTRA("Copy extra", "复制多出项", "複製多出項目", "超過分をコピー"),
        QTY("Qty", "数量", "數量", "数量"),
        ITEM("Item", "物品", "品項", "品名"),
        READY("Compare the lists to see differences.", "对比清单即可查看差异。", "比對清單即可查看差異。", "照合すると差異が表示されます。"),
        BOTH_BLANK("Enter an item in either list.", "请在任一清单中输入物品。", "請在任一清單中輸入品項。", "どちらかのリストに品名を入力してください。"),
        TOO_LONG("Edit each list to stay within 50,000 characters.", "请修改清单，每份限 50,000 个字符。", "請修改清單，每份限 50,000 個字元。", "各リストを 50,000 文字以内に編集してください。"),
        ALL_MATCH("All items match.", "全部相符。", "全部相符。", "すべて一致しました。"),
        NONE_MISSING("No missing items.", "没有缺少的物品。", "沒有短缺的品項。", "不足はありません。"),
        NONE_EXTRA("No extra items.", "没有多出的物品。", "沒有多出的品項。", "超過はありません。"),
        DIFFERENCES("Discrepancies", "差异明细", "差異明細", "差異の内訳"),
        COPIED("Copied to clipboard.", "已复制到剪贴板。", "已複製到剪貼簿。", "クリップボードにコピーしました。"),
        COPY_FAILED("Clipboard unavailable. Try copying again.", "剪贴板不可用，请重新复制。", "剪貼簿無法使用，請重新複製。", "コピーできません。もう一度お試しください。"),
        SAVE_FAILED("Language not saved. Check settings access.", "语言未保存，请检查设置权限。", "語言未儲存，請檢查設定權限。", "言語を保存できません。書き込み権限を確認してください。");

        private final String[] translations;
        Key(String en, String hans, String hant, String ja) {
            translations = new String[]{en, hans, hant, ja};
        }
    }

    public String text(Key key) { return key.translations[ordinal()]; }

    public String[] choices() {
        return new String[]{text(Key.AUTO), "English", "简体中文", "繁體中文", "日本語"};
    }
}
