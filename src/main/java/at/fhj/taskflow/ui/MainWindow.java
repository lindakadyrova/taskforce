package at.fhj.taskflow.ui;

import javax.swing.*;
import java.awt.*;

public class MainWindow {

    public MainWindow() {
        JFrame frame = new JFrame("TaskFlow");

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1000, 650);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(45, 55, 72));
        header.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("TaskFlow");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 24));

        header.add(title, BorderLayout.WEST);

        frame.add(header, BorderLayout.NORTH);

        frame.setVisible(true);
    }
}