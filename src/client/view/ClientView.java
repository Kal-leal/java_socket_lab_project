package client.view;

import client.controller.ClientController;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ClientView extends JFrame {
    private JTextField usernameField;
    private JTextField spiceField;
    private JTextArea responseArea;
    private JButton loginButton, viewSpicesButton, addSpiceButton;
    private ClientController controller;

    public ClientView() {
        setTitle("BROMARKET Client");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(5, 1));

        usernameField = new JTextField();
        spiceField = new JTextField();
        responseArea = new JTextArea();
        loginButton = new JButton("Login");
        viewSpicesButton = new JButton("View Spices");
        addSpiceButton = new JButton("Add Spice");

        add(new JLabel("Username:"));
        add(usernameField);
        add(loginButton);
        add(viewSpicesButton);
        add(new JLabel("Spice Name:"));
        add(spiceField);
        add(addSpiceButton);
        add(new JScrollPane(responseArea));

        loginButton.addActionListener(e -> controller.login(usernameField.getText()));
        viewSpicesButton.addActionListener(e -> controller.viewSpices());
        addSpiceButton.addActionListener(e -> controller.addSpice(spiceField.getText()));

        setVisible(true);
    }

    public void setController(ClientController controller) {
        this.controller = controller;
    }

    public void displayResponse(String message) {
        responseArea.setText(message);
    }
}
