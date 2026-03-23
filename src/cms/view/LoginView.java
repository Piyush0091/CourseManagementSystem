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
 * Login screen – clean light theme, CMS logo, no credentials shown.
 */
public class LoginView {

    private final TextField     emailField    = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final Button        loginButton   = new Button("Sign In");
    private final Button        clearButton   = new Button("Clear");
    private final Hyperlink     registerLink  = new Hyperlink("Create an account →");
    private final Label         messageLabel  = new Label();
    private final Scene         scene;

    public LoginView() { scene = buildScene(); }

    private Scene buildScene() {
        HBox root = new HBox();
        root.setStyle("-fx-background-color:#f0f4f9;");

        VBox leftPanel  = buildLeftPanel();
        VBox rightPanel = buildRightPanel();

        HBox.setHgrow(leftPanel,  Priority.ALWAYS);
        HBox.setHgrow(rightPanel, Priority.ALWAYS);
        root.getChildren().addAll(leftPanel, rightPanel);

        FadeTransition ft = new FadeTransition(Duration.millis(500), root);
        ft.setFromValue(0); ft.setToValue(1); ft.play();

        return new Scene(root, 960, 600);
    }

    // ── Left decorative panel (LIGHT) ─────────────────────────────────────────

    private VBox buildLeftPanel() {
        VBox panel = new VBox();
        panel.setAlignment(Pos.CENTER);
        panel.setMinWidth(420);
        panel.setMaxWidth(480);
        panel.setPadding(new Insets(70, 56, 70, 56));
        panel.setStyle(
            "-fx-background-color: linear-gradient(to bottom right, #e8f0fe 0%, #d2e3fc 60%, #c6d9fb 100%);" +
            "-fx-border-color:transparent #dde8f8 transparent transparent;" +
            "-fx-border-width:0 1 0 0;");

        // ── CMS Logo ──────────────────────────────────────────────────────────
        // Icon badge
        FontIcon capIcon = new FontIcon(FontAwesomeSolid.GRADUATION_CAP);
        capIcon.setIconSize(48); capIcon.setIconColor(Color.web("#1a73e8"));

        StackPane logoBadge = new StackPane(capIcon);
        logoBadge.setMinSize(96, 96); logoBadge.setMaxSize(96, 96);
        logoBadge.setStyle(
            "-fx-background-color:white;" +
            "-fx-background-radius:24;" +
            "-fx-border-color:#c2d7f5;" +
            "-fx-border-radius:24;" +
            "-fx-border-width:2;" +
            "-fx-effect:dropshadow(gaussian,rgba(26,115,232,.18),16,0,0,4);");

        // Word-mark
        Label cmsWord = new Label("CMS");
        cmsWord.setStyle(
            "-fx-font-size:42px;" +
            "-fx-font-weight:900;" +
            "-fx-text-fill:#1a73e8;" +
            "-fx-letter-spacing:4;");

        Label fullName = new Label("Course Management System");
        fullName.setStyle(
            "-fx-font-size:14px;" +
            "-fx-font-weight:600;" +
            "-fx-text-fill:#3c4963;" +
            "-fx-letter-spacing:1;");

        // Tagline
        Label tagline = new Label("Everything you need to manage\ncourses, students and grades.");
        tagline.setStyle(
            "-fx-font-size:13px;" +
            "-fx-text-fill:#5f6b8a;" +
            "-fx-text-alignment:center;" +
            "-fx-line-spacing:4;");
        tagline.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        // Separator
        Region line = new Region();
        line.setPrefHeight(1); line.setMaxWidth(200);
        line.setStyle("-fx-background-color:#c2d7f5;");

        // Feature pills
        VBox feats = new VBox(10,
            pill("Role-based dashboards",       FontAwesomeSolid.USER_SHIELD,  "#1a73e8"),
            pill("PDF homework submissions",     FontAwesomeSolid.FILE_PDF,     "#e53935"),
            pill("Grades with teacher remarks",  FontAwesomeSolid.STAR,         "#f9a825")
        );
        feats.setAlignment(Pos.CENTER_LEFT);

        panel.setSpacing(0);
        panel.getChildren().addAll(
            logoBadge,
            sp(14), cmsWord, fullName,
            sp(24), line, sp(24),
            tagline,
            sp(28), feats
        );
        return panel;
    }

