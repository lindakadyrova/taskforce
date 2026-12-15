package at.fhj.taskflow;

import javax.swing.SwingUtilities;
import at.fhj.taskflow.ui.MainWindow;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainWindow::new);
    }

    public static String getAppName() {
    return "TaskFlow";
}
}