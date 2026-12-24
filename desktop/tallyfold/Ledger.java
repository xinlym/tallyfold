package tallyfold;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.table.*;
import static tallyfold.Theme.*;

final class Ledger extends JTable {
    private static final class Items extends AbstractTableModel {
        List<Map.Entry<String,Integer>> entries = new ArrayList<>();
        public int getColumnCount() { return 2; }
        public int getRowCount() { return entries.size(); }
        public Object getValueAt(int row, int col) {
            Map.Entry<String,Integer> entry = entries.get(row);
            return col == 0 ? entry.getValue() : entry.getKey();
        }
    }

    private final JTextArea item = new JTextArea();
    private int measured = -1;

    Ledger() {
        super(new Items());
        setShowVerticalLines(false);
        setGridColor(LINE);
        setSelectionBackground(LIGHT);
        setSelectionForeground(INK);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setRowHeight(48);
        setBackground(WHITE);
        setFont(BODY);
        getTableHeader().setResizingAllowed(false);
        getTableHeader().setPreferredSize(new Dimension(0,40));
        getTableHeader().setDefaultRenderer((table,value,selected,focus,row,col) -> {
            JLabel heading = new JLabel(value.toString());
            heading.setFont(BOLD);
            heading.setForeground(INK);
            heading.setBackground(FIELD);
            heading.setOpaque(true);
            heading.setBorder(BorderFactory.createEmptyBorder(0,16,0,16));
            return heading;
        });
        TableColumn qty = getColumnModel().getColumn(0);
        qty.setMinWidth(88);
        qty.setMaxWidth(88);
        qty.setPreferredWidth(88);
        JLabel number = new JLabel();
        number.setOpaque(true);
        number.setForeground(INK);
        number.setFont(NUMBER.deriveFont(16f));
        number.setVerticalAlignment(SwingConstants.TOP);
        number.setBorder(BorderFactory.createEmptyBorder(12,16,0,0));
        qty.setCellRenderer((table,value,selected,focus,row,col) -> {
            number.setText(value.toString());
            number.setBackground(selected ? LIGHT : WHITE);
            return number;
        });
        // Plain text only, including item names that begin with an HTML tag.
        item.setLineWrap(true);
        item.setWrapStyleWord(true);
        item.setTabSize(4);
        item.setFont(BODY);
        item.setForeground(INK);
        item.setBorder(BorderFactory.createEmptyBorder(12,16,12,16));
        getColumnModel().getColumn(1).setCellRenderer((table,value,selected,focus,row,col) -> {
            item.setText(value.toString());
            item.setBackground(selected ? LIGHT : WHITE);
            return item;
        });
    }

    void updateRows(Map<String,Integer> entries) {
        Items model = (Items)getModel();
        model.entries = new ArrayList<>(entries.entrySet());
        model.fireTableDataChanged();
        measured = -1;
        setFocusable(!entries.isEmpty());
        if (getParent() instanceof JViewport) ((JViewport)getParent()).setViewPosition(new Point());
        revalidate();
    }

    @Override public void doLayout() {
        super.doLayout();
        int width = getColumnModel().getColumn(1).getWidth()-1;
        if (width == measured || width <= 32) return;
        measured = width;
        setRowHeight(48);
        FontMetrics metrics = getFontMetrics(BODY);
        for (int row=0; row<getRowCount(); row++) {
            String name = getValueAt(row,1).toString();
            if (name.indexOf('\t') < 0 && metrics.stringWidth(name) + 40 < width) continue;
            item.setText(name);
            item.setSize(width, Short.MAX_VALUE);
            setRowHeight(row, Math.max(48,item.getPreferredSize().height+1));
        }
    }
}