    private HBox pill(String text, FontAwesomeSolid icon, String iconColor) {
        FontIcon fi = new FontIcon(icon);
        fi.setIconSize(14); fi.setIconColor(Color.web(iconColor));
        StackPane iconBox = new StackPane(fi);
        iconBox.setMinSize(32, 32); iconBox.setMaxSize(32, 32);
        iconBox.setStyle("-fx-background-color:white;-fx-background-radius:8;" +
                         "-fx-effect:dropshadow(gaussian,rgba(0,0,0,.07),4,0,0,1);");
        Label l = new Label(text);
        l.setStyle("-fx-font-size:13px;-fx-text-fill:#3c4963;-fx-font-weight:600;");
        HBox row = new HBox(12, iconBox, l);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(4, 0, 4, 0));
        return row;
    }

    // ── Right form panel (white) ──────────────────────────────────────────────

    private VBox buildRightPanel() {
        VBox panel = new VBox();
        panel.setAlignment(Pos.CENTER);
        panel.setStyle("-fx-background-color:white;");
        panel.setPadding(new Insets(0, 72, 0, 72));
        VBox.setVgrow(panel, Priority.ALWAYS);

        VBox formBox = new VBox(20);
        formBox.setMaxWidth(380);
        formBox.setAlignment(Pos.TOP_LEFT);

        // Header
        Label welcome = new Label("Welcome back");
        welcome.setStyle("-fx-font-size:30px;-fx-font-weight:bold;-fx-text-fill:#1f2328;");

        Label sub = new Label("Sign in to your account to continue");
        sub.setStyle("-fx-font-size:14px;-fx-text-fill:#6e7781;");

        // Fields
        emailField.setPromptText("Email address");
        emailField.setMaxWidth(Double.MAX_VALUE);

        passwordField.setPromptText("Password");
        passwordField.setMaxWidth(Double.MAX_VALUE);

        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(Double.MAX_VALUE);

        // Buttons
        loginButton.getStyleClass().addAll(Styles.ACCENT, Styles.LARGE);
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setGraphic(StyleUtil.fi(FontAwesomeSolid.SIGN_IN_ALT, 14, Color.WHITE));
        loginButton.setGraphicTextGap(8);

        clearButton.getStyleClass().addAll(Styles.BUTTON_OUTLINED, Styles.LARGE);
        clearButton.setMaxWidth(Double.MAX_VALUE);
        clearButton.setGraphic(StyleUtil.fi(FontAwesomeSolid.ERASER, 13));

        // Register row
        Label noteLbl = new Label("Don't have an account?");
        noteLbl.setStyle("-fx-text-fill:#6e7781;-fx-font-size:13px;");
        registerLink.setStyle("-fx-font-size:13px;-fx-font-weight:bold;");
        HBox regRow = new HBox(4, noteLbl, registerLink);
        regRow.setAlignment(Pos.CENTER);

        Separator sep = new Separator();
        sep.setStyle("-fx-background-color:#eaeef2;");

        formBox.getChildren().addAll(
            welcome, sub,
            sp(4),
            fgroup("Email address", FontAwesomeSolid.ENVELOPE, emailField),
            fgroup("Password",      FontAwesomeSolid.LOCK,     passwordField),
            messageLabel,
            loginButton,
            clearButton,
            sep,
            regRow
        );

        panel.getChildren().add(formBox);
        return panel;
    }

    private VBox fgroup(String label, FontAwesomeSolid icon, Control field) {
        HBox lrow = new HBox(6, StyleUtil.fi(icon, 12, StyleUtil.FG_MUTED), StyleUtil.fieldLabel(label));
        lrow.setAlignment(Pos.CENTER_LEFT);
        return new VBox(6, lrow, field);
    }

    private Region sp(double h) {
        Region r = new Region(); r.setPrefHeight(h); r.setMinHeight(h); return r;
    }

    // ── Messages ──────────────────────────────────────────────────────────────

    public void showError(String msg) {
        messageLabel.setStyle(
            "-fx-background-color:#ffebe9;-fx-background-radius:8;" +
            "-fx-border-color:#ffcecb;-fx-border-radius:8;-fx-border-width:1;" +
            "-fx-padding:10 14 10 14;-fx-font-size:12px;" +
            "-fx-font-weight:bold;-fx-text-fill:#cf222e;");
        messageLabel.setText("  ⚠  " + msg);
    }

    public void clearMessage() {
        messageLabel.setStyle(""); messageLabel.setText("");
    }

    // ── Getters ────────────────────────────────────────────────────────────────

    public Scene         getScene()         { return scene; }
    public TextField     getEmailField()    { return emailField; }
    public PasswordField getPasswordField() { return passwordField; }
    public Button        getLoginButton()   { return loginButton; }
    public Button        getClearButton()   { return clearButton; }
    public Hyperlink     getRegisterLink()  { return registerLink; }
}
