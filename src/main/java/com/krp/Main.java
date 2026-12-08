package com.krp;

import com.krp.ui.MainWindow;
import javafx.application.Application;

// Main entry point: launches the JavaFX GUI application
public class Main {

    public static void main(String[] args) {
        // If user runs with --console flag, run console version instead
        if (args.length > 0 && "--console".equalsIgnoreCase(args[0])) {
            ConsoleMain.main(args);
            return;
        }

        // Launch JavaFX GUI Application
        Application.launch(MainWindow.class, args);
    }
}
