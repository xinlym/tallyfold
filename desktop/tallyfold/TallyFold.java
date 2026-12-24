package tallyfold;

import java.awt.*;
import java.awt.datatransfer.*;
import java.util.Locale;
import java.util.Arrays;
import java.util.prefs.*;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.text.*;
import static tallyfold.Words.Key.*;

public final class TallyFold {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(TallyFold::open);
    }

    static JFrame open() {
        TallyFold app = new TallyFold(Toolkit.getDefaultToolkit().getSystemClipboard());
        JFrame frame = new JFrame("TallyFold");
        frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        frame.setIconImages(Arrays.asList(Theme.icon(16),Theme.icon(32),Theme.icon(128)));
        frame.setContentPane(app.page);
        frame.getRootPane().putClientProperty("tallyfold",app);
        frame.setFocusTraversalPolicy(app.traversal());
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        frame.setMinimumSize(new Dimension(320,360));
        frame.setSize(Math.min(960,screen.width),Math.min(800,screen.height));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        app.expected.requestFocusInWindow();
        return frame;
    }

    private FocusTraversalPolicy traversal() {
        Component[] order = {language,expected,received,compare,missing,extra,copy,ledger};
        return new FocusTraversalPolicy() {
            private Component step(Component from, int direction) {
                int index = Arrays.asList(order).indexOf(from);
                for (int i=0; i<order.length; i++) {
                    index = Math.floorMod(index + direction,order.length);
                    Component target = order[index];
                    if (target.isEnabled() && target.isFocusable()) return target;
                }
                return expected;
            }
            public Component getComponentAfter(Container root,Component from) { return step(from,1); }
            public Component getComponentBefore(Container root,Component from) { return step(from,-1); }
            public Component getFirstComponent(Container root) { return language; }
            public Component getLastComponent(Container root) { return step(language,-1); }
            public Component getDefaultComponent(Container root) { return expected; }
        };
    }

    final Slip slip = new Slip();
    Words words;
    private static final class Languages extends AbstractListModel<String> implements ComboBoxModel<String> {
        private String[] labels = Words.EN.choices();
        private int selected;
        public int getSize() { return labels.length; }
        public String getElementAt(int index) { return labels[index]; }
        public Object getSelectedItem() { return labels[selected]; }
        public void setSelectedItem(Object item) {
            int index = Arrays.asList(labels).indexOf(item);
            if (index >= 0 && selected != index) {
                selected = index;
                fireContentsChanged(this,-1,-1);
            }
        }
        void localize(Words words) {
            labels = words.choices();
            fireContentsChanged(this,0,0);
        }
    }
    private final Languages languages = new Languages();
    final JComboBox<String> language = new JComboBox<>(languages);
    final JLabel expectedLabel = new JLabel(), receivedLabel = new JLabel(), languageLabel = new JLabel();
    final JLabel matchedLabel = new JLabel(), missingLabel = new JLabel(), extraLabel = new JLabel();
    final JTextArea hint = new JTextArea();
    private boolean translating;
    private Preferences preferences;
    final JTextArea expected = new JTextArea(), received = new JTextArea(), status = new JTextArea();
    final JLabel matchedTotal = new JLabel(), missingTotal = new JLabel(), extraTotal = new JLabel();
    final JToggleButton missing = new JToggleButton(), extra = new JToggleButton();
    final JButton compare = new JButton(), copy = new JButton();
    final Ledger ledger = new Ledger();

    final JScrollPane page = new JScrollPane();
    final Surface surface;

    TallyFold(Clipboard clipboard) {
        surface = new Surface(this);
        missing.addActionListener(e -> select(false));
        extra.addActionListener(e -> select(true));
        copy.addActionListener(e -> {
            try {
                clipboard.setContents(new StringSelection(slip.copy()), null);
                slip.copied(true);
            } catch (IllegalStateException | SecurityException ex) {
                slip.copied(false);
            }
            feedback();
        });
        DocumentListener edits = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { edited(); }
            public void removeUpdate(DocumentEvent e) { edited(); }
            public void changedUpdate(DocumentEvent e) { edited(); }
            private void edited() {
                slip.edit(expected.getText(), received.getText());
                refresh();
            }
        };
        DocumentFilter limit = new DocumentFilter() {
            @Override public void insertString(FilterBypass fb, int at, String text, AttributeSet attrs)
                    throws BadLocationException {
                replace(fb, at, 0, text, attrs);
            }
            @Override public void replace(FilterBypass fb, int at, int len, String text, AttributeSet attrs)
                    throws BadLocationException {
                if (text != null && text.length() > Slip.LIMIT - fb.getDocument().getLength() + len) {
                    slip.reject();
                    refresh();
                } else fb.replace(at, len, text, attrs);
            }
        };
        ((AbstractDocument) expected.getDocument()).setDocumentFilter(limit);
        ((AbstractDocument) received.getDocument()).setDocumentFilter(limit);
        expected.getDocument().addDocumentListener(edits);
        received.getDocument().addDocumentListener(edits);
        compare.addActionListener(e -> {
            slip.compare();
            refresh();
        });
        String saved = "";
        try {
            preferences = Preferences.userRoot().node("com/xinlym/tallyfold");
            saved = preferences.get("language", "");
        } catch (SecurityException | IllegalStateException ignored) { }
        translate(Words.index(saved));
        language.addActionListener(e -> {
            if (translating || language.getSelectedIndex() < 0) return;
            int index = language.getSelectedIndex();
            translate(index);
            try {
                if (preferences == null) throw new IllegalStateException();
                preferences.put("language", Words.id(index));
                preferences.flush();
            } catch (BackingStoreException | SecurityException | IllegalStateException ex) {
                status.setText(words.text(SAVE_FAILED));
            }
        });
    }

    private void translate(int index) {
        translating = true;
        words = Words.resolve(Words.id(index), Locale.getDefault());
        languages.localize(words);
        language.setSelectedIndex(index);
        languageLabel.setText(words.text(LANGUAGE));
        hint.setText(words.text(HINT));
        expectedLabel.setText(words.text(EXPECTED));
        receivedLabel.setText(words.text(RECEIVED));
        compare.setText(words.text(COMPARE));
        matchedLabel.setText(words.text(MATCHED));
        missingLabel.setText(words.text(MISSING));
        extraLabel.setText(words.text(EXTRA));
        missing.setText(words.text(MISSING));
        extra.setText(words.text(EXTRA));
        ledger.getColumnModel().getColumn(0).setHeaderValue(words.text(QTY));
        ledger.getColumnModel().getColumn(1).setHeaderValue(words.text(ITEM));
        ledger.getTableHeader().repaint();
        refresh();
        translating = false;
    }

    private void select(boolean showExtra) {
        slip.select(showExtra);
        refresh();
    }

    private void feedback() {
        status.setText(words.text(slip.status()));
        boolean error = slip.status() == BOTH_BLANK || slip.status() == TOO_LONG || slip.status() == COPY_FAILED;
        status.setForeground(error ? new Color(0xA2191F) : Theme.MUTED);
        surface.revalidate();
    }

    private String total(int count) { return slip.ready() ? Integer.toString(count) : "—"; }
    private void refresh() {
        matchedTotal.setText(total(slip.matched()));
        missingTotal.setText(total(slip.missing()));
        extraTotal.setText(total(slip.extraCount()));
        feedback();
        missing.setSelected(!slip.extra());
        extra.setSelected(slip.extra());
        missing.setEnabled(slip.ready());
        extra.setEnabled(slip.ready());
        copy.setText(words.text(slip.extra() ? COPY_EXTRA : COPY_MISSING));
        ledger.updateRows(slip.rows());
        copy.setEnabled(ledger.getRowCount() > 0);
        ledger.getAccessibleContext().setAccessibleName(words.text(slip.extra() ? EXTRA : MISSING));
        surface.revalidate();
    }
}
