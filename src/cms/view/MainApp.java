package cms.view;

import atlantafx.base.theme.PrimerLight;
import cms.controller.*;
import cms.util.AppContext;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * JavaFX Application entry point.
 * Applies the AtlantaFX PrimerLight theme and acts as static scene router.
 */
public class MainApp extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;

        // ── Apply AtlantaFX PrimerLight theme ─────────────────────────────────
        Application.setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());

        primaryStage.setTitle("Course Management System");
        primaryStage.setResizable(true);
        primaryStage.setMinWidth(860);
        primaryStage.setMinHeight(580);

        AppContext.init();
        showLogin();
        primaryStage.show();
    }

    // ── Navigation ─────────────────────────────────────────────────────────────

    public static void showLogin() {
        LoginView view = new LoginView();
        view.getRegisterLink().setOnAction(e -> showRegister());
        new LoginController(view);
        primaryStage.setScene(view.getScene());
        primaryStage.setTitle("CMS – Login");
    }

    public static void showRegister() {
        RegisterView view = new RegisterView();
        new RegisterController(view);
        primaryStage.setScene(view.getScene());
        primaryStage.setTitle("CMS – Register");
    }

    public static void showAdminDashboard() {
        AdminDashboardView view = new AdminDashboardView();
        AdminController ctrl = new AdminController(view);
        view.setController(ctrl);
        primaryStage.setScene(view.getScene());
        primaryStage.setTitle("CMS – Admin Dashboard");
    }

    public static void showTeacherDashboard() {
        TeacherDashboardView view = new TeacherDashboardView();
        TeacherController ctrl = new TeacherController(view);
        view.setController(ctrl);
        primaryStage.setScene(view.getScene());
        primaryStage.setTitle("CMS – Teacher Dashboard");
    }

    public static void showStudentDashboard() {
        StudentDashboardView view = new StudentDashboardView();
        new StudentController(view);
        primaryStage.setScene(view.getScene());
        primaryStage.setTitle("CMS – Student Dashboard");
    }

    public static void main(String[] args) { launch(args); }
}
