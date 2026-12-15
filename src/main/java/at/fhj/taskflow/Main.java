package at.fhj.taskflow;

import at.fhj.taskflow.ui.MainWindow;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainWindow::new);
    }

    public static String getAppName() {
        return "TaskFlow";
    }
}
