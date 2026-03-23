package cms.controller;

import cms.model.User;
import cms.util.AppContext;
import cms.util.ValidationUtil;
import cms.view.LoginView;
import cms.view.MainApp;
import javafx.scene.control.Label;

/**
 * Controller for the Login screen.
 * Wires LoginView events to business logic and navigation.
 */
public class LoginController {

    private final LoginView view;
    private final AppContext ctx = AppContext.getInstance();

    public LoginController(LoginView view) {
        this.view = view;
        bindEvents();
    }

    // ── Event binding ──────────────────────────────────────────────────────────

    private void bindEvents() {
        view.getLoginButton().setOnAction(e -> handleLogin());
        view.getClearButton().setOnAction(e -> handleClear());

        // Allow Enter key to submit
        view.getPasswordField().setOnAction(e -> handleLogin());
        view.getEmailField().setOnAction(e -> view.getPasswordField().requestFocus());
    }

    // ── Handlers ───────────────────────────────────────────────────────────────

    private void handleLogin() {
        String email    = view.getEmailField().getText().trim();
        String password = view.getPasswordField().getText();

        view.clearMessage();

        // ── Input validation ───────────────────────────────────────────────────
        if (email.isEmpty() || password.isEmpty()) {
            view.showError("All fields are required.");
            return;
        }
        if (!ValidationUtil.isValidEmail(email)) {
            view.showError("Invalid email format.");
            return;
        }

        // ── Authentication ─────────────────────────────────────────────────────
        ctx.getUserDAO().authenticate(email, password).ifPresentOrElse(
            user -> {
                ctx.setCurrentUser(user);
                navigateToDashboard(user);
            },
            () -> view.showError("Invalid email or password.")
        );
    }

    private void handleClear() {
        view.getEmailField().clear();
        view.getPasswordField().clear();
        view.clearMessage();
        view.getEmailField().requestFocus();
    }

    // ── Navigation ─────────────────────────────────────────────────────────────

    private void navigateToDashboard(User user) {
        switch (user.getRole()) {
            case ADMIN   -> MainApp.showAdminDashboard();
            case TEACHER -> MainApp.showTeacherDashboard();
            case STUDENT -> MainApp.showStudentDashboard();
        }
    }
}
