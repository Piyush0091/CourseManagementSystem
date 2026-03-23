package cms.view;

import atlantafx.base.theme.Styles;
import cms.util.StyleUtil;
import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;

/**
 * Register screen – light left panel with CMS logo + role cards.
 */
public class RegisterView {

    private final TextField         fullNameField  = new TextField();
    private final TextField         emailField     = new TextField();
    private final PasswordField     passwordField  = new PasswordField();
    private final ChoiceBox<String> roleChoice     = new ChoiceBox<>();
    private final Button            registerButton = new Button("Create Account");
    private final Button            clearButton    = new Button("Clear");
    private final Button            backToLoginLink= new Button("← Back to Sign In");
    private final Label             messageLabel   = new Label();
    private final Scene             scene;

    public RegisterView() {
        roleChoice.getItems().addAll("ADMIN", "TEACHER", "STUDENT");
        scene = buildScene();
    }

    private Scene buildScene() {
        HBox root = new HBox();
        root.setStyle("-fx-background-color:#f0f4f9;");

        VBox leftPanel  = buildLeftPanel();
        VBox rightPanel = buildRightPanel();
        HBox.setHgrow(leftPanel,  Priority.ALWAYS);
        HBox.setHgrow(rightPanel, Priority.ALWAYS);
        root.getChildren().addAll(leftPanel, rightPanel);

        FadeTransition ft = new FadeTransition(Duration.millis(450), root);
        ft.setFromValue(0); ft.setToValue(1); ft.play();

        return new Scene(root, 960, 640);
    }

    // ── Left decorative panel (LIGHT) ─────────────────────────────────────────

    private VBox buildLeftPanel() {
        VBox panel = new VBox();
        panel.setAlignment(Pos.CENTER);
        panel.setMinWidth(400);
        panel.setMaxWidth(460);
        panel.setPadding(new Insets(60, 50, 60, 50));
        panel.setStyle(
            "-fx-background-color:linear-gradient(to bottom right,#e8f0fe 0%,#d2e3fc 60%,#c6d9fb 100%);" +
            "-fx-border-color:transparent #dde8f8 transparent transparent;" +
            "-fx-border-width:0 1 0 0;");

        // Logo badge
        FontIcon capIcon = new FontIcon(FontAwesomeSolid.USER_PLUS);
        capIcon.setIconSize(44); capIcon.setIconColor(Color.web("#1a73e8"));
        StackPane badge = new StackPane(capIcon);
        badge.setMinSize(90,90); badge.setMaxSize(90,90);
        badge.setStyle(
            "-fx-background-color:white;-fx-background-radius:22;" +
            "-fx-border-color:#c2d7f5;-fx-border-radius:22;-fx-border-width:2;" +
            "-fx-effect:dropshadow(gaussian,rgba(26,115,232,.18),16,0,0,4);");

        Label cmsWord = new Label("CMS");
        cmsWord.setStyle("-fx-font-size:38px;-fx-font-weight:900;-fx-text-fill:#1a73e8;-fx-letter-spacing:4;");
        Label subtitle = new Label("Create Your Account");
        subtitle.setStyle("-fx-font-size:14px;-fx-font-weight:600;-fx-text-fill:#3c4963;");

        Region line = new Region();
        line.setPrefHeight(1); line.setMaxWidth(180);
        line.setStyle("-fx-background-color:#c2d7f5;");

        Label info = new Label("Choose the role that matches\nyour position at the institution.");
        info.setStyle("-fx-font-size:13px;-fx-text-fill:#5f6b8a;-fx-text-alignment:center;-fx-line-spacing:3;");
        info.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        // Role cards
        VBox roles = new VBox(10,
            roleCard("Admin",   "#dc3545", FontAwesomeSolid.SHIELD_ALT,       "Manage all users & data"),
            roleCard("Teacher", "#1a73e8", FontAwesomeSolid.CHALKBOARD_TEACHER,"Create assignments & grade"),
            roleCard("Student", "#1a7f37", FontAwesomeSolid.USER_GRADUATE,    "Submit work & view grades")
        );

        panel.setSpacing(0);
        panel.getChildren().addAll(
            badge, sp(14), cmsWord, subtitle,
            sp(22), line, sp(22), info,
            sp(24), roles
        );
        return panel;
    }

