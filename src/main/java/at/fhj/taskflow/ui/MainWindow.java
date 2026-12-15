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

        // Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(240, 240, 240));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));

        JButton allTasks = new JButton("All Tasks");
        JButton today = new JButton("Today");
        JButton overdue = new JButton("Overdue");

        Dimension buttonSize = new Dimension(180, 40);

        for (JButton button : new JButton[] { allTasks, today, overdue }) {
            button.setMaximumSize(buttonSize);
            button.setAlignmentX(Component.LEFT_ALIGNMENT);
            sidebar.add(button);
            sidebar.add(Box.createVerticalStrut(10));
        }

        frame.add(sidebar, BorderLayout.WEST);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JPanel contentHeader = new JPanel(new BorderLayout());
        contentHeader.setBackground(Color.WHITE);
        contentHeader.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        JLabel heading = new JLabel("My Tasks");
        heading.setFont(new Font("Arial", Font.BOLD, 24));

        JButton addTask = new JButton("+ Add Task");

        addTask.setPreferredSize(new Dimension(120, 32));
        addTask.setFont(new Font("Arial", Font.PLAIN, 13));

        contentHeader.add(heading, BorderLayout.WEST);
        contentHeader.add(addTask, BorderLayout.EAST);

        content.add(contentHeader, BorderLayout.NORTH);

        frame.add(content, BorderLayout.CENTER);

        String[] columns = { "Task", "Priority", "Due Date", "Status" };

        JTable taskTable = new JTable(
                new Object[0][4],
                columns);

        taskTable.setRowHeight(35);
        taskTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 14));

        JScrollPane scrollPane = new JScrollPane(taskTable);
        content.add(scrollPane, BorderLayout.CENTER);

        frame.setVisible(true);
    }
}