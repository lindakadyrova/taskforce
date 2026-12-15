package at.fhj.taskflow.ui;

import java.awt.*;
import javax.swing.*;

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

        addTask.addActionListener(e -> openAddTaskDialog(frame));

        addTask.setPreferredSize(new Dimension(120, 32));
        addTask.setFont(new Font("Arial", Font.PLAIN, 13));

        contentHeader.add(heading, BorderLayout.WEST);
        contentHeader.add(addTask, BorderLayout.EAST);

        content.add(contentHeader, BorderLayout.NORTH);

        frame.add(content, BorderLayout.CENTER);

        String[] columns = { "Task", "Priority", "Due Date", "Status" };

        JTable taskTable = new JTable(new Object[0][4], columns);

        taskTable.setRowHeight(35);
        taskTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));

        JScrollPane scrollPane = new JScrollPane(taskTable);
        content.add(scrollPane, BorderLayout.CENTER);

        frame.setVisible(true);
    }

    // Add Task Dialog
    private void openAddTaskDialog(JFrame frame) {
        JDialog dialog = new JDialog(frame, "Add New Task", true);

        dialog.setSize(400, 400);
        dialog.setLocationRelativeTo(frame);
        dialog.setLayout(new BorderLayout());

        JLabel title = new JLabel("Create a New Task");

        JPanel content = new JPanel(new GridLayout(4, 2, 10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField titleField = new JTextField();
        JTextArea descriptionField = new JTextArea(3, 20);

        JComboBox<String> priorityBox = new JComboBox<>(new String[] { "HIGH", "MEDIUM", "LOW" });

        JTextField dueDateField = new JTextField();

        content.add(new JLabel("Title:"));
        content.add(titleField);

        content.add(new JLabel("Description:"));
        content.add(new JScrollPane(descriptionField));

        content.add(new JLabel("Priority:"));
        content.add(priorityBox);

        content.add(new JLabel("Due Date (optional):"));
        content.add(dueDateField);

        dialog.add(title, BorderLayout.NORTH);
        dialog.add(content, BorderLayout.CENTER);

        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");

        JPanel buttons = new JPanel();
        buttons.add(saveButton);
        buttons.add(cancelButton);

        dialog.add(buttons, BorderLayout.SOUTH);

        cancelButton.addActionListener(e -> dialog.dispose());

        saveButton.addActionListener(e -> {
            String taskTitle = titleField.getText().trim();

            if (taskTitle.isEmpty()) {
                JOptionPane.showMessageDialog(
                        dialog,
                        "Please enter a task title!",
                        "Validation Error",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            JOptionPane.showMessageDialog(dialog, "Task created!");
            dialog.dispose();
        });
        dialog.setVisible(true);
    }
}