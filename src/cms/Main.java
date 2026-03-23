package cms;

import cms.view.MainApp;

/**
 * Launcher shim required when packaging a fat JAR with JavaFX.
 * JavaFX's Application class must NOT be the main class of a fat JAR;
 * this wrapper avoids the "JavaFX runtime components are missing" error.
 */
public class Main {
    public static void main(String[] args) {
        MainApp.main(args);
    }
}
