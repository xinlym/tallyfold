package tallyfold;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import static tallyfold.Theme.*;

/** The viewport supplies the width. Only the editor pair and action rows reflow. */
final class Surface extends JPanel implements Scrollable {
    private final TallyFold ui;
    private final JLabel title = new JLabel("TallyFold");
    private final JScrollPane left, right, results;

    Surface(TallyFold app) {
        super(null);
        ui = app;
        setBackground(WHITE);
        app.page.setName("page");
        app.page.getViewport().setBackground(WHITE);
        app.page.getVerticalScrollBar().setUnitIncrement(24);
        app.page.setBackground(WHITE);
        app.expected.setName("expected");
        app.received.setName("received");
        app.status.setName("status");
        app.compare.setName("compare");
        app.copy.setName("copy");
        app.missing.setName("missing");
        app.extra.setName("extra");
        app.matchedTotal.setName("matchedTotal");
        app.missingTotal.setName("missingTotal");
        app.extraTotal.setName("extraTotal");
        app.ledger.setName("ledger");
        app.language.setName("language");
        title.setIcon(new ImageIcon(icon(32)));
        title.setIconTextGap(12);
        title.setFont(BOLD.deriveFont(22f));
        title.setForeground(INK);
        for (JLabel label : new JLabel[]{app.expectedLabel, app.receivedLabel, app.languageLabel}) {
            label.setFont(label == app.languageLabel ? BODY : BOLD);
            label.setForeground(INK);
        }
        for (JLabel label : new JLabel[]{app.matchedLabel, app.missingLabel, app.extraLabel}) {
            label.setFont(BODY);
            label.setForeground(MUTED);
            label.setBorder(BorderFactory.createMatteBorder(1,0,0,0,EDGE));
        }
        for (JLabel total : new JLabel[]{app.matchedTotal, app.missingTotal, app.extraTotal}) {
            total.setFont(NUMBER);
            total.setForeground(INK);
            total.setBorder(BorderFactory.createMatteBorder(0,0,1,0,LINE));
        }
        button(app.compare,true);
        button(app.missing,false);
        button(app.extra,false);
        button(app.copy,false);
        language(app.language);
        app.ledger.getTableHeader().setReorderingAllowed(false);
        app.page.setViewportView(this);
        app.page.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        app.page.setBorder(null);
        app.languageLabel.setLabelFor(app.language);
        left = field(app.expectedLabel, app.expected);
        right = field(app.receivedLabel, app.received);
        results = new JScrollPane(app.ledger);
        results.setBorder(new EmptyBorder(2,2,2,2));
        app.ledger.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) { results.setBorder(BorderFactory.createLineBorder(BLUE,2)); }
            public void focusLost(FocusEvent e) { results.setBorder(new EmptyBorder(2,2,2,2)); }
        });
        for (int direction: new int[]{0,1}) app.ledger.setFocusTraversalKeys(direction,
                KeyboardFocusManager.getCurrentKeyboardFocusManager().getDefaultFocusTraversalKeys(direction));
        for (JComponent control : new JComponent[]{app.language,app.expected,app.received,app.compare,
                app.missing,app.extra,app.copy,app.ledger}) {
            control.addFocusListener(new FocusAdapter() {
                public void focusGained(FocusEvent e) {
                    Component target = control == app.expected ? left : control == app.received ? right
                            : control == app.ledger ? results : control;
                    Rectangle area = target.getBounds();
                    area.grow(0,8);
                    scrollRectToVisible(area);
                }
            });
        }
        results.setColumnHeaderView(app.ledger.getTableHeader());
        results.getViewport().setBackground(WHITE);
        results.getVerticalScrollBar().setUnitIncrement(24);
        for (JComponent component : new JComponent[]{title, app.languageLabel, app.language, app.hint,
                app.expectedLabel, left, app.receivedLabel, right, app.compare, app.status,
                app.matchedLabel, app.matchedTotal, app.missingLabel, app.missingTotal,
                app.extraLabel, app.extraTotal, app.missing, app.extra, app.copy, results}) add(component);
        for (JTextArea text : new JTextArea[]{app.hint, app.status}) {
            text.setFont(BODY);
            text.setForeground(MUTED);
            text.setBackground(WHITE);
            text.setBorder(null);
            text.setLineWrap(true);
            text.setWrapStyleWord(true);
            text.setEditable(false);
            text.setFocusable(false);
        }
    }

    private JScrollPane field(JLabel label, JTextArea editor) {
        label.setLabelFor(editor);
        editor.setLineWrap(true);
        editor.setWrapStyleWord(true);
        for (int direction : new int[]{KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS,
                KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS}) {
            editor.setFocusTraversalKeys(direction,
                    KeyboardFocusManager.getCurrentKeyboardFocusManager().getDefaultFocusTraversalKeys(direction));
        }
        JScrollPane scroll = new JScrollPane(editor);
        Theme.field(editor,scroll);
        editor.setBorder(BorderFactory.createEmptyBorder(10,14,10,14));
        editor.setTabSize(4);
        scroll.getViewport().setBackground(FIELD);
        return scroll;
    }

    private static int textHeight(JTextArea text, int width) {
        javax.swing.text.View view = text.getUI().getRootView(text);
        view.setSize(width, Integer.MAX_VALUE);
        return Math.max(24, (int)Math.ceil(view.getPreferredSpan(javax.swing.text.View.Y_AXIS)));
    }

    private int arrange(int width, boolean place) {
        int margin = width >= 640 ? 32 : 16;
        int w = Math.min(1120, width - margin * 2);
        int x = (width - w) / 2, end = x+w;
        boolean paired = w >= 560;
        int y = 16;
        if (place) title.setBounds(x,y,192,48);
        if (w < 448) y += 56;
        if (place) {
            ui.languageLabel.setBounds(end-248,y,88,48);
            ui.language.setBounds(end-160,y,160,48);
        }
        y += 64;
        int hintHeight = textHeight(ui.hint,w);
        if (place) ui.hint.setBounds(x,y,w,hintHeight);
        y += hintHeight+16;
        int column = paired ? (w-24)/2 : w;
        int editorHeight = paired ? 176 : 128;
        if (place) {
            ui.expectedLabel.setBounds(x,y,column,24);
            left.setBounds(x,y+32,column,editorHeight);
        }
        if (!paired) y += editorHeight+48;
        if (place) {
            ui.receivedLabel.setBounds(end-column,y,column,24);
            right.setBounds(end-column,y+32,column,editorHeight);
        }
        y += 48+editorHeight;
        if (place) ui.compare.setBounds(x,y,paired ? 176 : w,48);
        int statusWidth = paired ? w-200 : w;
        int sh = Math.max(paired ? 24 : 48, textHeight(ui.status,statusWidth));
        if (place) ui.status.setBounds(paired ? x+200 : x,paired ? y+(48-sh)/2 : y+64,statusWidth,sh);
        y += paired ? 72 : 80+sh;
        JLabel[] labels = {ui.matchedLabel, ui.missingLabel, ui.extraLabel};
        JLabel[] totals = {ui.matchedTotal, ui.missingTotal, ui.extraTotal};
        if (place) for (int i=0; i<3; i++) {
            int offset = x + w*i/3;
            labels[i].setBounds(offset,y,w/3,40);
            totals[i].setBounds(offset,y+40,w/3,48);
        }
        y += 104;
        int filter = paired ? 128 : w/2;
        if (place) {
            ui.missing.setBounds(x,y,filter,48);
            ui.extra.setBounds(x+filter,y,filter,48);
        }
        if (!paired) y += 56;
        if (place) ui.copy.setBounds(paired ? end-176 : x,y,paired ? 176 : w,48);
        y += 64;
        int height = Math.max(168, ui.page.getViewport().getHeight()-y-24);
        if (place) results.setBounds(x,y,w,height);
        return y+height+24;
    }

    public void doLayout() { arrange(getWidth(),true); }
    public Dimension getPreferredSize() {
        int width = Math.max(280, ui.page.getViewport().getWidth());
        return new Dimension(width,arrange(width,false));
    }
    public Dimension getPreferredScrollableViewportSize() { return new Dimension(960,800); }
    public boolean getScrollableTracksViewportWidth() { return true; }
    public boolean getScrollableTracksViewportHeight() { return false; }
    public int getScrollableUnitIncrement(Rectangle r, int orientation, int direction) { return 24; }
    public int getScrollableBlockIncrement(Rectangle r, int orientation, int direction) { return Math.max(48,r.height-48); }
}
