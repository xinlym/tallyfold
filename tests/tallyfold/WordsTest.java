package tallyfold;

import java.util.Locale;
import static tallyfold.Words.*;

public class WordsTest {
    public static void main(String[] args) {
        assert resolve("", Locale.FRANCE) == EN;
        assert resolve(null, Locale.JAPAN) == JA;
        assert resolve("bad", Locale.CHINA) == HANS;
        for (String tag : new String[]{"zh-TW", "zh-HK", "zh-MO", "zh-Hant-CN"})
            assert resolve("", Locale.forLanguageTag(tag)) == HANT;
        assert resolve("", Locale.forLanguageTag("zh-Hans-TW")) == HANS;
        for (int i=1; i<=4; i++) {
            assert index(id(i)) == i;
            assert resolve(id(i), Locale.JAPAN) == values()[i-1];
        }
        assert index(null) == 0 && id(0).isEmpty();
        for (Words language : values()) {
            assert language.choices().length == 5;
            for (Key key : Key.values()) {
                String text = language.text(key);
                assert !text.trim().isEmpty();
                assert language == EN || !text.equals(EN.text(key)) : key;
            }
        }
        assert EN.text(Key.COMPARE).equals("Compare");
        assert HANS.text(Key.COMPARE).equals("对比");
        assert HANT.text(Key.COMPARE).equals("比對");
        assert JA.text(Key.COMPARE).equals("照合");
    }
}
