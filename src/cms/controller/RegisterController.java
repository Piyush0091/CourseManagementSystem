package cms.controller;

import cms.model.User;
import cms.util.AppContext;
import cms.util.ValidationUtil;
import cms.view.MainApp;
import cms.view.RegisterView;

/**
 * Controller for the Registration screen.
 */
public class RegisterController {

    private final RegisterView view;
    private final AppContext ctx = AppContext.getInstance();

    public RegisterController(RegisterView view) {
        this.view = view;
        bindEvents();
    }

    // ── Event binding ──────────────────────────────────────────────────────────

    private void bindEvents() {
        view.getRegisterButton().setOnAction(e -> handleRegister());
        view.getClearButton().setOnAction(e -> handleClear());
        view.getBackToLoginLink().setOnAction(e -> MainApp.showLogin());
    }

    // ── Handlers ───────────────────────────────────────────────────────────────

    private void handleRegister() {
        String fullName = view.getFullNameField().getText().trim();
        String email    = view.getEmailField().getText().trim();
        String password = view.getPasswordField().getText();
        String role     = view.getRoleChoice().getValue();

        view.clearMessage();

        // ── Validation ─────────────────────────────────────────────────────────
        String err = ValidationUtil.validateUserFields(fullName, email, password, role);
        if (err != null) { view.showError(err); return; }

        if (ctx.getUserDAO().emailExists(email)) {
            view.showError("Email already registered. Please use a different email.");
            return;
        }

        // ── Save ───────────────────────────────────────────────────────────────
        try {
            User newUser = new User();
            newUser.setFullName(fullName);
            newUser.setEmail(email);
            newUser.setPassword(password);
            newUser.setRole(User.Role.valueOf(role.toUpperCase()));
            ctx.getUserDAO().add(newUser);

            view.showSuccess("Registration successful! Redirecting to login…");

            // Short delay then navigate
            new Thread(() -> {
                try { Thread.sleep(1800); } catch (InterruptedException ignored) {}
                javafx.application.Platform.runLater(MainApp::showLogin);
            }).start();

        } catch (Exception ex) {
            view.showError("An error occurred. Please try again.");
        }
    }

    private void handleClear() {
        view.getFullNameField().clear();
        view.getEmailField().clear();
        view.getPasswordField().clear();
        view.getRoleChoice().setValue(null);
        view.clearMessage();
    }
}
