package tallyfold;

import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.*;

/** Packaging and platform wiring checks. These do not simulate an Android device. */
public class AndroidCheck {
    private static String read(String path) throws Exception {
        return new String(Files.readAllBytes(Paths.get(path)), StandardCharsets.UTF_8);
    }
    public static void main(String[] args) throws Exception {
        Document manifest = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                .parse("android/AndroidManifest.xml");
        assert manifest.getDocumentElement().getAttribute("package").equals("com.xinlym.tallyfold");
        Element sdk = (Element)manifest.getElementsByTagName("uses-sdk").item(0);
        assert sdk.getAttribute("android:minSdkVersion").equals("26");
        assert sdk.getAttribute("android:targetSdkVersion").equals("36");
        assert manifest.getElementsByTagName("uses-permission").getLength() == 0;
        Element activity = (Element)manifest.getElementsByTagName("activity").item(0);
        assert android.app.Activity.class.isAssignableFrom(Class.forName(activity.getAttribute("android:name"),false,AndroidCheck.class.getClassLoader()));
        String code = read("android/src/tallyfold/MainActivity.java");
        assert code.contains("setSaveEnabled(false)") && code.contains("setImportantForAutofill");
        assert code.contains("IME_FLAG_NO_PERSONALIZED_LEARNING");
        assert code.contains("setOnApplyWindowInsetsListener") && code.contains("setBackgroundColor(WHITE)");
        assert read("android/res/values/styles.xml").contains("#FFFFFF");
        assert !code.contains("smoothScroll") && code.contains("setStateListAnimator(null)");
        assert code.contains("Slip.LIMIT") && code.contains("slip.reject()") && code.contains("slip.edit(");
        assert code.contains("slip.compare()") && code.contains("slip.select(") && code.contains("slip.copy()");
        assert code.contains("Typeface.MONOSPACE") && code.contains("setMinHeight(dp(48))");
        assert code.contains("screenWidthDp") && code.contains("state_focused");
assert code.contains("setMinLines(2)") && code.contains("setTextColor") && code.contains("state_enabled");
        assert code.contains("setOnFocusChangeListener") && code.contains("requestRectangleOnScreen");
        assert code.contains("setBreakStrategy") && code.contains("state_pressed");
    }
}
