package cms.view;

import atlantafx.base.theme.Styles;
import cms.controller.AdminController;
import cms.model.*;
import cms.util.StyleUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SplitPane;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;

/**
 * Admin Dashboard – polished UI with stat cards, 3 tabs.
 */
public class AdminDashboardView {

    // Shared
    private final Button logoutButton = StyleUtil.logoutBtn();
    private final Label  messageLabel = new Label();

    // Users tab
    private final TextField         userNameField     = new TextField();
    private final TextField         userEmailField    = new TextField();
    private final PasswordField     userPasswordField = new PasswordField();
    private final ChoiceBox<String> userRoleBox       = new ChoiceBox<>();
    private final Button            addUserButton     = StyleUtil.accentBtn("Add User", FontAwesomeSolid.USER_PLUS);
    private final Button            clearUserFormButton = StyleUtil.outlineBtn("Clear", FontAwesomeSolid.ERASER);
    private final TableView<User>   userTable         = new TableView<>();

    // Courses tab
    private final TextField         courseNameField       = new TextField();
    private final TextArea          courseDescField       = new TextArea();
    private final ChoiceBox<User>   courseTeacherBox      = new ChoiceBox<>();
    private final Button            addCourseButton       = StyleUtil.accentBtn("Add Course", FontAwesomeSolid.PLUS);
    private final Button            clearCourseFormButton = StyleUtil.outlineBtn("Clear", FontAwesomeSolid.ERASER);
    private final TableView<Course> courseTable           = new TableView<>();

    // Enrollments tab
    private final ChoiceBox<User>       enrollStudentBox      = new ChoiceBox<>();
    private final ChoiceBox<Course>     enrollCourseBox       = new ChoiceBox<>();
    private final Button                enrollButton          = StyleUtil.accentBtn("Enroll Student", FontAwesomeSolid.LINK);
    private final Button                clearEnrollFormButton = StyleUtil.outlineBtn("Clear", FontAwesomeSolid.ERASER);
    private final TableView<Enrollment> enrollmentTable       = new TableView<>();

    // Stat labels (mutable)
    private final Label statUsers   = new Label("0");
    private final Label statCourses = new Label("0");
    private final Label statEnroll  = new Label("0");

    private final Scene scene;
    private AdminController controller;

    public AdminDashboardView() {
        userRoleBox.getItems().addAll("ADMIN", "TEACHER", "STUDENT");
        scene = buildScene();
    }

    public void setController(AdminController c) { this.controller = c; }

    // ══════════════════════════════════════════════════════════════════════════
    // Scene
    // ══════════════════════════════════════════════════════════════════════════

    private Scene buildScene() {
        ScrollPane sidebar = buildSidebar();
        VBox main    = buildMain();
        SplitPane sp = new SplitPane(sidebar, main);
        sp.setDividerPositions(0.19);
        SplitPane.setResizableWithParent(sidebar, false);
        // Remove SplitPane default padding/border
        sp.setStyle("-fx-box-border:transparent;-fx-padding:0;");
        return new Scene(sp, 1160, 740);
    }

    // ── Sidebar ────────────────────────────────────────────────────────────────

