package tallyfold;

import java.awt.*;
import java.awt.datatransfer.*;
import java.util.Locale;
import javax.swing.*;
import static tallyfold.Words.Key.*;

public class SwingTest {
    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.FRANCE);
        System.setProperty("java.util.prefs.userRoot",java.nio.file.Files.createTempDirectory("swing-profile").toString());
        SwingUtilities.invokeAndWait(SwingTest::check);
    }

    private static void check() {
        Clipboard clipboard = new Clipboard("test");
        TallyFold app = new TallyFold(clipboard);
        assert !app.copy.isEnabled() && app.status.getText().equals(Words.EN.text(READY));
        app.compare.doClick(0);
        assert app.status.getText().equals(Words.EN.text(BOTH_BLANK));
        app.expected.setText("Bolt\nBolt\nSeal\nSeal\nSeal\n007");
        app.received.setText("Bolt\nSeal\n007\nClip");
        app.compare.doClick(0);
        assert app.matchedTotal.getText().equals("3") && app.missingTotal.getText().equals("3");
        assert app.extraTotal.getText().equals("1") && app.ledger.getRowCount() == 2;
        assert app.ledger.getValueAt(1,1).equals("Seal") && app.ledger.getValueAt(1,0).toString().equals("2");
        app.expected.append("x");
        assert app.ledger.getRowCount() == 0 && !app.copy.isEnabled() && app.matchedTotal.getText().equals("—");

        app.expected.setText("Bolt\nBolt\nSeal\nSeal\nSeal\n007");
        app.compare.doClick(0);
        for (int i = 0; i < 9; i++) {
            (i % 2 == 0 ? app.extra : app.missing).doClick(0);
            assert app.ledger.getRowCount() == (i % 2 == 0 ? 1 : 2);
            app.copy.doClick(0);
            try {
                assert clipboard.getData(DataFlavor.stringFlavor).equals(i % 2 == 0 ? "Clip" : "Bolt\nSeal\nSeal");
            } catch (Exception e) { throw new AssertionError(e); }
            assert app.status.getText().equals(Words.EN.text(COPIED));
        }
        TallyFold busy = new TallyFold(new Clipboard("busy") {
            public void setContents(Transferable c, ClipboardOwner o) { throw new IllegalStateException(); }
        });
        busy.expected.setText("One");
        busy.compare.doClick(0);
        busy.copy.doClick(0);
        assert busy.status.getText().equals(Words.EN.text(COPY_FAILED));

        app.expected.selectAll();
        app.expected.replaceSelection(new String(new char[Slip.LIMIT+1]));
        assert app.expected.getText().startsWith("Bolt") && !app.copy.isEnabled();
        app.compare.doClick(0);
        assert app.status.getText().equals(Words.EN.text(TOO_LONG));
        app.expected.setText("A");
        app.compare.doClick(0);
        assert app.missingTotal.getText().equals("1");

        app.extra.doClick(0);
        ComboBoxModel<String> menu = app.language.getModel();
        for (int i : new int[]{4, 1, 3, 2, 0}) {
            app.language.setSelectedIndex(i);
            Words selected = Words.resolve(Words.id(i), Locale.FRANCE);
            assert app.compare.getText().equals(selected.text(COMPARE));
            assert app.language.getModel() == menu : "Keyboard navigation replaced the open menu";
            assert menu.getElementAt(0).equals(selected.text(AUTO));
            assert app.extra.isSelected() && app.received.getText().endsWith("Clip");
            assert app.copy.getText().equals(selected.text(COPY_EXTRA));
            TallyFold reopened = new TallyFold(clipboard);
            assert reopened.language.getSelectedIndex() == i && reopened.words == selected;
            assert reopened.expected.getText().isEmpty() && reopened.received.getText().isEmpty();
        }

        assert Color.WHITE.equals(app.surface.getBackground());
        assert app.compare.getBackground().equals(new Color(0x0F62FE));
        assert app.expected.getFont().getSize() == 16 && app.matchedTotal.getFont().getFamily().equals(Font.MONOSPACED);
        assert app.copy.getName().equals("copy") && app.expected.getName().equals("expected");
        assert app.language.getAccessibleContext().getAccessibleName().equals("Language");
        assert app.ledger.getTableHeader().getReorderingAllowed() == false;
        assert !app.compare.isRolloverEnabled();
        for (int width : new int[]{960,320}) {
            app.page.setSize(width,800);
            for (int i=0; i<4; i++) layout(app.page);
            Rectangle controls = app.copy.getBounds();
            app.extra.doClick(0);
            for (int i=0; i<4; i++) layout(app.page);
            assert controls.equals(app.copy.getBounds()) : "Filter shifted copy button";
            Rectangle before = app.status.getBounds();
            app.surface.getPreferredSize();
            assert before.equals(app.status.getBounds());
            Rectangle a = SwingUtilities.convertRectangle(app.expected.getParent(), app.expected.getBounds(), app.page);
            Rectangle b = SwingUtilities.convertRectangle(app.received.getParent(), app.received.getBounds(), app.page);
            assert width > 600 ? a.y == b.y && a.x < b.x : a.y < b.y && a.x == b.x;
            assert app.compare.getHeight() >= 48 && app.language.getHeight() >= 48;
            assert app.copy.getWidth() >= app.copy.getPreferredSize().width;
            assert app.expectedLabel.getLabelFor() == app.expected;
            assert app.expected.getFocusTraversalKeys(0).contains(KeyStroke.getKeyStroke("TAB"));
            assert app.page.getViewport().getViewSize().width <= width;
        }
        app.expected.setText("");
        app.received.setText("");
        for (int i=0; i<4; i++) layout(app.page);
        int filterTop = app.missing.getY();
        app.compare.doClick(0);
        for (int i=0; i<4; i++) layout(app.page);
        assert filterTop == app.missing.getY() : "Status moved actions";
        String longName = "<html>" + new String(new char[2500]).replace((char)0,'X');
        app.expected.setText(longName);
        app.received.setText("");
        app.compare.doClick(0);
        for (int i=0; i<4; i++) layout(app.page);
        assert app.ledger.getValueAt(0,1).equals(longName) && app.ledger.getRowHeight(0) > 1000;
        assert app.ledger.prepareRenderer(app.ledger.getCellRenderer(0,1),0,1) instanceof JTextArea;
    }

    private static void layout(Container c) {
        c.doLayout();
        for (Component child : c.getComponents()) if (child instanceof Container) layout((Container) child);
    }
}
