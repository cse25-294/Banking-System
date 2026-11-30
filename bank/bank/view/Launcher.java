package bank.view;

import javafx.application.Application;

/** Plain main class (does not extend Application) so the app also starts from a classpath/fat-jar. */
public class Launcher {
    public static void main(String[] args) { Application.launch(MainApp.class, args); }
}
