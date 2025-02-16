package client.view.components;

import javax.swing.*;

public class AddToCartButton extends JPanel {
    public AddToCartButton(int quantity) {
        JSpinner quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, quantity, 1));
        JButton addToCartButton = new JButton(new ImageIcon("cart_icon.png"));
        add(quantitySpinner);
        add(addToCartButton);
    }
}