package com.smarthome;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        try {
            // Use system look & feel (safe; no extra dependency)
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {
            // ignore and continue with default L&F
        }

        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
