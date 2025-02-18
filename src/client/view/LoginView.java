package client.view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class LoginView extends JPanel {
    private final JTextField txtUsername;
    private final JPasswordField txtPassword;
    private final JTextField txtIpAddress;
    private final JButton btnLogin;

    public LoginView(MainView mainView, CardLayout cardLayout, JPanel cardPanel) {
        setLayout(new GridBagLayout());
        setPreferredSize(new Dimension(300, 200));
        setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

        JLabel lblUsername = new JLabel("Username:");
        JLabel lblPassword = new JLabel("Password:");
        JLabel lblIpAddress = new JLabel("IP Address:");

        txtUsername = new JTextField();
        txtPassword = new JPasswordField();
        txtIpAddress = new JTextField();
        btnLogin = new JButton("Login");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        // Row 0: IP Address Label & Field
        gbc.gridx = 0;
        gbc.gridy = 0;
        add(lblIpAddress, gbc);

        gbc.gridx = 1;
        gbc.ipadx = 100;
        add(txtIpAddress, gbc);

        // Row 1: Username Label & Field
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.ipadx = 1;
        add(lblUsername, gbc);

        gbc.gridx = 1;
        gbc.ipadx = 100;
        add(txtUsername, gbc);

        // Row 2: Password Label & Field
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.ipadx = 1;
        add(lblPassword, gbc);

        gbc.gridx = 1;
        gbc.ipadx = 100;
        add(txtPassword, gbc);

        // Row 3: Login Button
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        add(btnLogin, gbc);
    }

    // Method to register ActionListener (event handler)
    public void addLoginListener(ActionListener listener) {
        btnLogin.addActionListener(listener);
    }

    public String getIpAddress() {
        return txtIpAddress.getText();
    }
    public String getUsername() {
        return txtUsername.getText();
    }

    public String getPassword() {
        return new String(txtPassword.getPassword());
    }

    public void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    public void clearFields() {
        this.txtPassword.setText("");
        this.txtUsername.setText("");
    }
}