    private ScrollPane buildSidebar() {
        // Avatar + user info
        StackPane avatar = StyleUtil.avatar("AD", "#1a73e8");

        Label nameLabel = new Label("Administrator");
        nameLabel.setStyle("-fx-font-size:13px;-fx-font-weight:bold;-fx-text-fill:#24292f;");
        Label roleLabel = new Label("Admin Panel");
        roleLabel.setStyle("-fx-font-size:11px;-fx-text-fill:#6e7781;");
        Label badge = StyleUtil.badge("ADMIN", "#fff3cd", "#9a6700");
        badge.setStyle(badge.getStyle() + "-fx-font-size:10px;");

        HBox userRow = new HBox(10, avatar, new VBox(3, nameLabel, roleLabel));
        userRow.setAlignment(Pos.CENTER_LEFT);
        userRow.setPadding(new Insets(4, 0, 4, 0));

        // App title
        HBox appTitle = StyleUtil.cmsLogo(20, 18, "#1a73e8", "#1a73e8");

        // Nav items
        Button navUsers   = StyleUtil.navBtn("Users",       FontAwesomeSolid.USERS);
        Button navCourses = StyleUtil.navBtn("Courses",     FontAwesomeSolid.BOOK);
        Button navEnroll  = StyleUtil.navBtn("Enrollments", FontAwesomeSolid.LINK);

        Region spacer = new Region(); VBox.setVgrow(spacer, Priority.ALWAYS);

        VBox sb = new VBox(6,
            appTitle,
            StyleUtil.sidebarSep(),
            userRow,
            StyleUtil.sidebarSep(),
            navSectionLabel("MANAGEMENT"),
            navUsers, navCourses, navEnroll,
            spacer,
            StyleUtil.sidebarSep(),
            logoutButton
        );
        sb.setPrefWidth(225);
        sb.setPadding(new Insets(22, 10, 16, 10));
        sb.setStyle(StyleUtil.SIDEBAR_STYLE);

        // Wrap sidebar in vertical ScrollPane so nav items scroll on small windows
        ScrollPane sidebarScroll = new ScrollPane(sb);
        sidebarScroll.setFitToWidth(true);
        sidebarScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        sidebarScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        sidebarScroll.setStyle(
            "-fx-background:" + StyleUtil.SIDEBAR_BG + ";" +
            "-fx-background-color:" + StyleUtil.SIDEBAR_BG + ";" +
            "-fx-border-color:transparent " + StyleUtil.SIDEBAR_BORDER + " transparent transparent;" +
            "-fx-border-width:0 1 0 0;");
        sidebarScroll.setMinWidth(200);
        sidebarScroll.setPrefWidth(228);
        sidebarScroll.setMaxWidth(300);
        return sidebarScroll;
    }

    private Label navSectionLabel(String text) { return StyleUtil.sidebarSectionLabel(text); }

    // ── Main content ───────────────────────────────────────────────────────────

    private VBox buildMain() {
        // Top bar
        Label pageTitle = new Label("Admin Dashboard");
        pageTitle.setStyle("-fx-font-size:22px;-fx-font-weight:bold;-fx-text-fill:"+StyleUtil.FG_DEFAULT+";");
        Label pageSub = new Label("Manage users, courses and enrollments");
        pageSub.setStyle("-fx-font-size:13px;-fx-text-fill:"+StyleUtil.FG_MUTED+";");
        VBox titleBlock = new VBox(2, pageTitle, pageSub);

        // Stat cards row
        HBox statsRow = buildStatsRow();
        statsRow.setPadding(new Insets(0, 0, 4, 0));

        // Message banner
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(Double.MAX_VALUE);
        messageLabel.setMinHeight(0);

        // Tabs
        TabPane tabs = new TabPane(
            buildUsersTab(),
            buildCoursesTab(),
            buildEnrollmentsTab()
        );
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.getStyleClass().add(Styles.TABS_CLASSIC);
        VBox.setVgrow(tabs, Priority.ALWAYS);

        VBox main = new VBox(16, titleBlock, statsRow, messageLabel, tabs);
        main.setPadding(new Insets(24, 24, 16, 24));
        VBox.setVgrow(main, Priority.ALWAYS);
        return main;
    }

