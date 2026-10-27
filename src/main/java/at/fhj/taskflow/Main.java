package at.fhj.taskflow;

import javax.swing.*;

public class Main {

    public static String getAppName() {
        return "TaskFlow";
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame(getAppName());

            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(600, 400);
            frame.setLocationRelativeTo(null);

            JLabel label = new JLabel(
                "Welcome to TaskFlow",
                SwingConstants.CENTER
            );

            frame.add(label);
            frame.setVisible(true);
        });
    }
}
