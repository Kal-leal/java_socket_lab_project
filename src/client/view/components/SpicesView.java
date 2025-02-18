package client.view.components;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class SpicesView extends JPanel {
    // should be in model
    DefaultTableModel tableModel = new DefaultTableModel(
            new String[] { "Name", "Price", "Quantity", "Action 1", "Action 2" }, 0);
    public JTable spiceTable = new JTable(tableModel);
    public JTextField searchField;

    public DefaultTableModel getTableModel() {
        return tableModel;
    }

    public JTextField getSearchField() {
        return searchField;
    }

    public SpicesView() {
        setLayout(new BorderLayout());

        // Search bar
        searchField = new JTextField();
        add(searchField, BorderLayout.NORTH);

        add(new JScrollPane(spiceTable), BorderLayout.CENTER);
    }
}