    private HBox buildStatsRow() {
        StyleUtil.StatCard sc1 = new StyleUtil.StatCard(
            "Total Users", "0", FontAwesomeSolid.USERS,
            StyleUtil.STAT_BLUE, StyleUtil.ACCENT);
        StyleUtil.StatCard sc2 = new StyleUtil.StatCard(
            "Courses", "0", FontAwesomeSolid.BOOK,
            StyleUtil.STAT_GREEN, StyleUtil.SUCCESS);
        StyleUtil.StatCard sc3 = new StyleUtil.StatCard(
            "Enrollments", "0", FontAwesomeSolid.LINK,
            StyleUtil.STAT_ORANGE, StyleUtil.WARNING);
        StyleUtil.StatCard sc4 = new StyleUtil.StatCard(
            "Teachers", "0", FontAwesomeSolid.CHALKBOARD_TEACHER,
            StyleUtil.STAT_PURPLE, "#8250df");

        // Store references so controller can update them
        statUsers.textProperty().bind(sc1.valueLabel.textProperty());
        statCourses.textProperty().bind(sc2.valueLabel.textProperty());
        statEnroll.textProperty().bind(sc3.valueLabel.textProperty());

        // Make these accessible
        this.statUsersCard   = sc1;
        this.statCoursesCard = sc2;
        this.statEnrollCard  = sc3;
        this.statTeachersCard= sc4;

        HBox row = new HBox(14, sc1, sc2, sc3, sc4);
        row.setFillHeight(true);
        row.setMaxWidth(Double.MAX_VALUE);
        return row;
    }

    // expose stat card refs
    public StyleUtil.StatCard statUsersCard, statCoursesCard,
                               statEnrollCard, statTeachersCard;

    // ══════════════════════════════════════════════════════════════════════════
    // USERS TAB
    // ══════════════════════════════════════════════════════════════════════════