    private HBox roleCard(String role, String color, FontAwesomeSolid icon, String desc) {
        FontIcon fi = new FontIcon(icon);
        fi.setIconSize(14); fi.setIconColor(Color.web(color));
        StackPane iconBox = new StackPane(fi);
        iconBox.setMinSize(34,34); iconBox.setMaxSize(34,34);
        iconBox.setStyle("-fx-background-color:white;-fx-background-radius:8;" +
                         "-fx-effect:dropshadow(gaussian,rgba(0,0,0,.07),4,0,0,1);");
        Label roleLbl = new Label(role);
        roleLbl.setStyle("-fx-font-size:13px;-fx-font-weight:bold;-fx-text-fill:#24292f;");
        Label descLbl = new Label(desc);
        descLbl.setStyle("-fx-font-size:11px;-fx-text-fill:#6e7781;");
        VBox text = new VBox(1, roleLbl, descLbl);
        HBox row = new HBox(12, iconBox, text);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    // ── Right form panel ──────────────────────────────────────────────────────

    private VBox buildRightPanel() {
        VBox panel = new VBox();
        panel.setAlignment(Pos.CENTER);
        panel.setStyle("-fx-background-color:white;");
        panel.setPadding(new Insets(0, 64, 0, 64));

        VBox formBox = new VBox(18);
        formBox.setMaxWidth(380);

        Label heading = new Label("Create account");
        heading.setStyle("-fx-font-size:28px;-fx-font-weight:bold;-fx-text-fill:#1f2328;");
        Label sub = new Label("Fill in your details below to get started");
        sub.setStyle("-fx-font-size:13px;-fx-text-fill:#6e7781;");

        fullNameField.setPromptText("Your full name"); fullNameField.setMaxWidth(Double.MAX_VALUE);
        emailField.setPromptText("you@example.com");  emailField.setMaxWidth(Double.MAX_VALUE);
        passwordField.setPromptText("At least 6 characters"); passwordField.setMaxWidth(Double.MAX_VALUE);
        roleChoice.setMaxWidth(Double.MAX_VALUE);

        registerButton.getStyleClass().addAll(Styles.ACCENT, Styles.LARGE);
        registerButton.setMaxWidth(Double.MAX_VALUE);
        registerButton.setGraphic(StyleUtil.fi(FontAwesomeSolid.USER_PLUS, 13, Color.WHITE));

        clearButton.getStyleClass().addAll(Styles.BUTTON_OUTLINED, Styles.LARGE);
        clearButton.setMaxWidth(Double.MAX_VALUE);
        clearButton.setGraphic(StyleUtil.fi(FontAwesomeSolid.ERASER, 13));

        backToLoginLink.getStyleClass().addAll(Styles.FLAT, Styles.SMALL);
        messageLabel.setWrapText(true); messageLabel.setMaxWidth(Double.MAX_VALUE);

        formBox.getChildren().addAll(
            heading, sub, new Separator(),
            fg("Full Name",     FontAwesomeSolid.USER,     fullNameField),
            fg("Email",         FontAwesomeSolid.ENVELOPE, emailField),
            fg("Password",      FontAwesomeSolid.LOCK,     passwordField),
            fg("Role",          FontAwesomeSolid.ID_BADGE, roleChoice),
            messageLabel,
            registerButton, clearButton,
            new Separator(),
            new HBox(backToLoginLink) {{ setAlignment(Pos.CENTER); }}
        );

        panel.getChildren().add(formBox);
        return panel;
    }

    private VBox fg(String label, FontAwesomeSolid icon, Control field) {
        HBox lrow = new HBox(6, StyleUtil.fi(icon,12,StyleUtil.FG_MUTED), StyleUtil.fieldLabel(label));
        lrow.setAlignment(Pos.CENTER_LEFT);
        return new VBox(5, lrow, field);
    }

    private Region sp(double h) { Region r = new Region(); r.setPrefHeight(h); return r; }

    public void showError(String msg) {
        messageLabel.setStyle(
            "-fx-background-color:#ffebe9;-fx-background-radius:8;" +
            "-fx-border-color:#ffcecb;-fx-border-radius:8;-fx-border-width:1;" +
            "-fx-padding:9 12 9 12;-fx-font-size:12px;-fx-font-weight:bold;-fx-text-fill:#cf222e;");
        messageLabel.setText("  ⚠  " + msg);
    }
    public void showSuccess(String msg) {
        messageLabel.setStyle(
            "-fx-background-color:#dafbe1;-fx-background-radius:8;" +
            "-fx-border-color:#b0efcc;-fx-border-radius:8;-fx-border-width:1;" +
            "-fx-padding:9 12 9 12;-fx-font-size:12px;-fx-font-weight:bold;-fx-text-fill:#1a7f37;");
        messageLabel.setText("  ✓  " + msg);
    }
    public void clearMessage() { messageLabel.setStyle(""); messageLabel.setText(""); }

    public Scene getScene()                 { return scene; }
    public TextField getFullNameField()     { return fullNameField; }
    public TextField getEmailField()        { return emailField; }
    public PasswordField getPasswordField() { return passwordField; }
    public ChoiceBox<String> getRoleChoice(){ return roleChoice; }
    public Button getRegisterButton()       { return registerButton; }
    public Button getClearButton()          { return clearButton; }
    public Button getBackToLoginLink()      { return backToLoginLink; }
}
