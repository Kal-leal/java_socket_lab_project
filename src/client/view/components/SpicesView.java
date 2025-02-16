package client.view.components;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class SpicesView extends JPanel {
    // should be in model
    DefaultTableModel tableModel = new DefaultTableModel(new String[] { "Name", "Price", "Quantity", "" }, 0);
    JTable spiceTable = new JTable(tableModel);

    public DefaultTableModel getTableModel() {
        return tableModel;
    }

    public SpicesView() {
        setLayout(new BorderLayout());

        // Search bar
        JTextField searchField = new JTextField();
        add(searchField, BorderLayout.NORTH);

        add(new JScrollPane(spiceTable), BorderLayout.CENTER);
    }
}