    private Tab buildUsersTab() {
        userRoleBox.setMaxWidth(Double.MAX_VALUE);
        configure(userNameField, "e.g. Jane Smith");
        configure(userEmailField, "jane@school.edu");
        configure(userPasswordField, "Min. 6 characters");

        VBox formCard = formCard("Add New User", FontAwesomeSolid.USER_PLUS,
            frow("Full Name",   FontAwesomeSolid.USER,       userNameField),
            frow("Email",       FontAwesomeSolid.ENVELOPE,   userEmailField),
            frow("Password",    FontAwesomeSolid.LOCK,       userPasswordField),
            frow("Role",        FontAwesomeSolid.ID_BADGE,   userRoleBox),
            btnRow(addUserButton, clearUserFormButton)
        );

        // Table
        userTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        userTable.setStyle("-fx-background-radius:8;");
        userTable.setPlaceholder(emptyState("No users yet", FontAwesomeSolid.USERS));

        TableColumn<User,String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRole().name()));
        roleCol.setCellFactory(tc -> roleBadgeCell());

        userTable.getColumns().addAll(
            sCol("Full Name", "fullName"),
            sCol("Email",     "email"),
            roleCol,
            actionCol(u -> controller.handleDeleteUser(u),
                      StyleUtil.dangerBtn("Delete", FontAwesomeSolid.TRASH_ALT))
        );

        HBox content = new HBox(16, vScroll(formCard), tableCard("All Users",
            FontAwesomeSolid.USERS, userTable));
        HBox.setHgrow(content.getChildren().get(1), Priority.ALWAYS);
        return tabOf("Users", FontAwesomeSolid.USERS, content);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // COURSES TAB
    // ══════════════════════════════════════════════════════════════════════════

    private Tab buildCoursesTab() {
        courseDescField.setPrefRowCount(4); courseDescField.setWrapText(true);
        courseTeacherBox.setMaxWidth(Double.MAX_VALUE);
        configure(courseNameField, "e.g. Introduction to Java");

        VBox formCard = formCard("Add Course", FontAwesomeSolid.BOOK,
            frow("Course Name", FontAwesomeSolid.BOOK,                  courseNameField),
            frow("Description", FontAwesomeSolid.ALIGN_LEFT,            courseDescField),
            frow("Teacher",     FontAwesomeSolid.CHALKBOARD_TEACHER,    courseTeacherBox),
            btnRow(addCourseButton, clearCourseFormButton)
        );

        courseTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        courseTable.setPlaceholder(emptyState("No courses yet", FontAwesomeSolid.BOOK));
        courseTable.getColumns().addAll(
            sCol("Name",        "name"),
            sCol("Description", "description"),
            sCol("Teacher",     "teacherName"),
            dualActionCol(
                c -> controller.handleAssignTeacher(c),
                StyleUtil.successBtn("Assign", FontAwesomeSolid.CHALKBOARD_TEACHER),
                c -> controller.handleDeleteCourse(c),
                StyleUtil.dangerBtn("Delete", FontAwesomeSolid.TRASH_ALT)
            )
        );

        HBox content = new HBox(16, vScroll(formCard), tableCard("All Courses",
            FontAwesomeSolid.BOOK, courseTable));
        HBox.setHgrow(content.getChildren().get(1), Priority.ALWAYS);
        return tabOf("Courses", FontAwesomeSolid.BOOK, content);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // ENROLLMENTS TAB
    // ══════════════════════════════════════════════════════════════════════════

    private Tab buildEnrollmentsTab() {
        enrollStudentBox.setMaxWidth(Double.MAX_VALUE);
        enrollCourseBox.setMaxWidth(Double.MAX_VALUE);

        VBox formCard = formCard("Enroll Student", FontAwesomeSolid.LINK,
            frow("Student", FontAwesomeSolid.USER_GRADUATE, enrollStudentBox),
            frow("Course",  FontAwesomeSolid.BOOK,          enrollCourseBox),
            btnRow(enrollButton, clearEnrollFormButton)
        );

        enrollmentTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        enrollmentTable.setPlaceholder(emptyState("No enrollments yet", FontAwesomeSolid.LINK));
        enrollmentTable.getColumns().addAll(
            sCol("Student", "studentName"),
            sCol("Course",  "courseName"),
            actionCol(e -> controller.handleUnenroll(e),
                      StyleUtil.dangerBtn("Remove", FontAwesomeSolid.TIMES_CIRCLE))
        );

        HBox content = new HBox(16, vScroll(formCard), tableCard("Enrollments",
            FontAwesomeSolid.LINK, enrollmentTable));
        HBox.setHgrow(content.getChildren().get(1), Priority.ALWAYS);
        return tabOf("Enrollments", FontAwesomeSolid.LINK, content);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // UI factory helpers

    // ── Vertical ScrollPane helper ────────────────────────────────────────────
    /**
     * Wraps any Node in a vertical-only ScrollPane.
     * The pane fits to width, never shows a horizontal bar, and applies
     * transparent styling so it blends with the parent background.
     */
    private ScrollPane vScroll(Node content) {
        ScrollPane sp = new ScrollPane(content);
        sp.setFitToWidth(true);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        sp.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        sp.setStyle(
            "-fx-background:transparent;" +
            "-fx-background-color:transparent;" +
            "-fx-border-color:transparent;");
        VBox.setVgrow(sp, Priority.ALWAYS);
        return sp;
    }

    /** Wraps a Node and lets it grow horizontally inside the ScrollPane. */
    private ScrollPane vScrollFill(Node content) {
        ScrollPane sp = vScroll(content);
        sp.setMaxWidth(Double.MAX_VALUE);
        return sp;
    }

    // ══════════════════════════════════════════════════════════════════════════

    private Tab tabOf(String label, FontAwesomeSolid icon, Node content) {
        FontIcon fi = new FontIcon(icon); fi.setIconSize(13);
        Label lbl = new Label("  " + label, fi);
        // Scroll wrapper so every tab can scroll vertically
        VBox.setVgrow(content, Priority.ALWAYS);
        ScrollPane tabScroll = new ScrollPane(content);
        tabScroll.setFitToWidth(true);
        tabScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        tabScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        tabScroll.setStyle(
            "-fx-background:" + StyleUtil.BG_SUBTLE + ";"
            + "-fx-background-color:" + StyleUtil.BG_SUBTLE + ";"
            + "-fx-border-color:transparent;");
        tabScroll.setPadding(new Insets(16));
        Tab t = new Tab(); t.setGraphic(lbl); t.setContent(tabScroll); t.setClosable(false);
        return t;
    }

    private VBox formCard(String title, FontAwesomeSolid icon, Node... rows) {
        HBox header = StyleUtil.sectionHeader(title, icon, StyleUtil.ACCENT);
        VBox card = new VBox(14, header, sep());
        for (Node r : rows) card.getChildren().add(r);
        card.setStyle(StyleUtil.CARD);
        card.setPadding(new Insets(22));
        card.setMinWidth(270); card.setMaxWidth(300);
        return card;
    }

    private VBox tableCard(String title, FontAwesomeSolid icon, TableView<?> table) {
        HBox header = StyleUtil.sectionHeader(title, icon, StyleUtil.ACCENT);
        VBox card = new VBox(12, header, sep(), table);
        card.setStyle(StyleUtil.CARD);
        card.setPadding(new Insets(18));
        VBox.setVgrow(table, Priority.ALWAYS);
        return card;
    }

    private VBox frow(String label, FontAwesomeSolid icon, Node ctrl) {
        HBox lrow = new HBox(6, StyleUtil.fi(icon,12,StyleUtil.FG_MUTED), StyleUtil.fieldLabel(label));
        lrow.setAlignment(Pos.CENTER_LEFT);
        return new VBox(5, lrow, ctrl);
    }

    private HBox btnRow(Button... btns) {
        HBox h = new HBox(8, btns); h.setAlignment(Pos.CENTER_LEFT); return h;
    }

    @SuppressWarnings("unchecked")
    private <T> TableColumn<T,String> sCol(String h, String prop) {
        TableColumn<T,String> c = new TableColumn<>(h);
        c.setCellValueFactory(new PropertyValueFactory<>(prop));
        return c;
    }

    @FunctionalInterface interface RowCb<T> { void run(T item); }

    private <T> TableColumn<T,Void> actionCol(RowCb<T> cb, Button proto) {
        TableColumn<T,Void> col = new TableColumn<>("Action");
        col.setMinWidth(90); col.setMaxWidth(110);
        col.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty){ setGraphic(null); return; }
                Button b = cloneBtn(proto);
                b.setOnAction(e -> cb.run(getTableView().getItems().get(getIndex())));
                setGraphic(b);
            }
        });
        return col;
    }

    private <T> TableColumn<T,Void> dualActionCol(
            RowCb<T> cb1, Button p1, RowCb<T> cb2, Button p2) {
        TableColumn<T,Void> col = new TableColumn<>("Actions");
        col.setMinWidth(185);
        col.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty){ setGraphic(null); return; }
                Button b1 = cloneBtn(p1), b2 = cloneBtn(p2);
                b1.setOnAction(e -> cb1.run(getTableView().getItems().get(getIndex())));
                b2.setOnAction(e -> cb2.run(getTableView().getItems().get(getIndex())));
                setGraphic(new HBox(6,b1,b2));
            }
        });
        return col;
    }

    private TableCell<User,String> roleBadgeCell() {
        return new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null){ setGraphic(null); return; }
                String bg = switch(v) {
                    case "ADMIN"   -> StyleUtil.DANGER_LIGHT;
                    case "TEACHER" -> StyleUtil.ACCENT_LIGHT;
                    default        -> StyleUtil.SUCCESS_LIGHT;
                };
                String fg = switch(v) {
                    case "ADMIN"   -> StyleUtil.DANGER;
                    case "TEACHER" -> StyleUtil.ACCENT;
                    default        -> StyleUtil.SUCCESS;
                };
                setGraphic(StyleUtil.badge(v, bg, fg));
            }
        };
    }

    private Button cloneBtn(Button p) {
        FontIcon gi = null;
        if (p.getGraphic() instanceof FontIcon fi) {
            gi = new FontIcon(fi.getIconCode());
            gi.setIconSize(fi.getIconSize()); gi.setIconColor(fi.getIconColor());
        }
        Button b = new Button(p.getText(), gi);
        b.getStyleClass().addAll(p.getStyleClass()); return b;
    }

    private VBox emptyState(String msg, FontAwesomeSolid icon) {
        FontIcon fi = new FontIcon(icon); fi.setIconSize(32); fi.setIconColor(Color.web(StyleUtil.BORDER_DEFAULT));
        Label l = new Label(msg);
        l.setStyle("-fx-text-fill:"+StyleUtil.FG_MUTED+";-fx-font-size:13px;");
        VBox v = new VBox(10, fi, l); v.setAlignment(Pos.CENTER); return v;
    }

    private Separator sep() {
        Separator s = new Separator();
        s.setStyle("-fx-background-color:"+StyleUtil.BORDER_MUTED+";");
        return s;
    }

    private void configure(TextField f, String prompt) {
        f.setPromptText(prompt); f.setMaxWidth(Double.MAX_VALUE);
    }
    private void configure(PasswordField f, String prompt) {
        f.setPromptText(prompt); f.setMaxWidth(Double.MAX_VALUE);
    }

    // ── Messages ──────────────────────────────────────────────────────────────

    public void showError(String msg) {
        messageLabel.setStyle(
            "-fx-background-color:"+StyleUtil.DANGER_LIGHT+";-fx-background-radius:8;" +
            "-fx-border-color:#ffcecb;-fx-border-radius:8;-fx-border-width:1;" +
            "-fx-padding:10 14 10 14;-fx-font-size:12px;" +
            "-fx-font-weight:bold;-fx-text-fill:"+StyleUtil.DANGER+";");
        messageLabel.setText("  ⚠  " + msg);
    }

    public void showSuccess(String msg) {
        messageLabel.setStyle(
            "-fx-background-color:"+StyleUtil.SUCCESS_LIGHT+";-fx-background-radius:8;" +
            "-fx-border-color:#b0efcc;-fx-border-radius:8;-fx-border-width:1;" +
            "-fx-padding:10 14 10 14;-fx-font-size:12px;" +
            "-fx-font-weight:bold;-fx-text-fill:"+StyleUtil.SUCCESS+";");
        messageLabel.setText("  ✓  " + msg);
    }

    public void clearMessage() { messageLabel.setStyle(""); messageLabel.setText(""); }

    // ── Getters ────────────────────────────────────────────────────────────────

    public Scene getScene()   { return scene; }
    public Button getLogoutButton() { return logoutButton; }
    public TextField getUserNameField()          { return userNameField; }
    public TextField getUserEmailField()         { return userEmailField; }
    public PasswordField getUserPasswordField()  { return userPasswordField; }
    public ChoiceBox<String> getUserRoleBox()    { return userRoleBox; }
    public Button getAddUserButton()             { return addUserButton; }
    public Button getClearUserFormButton()       { return clearUserFormButton; }
    public TableView<User> getUserTable()        { return userTable; }
    public TextField getCourseNameField()        { return courseNameField; }
    public TextArea  getCourseDescField()         { return courseDescField; }
    public ChoiceBox<User> getCourseTeacherBox() { return courseTeacherBox; }
    public Button getAddCourseButton()           { return addCourseButton; }
    public Button getClearCourseFormButton()     { return clearCourseFormButton; }
    public TableView<Course> getCourseTable()    { return courseTable; }
    public ChoiceBox<User>       getEnrollStudentBox()   { return enrollStudentBox; }
    public ChoiceBox<Course>     getEnrollCourseBox()    { return enrollCourseBox; }
    public Button getEnrollButton()                      { return enrollButton; }
    public Button getClearEnrollFormButton()             { return clearEnrollFormButton; }
    public TableView<Enrollment> getEnrollmentTable()    { return enrollmentTable; }
}
