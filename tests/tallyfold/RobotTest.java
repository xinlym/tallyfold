package tallyfold;

import java.awt.*;
import java.awt.datatransfer.*;
import java.awt.event.*;
import java.io.File;
import java.nio.file.Files;
import java.util.Locale;
import java.util.concurrent.*;
import javax.imageio.ImageIO;
import javax.swing.*;
import static java.awt.event.KeyEvent.*;
import static tallyfold.Words.Key.*;

/** Run in a private Xvfb session. Images come directly from the screen. */
public final class RobotTest {
    private static Robot keys;
    private static Clipboard clipboard;
    private static JFrame frame;
    private static TallyFold app;
    private static File images;

    private static <T> T ui(Callable<T> operation) throws Exception {
        FutureTask<T> task = new FutureTask<>(operation);
        SwingUtilities.invokeAndWait(task);
        return task.get();
    }
    private static void check(boolean passed, String reason) {
        if (!passed) throw new AssertionError(reason);
    }
    private static void waitFor(Callable<Boolean> condition, String reason) throws Exception {
        for (int i=0; i<50; i++) {
            keys.waitForIdle();
            if (ui(condition)) return;
            keys.delay(50);
        }
        throw new AssertionError(reason);
    }
    private static void open(Locale locale, int index, Words words) throws Exception {
        ui(() -> {
            if (frame != null) frame.dispose();
            Locale.setDefault(locale);
            frame = TallyFold.open();
            app = (TallyFold)frame.getRootPane().getClientProperty("tallyfold");
            return null;
        });
        waitFor(app.expected::isFocusOwner,"Expected must have initial focus");
        check(ui(() -> app.words == words && app.language.getSelectedIndex()==index), "Language after restart");
        check(ui(() -> app.expected.getText().isEmpty() && app.received.getText().isEmpty()
                && app.ledger.getRowCount()==0),"Lists persisted");
    }
    private static void key(int key) {
        keys.keyPress(key);
        keys.keyRelease(key);
    }
    private static void shortcut(int key) {
        keys.keyPress(VK_CONTROL);
        key(key);
        keys.keyRelease(VK_CONTROL);
    }
    private static void tab(Component to) throws Exception {
        key(VK_TAB);
        waitFor(to::isFocusOwner,"Tab focus on " + to.getName());
    }
    private static void click(Component c) throws Exception {
        Point point = ui(() -> {
            Point p = c.getLocationOnScreen();
            p.translate(c.getWidth()/2,c.getHeight()/2);
            return p;
        });
        keys.mouseMove(point.x,point.y);
        keys.mousePress(InputEvent.BUTTON1_DOWN_MASK);
        keys.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
    }
    private static void paste(JTextArea area, String text) throws Exception {
        waitFor(area::isFocusOwner,"Paste target " + area.getName());
        clipboard.setContents(new StringSelection(text),null);
        shortcut(VK_A);
        if (text.isEmpty()) key(VK_BACK_SPACE);
        else shortcut(VK_V);
        waitFor(() -> area.getText().equals(text),"Paste failed");
    }
    private static void language(int index) throws Exception {
        click(app.language);
        waitFor(app.language::isPopupVisible,"Open language selector");
        key(VK_HOME);
        for (int i=0; i<index; i++) key(VK_DOWN);
        key(VK_ENTER);
        waitFor(() -> !app.language.isPopupVisible() && app.language.getSelectedIndex()==index,"Select language " + index);
    }
    private static void shot(String name) throws Exception {
        keys.waitForIdle();
        keys.delay(180);
        ImageIO.write(keys.createScreenCapture(ui(frame::getBounds)),"png",new File(images,name+".png"));
    }
    private static void copy(String lines) throws Exception {
        clipboard.setContents(new StringSelection("sentinel"),null);
        click(app.copy);
        waitFor(() -> app.status.getText().equals(app.words.text(COPIED)),"Copy feedback");
        check(lines.equals(clipboard.getData(DataFlavor.stringFlavor)),"Clipboard lines");
    }
    public static void main(String[] args) throws Exception {
        images = new File(args[0]).getAbsoluteFile();
        Files.createDirectories(images.toPath());
        File home = Files.createTempDirectory(images.toPath().getParent(),"robot-profile").toFile();
        System.setProperty("user.home", home.getAbsolutePath());
        System.setProperty("java.util.prefs.userRoot",home.getAbsolutePath());
        keys = new Robot();
        keys.setAutoDelay(32);
        clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        try {
            open(Locale.FRANCE,0,Words.EN);
            shot("empty");
            tab(app.received);
            tab(app.compare);
            key(VK_SPACE);
            waitFor(() -> app.status.getText().equals(Words.EN.text(BOTH_BLANK)),"Both blank");
            click(app.expected);
            String list = "Bolt\nBolt\nSeal\nSeal\nSeal\n007";
            paste(app.expected,list);
            tab(app.received);
            paste(app.received,"Bolt\nSeal\n007\nClip");
            tab(app.compare);
            key(VK_ENTER);
            waitFor(() -> app.matchedTotal.getText().equals("3") && app.missingTotal.getText().equals("3")
                    && app.extraTotal.getText().equals("1") && app.ledger.getRowCount()==2,"Unit counts");
            shot("example");
            copy("Bolt\nSeal\nSeal");
            keys.setAutoDelay(8);
            for (int i=0; i<11; i++) click(i%2==0 ? app.extra : app.missing);
            keys.setAutoDelay(32);
            waitFor(() -> app.extra.hasFocus() && app.extra.isSelected() && app.ledger.getRowCount()==1
                    && app.ledger.getValueAt(0,1).equals("Clip"),"Rapid filter changes");
            copy("Clip");
            for (int i : new int[]{1,2,3,4,0}) {
                language(i);
                Words words = Words.resolve(Words.id(i),Locale.FRANCE);
                check(ui(() -> app.compare.getText().equals(words.text(COMPARE)) && app.extra.isSelected()
                        && app.copy.getText().equals(words.text(COPY_EXTRA)) && app.ledger.getRowCount()==1
                        && app.expected.getText().equals(list)),"Language change lost state");
            }
            click(app.received);
            paste(app.received,"");
            check(ui(() -> app.ledger.getRowCount()==0 && !app.copy.isEnabled()),"Stale results");
            tab(app.compare);
            key(VK_SPACE);
            waitFor(() -> app.missingTotal.getText().equals("6"),"Empty received");
            click(app.expected);
            paste(app.expected,"");
            tab(app.received);
            String name = new String(new char[800]).replace((char)0,'Z');
            StringBuilder many = new StringBuilder(name);
            for (int i=0; i<120; i++) many.append('\n').append(i);
            paste(app.received,many.toString());
            tab(app.compare);
            key(VK_SPACE);
            waitFor(() -> app.extra.isSelected() && app.ledger.getRowCount()==121,"Empty expected");
            ui(() -> { frame.setSize(320,650); return null; });
            waitFor(() -> app.ledger.getRowHeight(0)>300 && app.ledger.getValueAt(0,1).equals(name),"Narrow wrapping");
            tab(app.missing);
            tab(app.extra);
            tab(app.copy);
            key(VK_SPACE);
            waitFor(() -> app.status.getText().equals(Words.EN.text(COPIED)),"Copy long names");
            check(many.toString().equals(clipboard.getData(DataFlavor.stringFlavor)),"Long text changed");
            tab(app.ledger);
            shortcut(VK_END);
            waitFor(() -> app.ledger.getVisibleRect().intersects(app.ledger.getCellRect(120,1,true)),"Last item unreachable");
            open(Locale.TAIWAN,0,Words.HANT);
            for (int i=1; i<=4; i++) {
                language(i);
                RestartTest.verify(home,i,Words.values()[i-1]);
                open(Locale.FRANCE,i,Words.values()[i-1]);
            }
            language(0);
            RestartTest.verify(home,0,Words.EN);
            open(Locale.JAPAN,0,Words.JA);
            open(Locale.CHINA,0,Words.HANS);
            open(Locale.FRANCE,0,Words.EN);
            System.out.println("RobotTest passed");
        } finally {
            if (frame != null) ui(() -> { frame.dispose(); return null; });
        }
    }
}
