package tallyfold;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.*;

final class Theme {
    static final Color INK = new Color(0x16191D), MUTED = new Color(0x4D5358), FIELD = new Color(0xF2F4F8),
            LINE = new Color(0xDDE1E6), EDGE = new Color(0x697077), BLUE = new Color(0x0F62FE),
            DARK = new Color(0x0043CE), LIGHT = new Color(0xE5EFFF), WHITE = Color.WHITE;
    static final Font BODY = new Font(Font.SANS_SERIF, Font.PLAIN, 16), BOLD = BODY.deriveFont(Font.BOLD),
            NUMBER = new Font(Font.MONOSPACED, Font.BOLD, 26);

    static BufferedImage icon(int size) {
        BufferedImage icon = new BufferedImage(size,size,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = icon.createGraphics();
        g.scale(size/32.0, size/32.0);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(BLUE);
        g.fillRect(0,0,32,32);
        g.setColor(WHITE);
        for (int x = 6; x < 26; x += 6) g.fillRect(x,7,2,18);
        g.setStroke(new BasicStroke(2));
        g.drawLine(5,21,27,11);
        g.dispose();
        return icon;
    }

    static void field(JComponent input, JComponent frame) {
        input.setBackground(FIELD);
        input.setForeground(INK);
        input.setFont(BODY);
        frame.setBorder(new AbstractBorder() {
            public Insets getBorderInsets(Component c, Insets insets) {
                insets.set(2,2,2,2);
                return insets;
            }
            public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
                g.setColor(FIELD);
                g.drawRect(x,y,w-1,h-1);
                g.drawRect(x+1,y+1,w-3,h-3);
                if (input.hasFocus()) {
                    g.setColor(BLUE);
                    g.drawRect(x,y,w-1,h-1);
                    g.drawRect(x+1,y+1,w-3,h-3);
                } else {
                    g.setColor(EDGE);
                    g.fillRect(x,y+h-1,w,1);
                }
            }
        });
        input.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) { frame.repaint(); }
            public void focusLost(FocusEvent e) { frame.repaint(); }
        });
    }

    static void button(AbstractButton button, boolean primary) {
        boolean filter = button instanceof JToggleButton;
        button.setUI(new BasicButtonUI() {
            @Override public void paint(Graphics g, JComponent c) {
                boolean active = button.isSelected() && button.isEnabled();
                boolean down = button.getModel().isPressed() && button.getModel().isArmed();
                int w = c.getWidth(), h = c.getHeight();
                g.setColor(primary ? (down ? DARK : BLUE) : down ? LINE : active ? LIGHT : WHITE);
                g.fillRect(0,0,w,h);
                if (!primary) {
                    g.setColor(button.isEnabled() ? (filter ? EDGE : DARK) : LINE);
                    if (filter) g.fillRect(0,h-1,w,1);
                    else g.drawRect(0,0,w-1,h-1);
                    if (active) {
                        g.setColor(BLUE);
                        g.fillRect(0,h-3,w,3);
                    }
                }
                g.setColor(!button.isEnabled() ? MUTED : primary ? WHITE : active || !filter ? DARK : INK);
                FontMetrics fm = g.getFontMetrics();
                g.drawString(button.getText(),(w-fm.stringWidth(button.getText()))/2,(h-fm.getHeight())/2+fm.getAscent());
                if (button.hasFocus()) {
                    g.setColor(primary ? WHITE : DARK);
                    g.drawRect(3,3,w-7,h-7);
                    g.drawRect(4,4,w-9,h-9);
                }
            }
        });
        button.setBorder(BorderFactory.createEmptyBorder(0,8,0,8));
        button.setFont(BOLD);
        button.setBackground(primary ? BLUE : WHITE);
        button.setRolloverEnabled(false);
        button.setContentAreaFilled(false);
        button.getInputMap().put(KeyStroke.getKeyStroke("ENTER"),"pressed");
        button.getInputMap().put(KeyStroke.getKeyStroke("released ENTER"),"released");
    }

    static void language(JComboBox<String> box) {
        box.setUI(new BasicComboBoxUI() {
            @Override protected JButton createArrowButton() {
                JButton arrow = new JButton() {
                    protected void paintComponent(Graphics g) {
                        int x = getWidth()/2, y = getHeight()/2;
                        g.setColor(INK);
                        g.drawLine(x-5,y-3,x,y+2);
                        g.drawLine(x,y+2,x+5,y-3);
                    }
                };
                arrow.setBorder(null);
                arrow.setFocusable(false);
                return arrow;
            }
        });
        box.setRenderer((list,value,index,selected,focus) -> {
            JLabel item = new JLabel(value);
            item.setFont(BODY);
            item.setOpaque(true);
            item.setForeground(INK);
            item.setBackground(index < 0 ? FIELD : selected ? LIGHT : WHITE);
            item.setPreferredSize(new Dimension(112,48));
            item.setBorder(BorderFactory.createEmptyBorder(0,10,0,0));
            return item;
        });
        field(box,box);
    }
}
