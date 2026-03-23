package cms.view;

import atlantafx.base.theme.Styles;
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

import java.time.LocalDate;

/**
 * Student Dashboard – light sidebar, CMS logo, submit button prominent,
 * full-screen-aware layout with proper grow constraints.
 */
public class StudentDashboardView {

    // Shared
    private final Button logoutButton = StyleUtil.logoutBtn();
    private final Label  welcomeLabel = new Label("Welcome");
    private final Label  summaryLabel = new Label();

    // Courses
    private final TableView<Course> courseTable = new TableView<>();

    // Assignments
    private final ChoiceBox<Course>     courseFilterBox = new ChoiceBox<>();
    private final TableView<Assignment> assignmentTable = new TableView<>();

    // Submit Work
    private final ChoiceBox<Course>     submitCourseBox     = new ChoiceBox<>();
    private final ChoiceBox<Assignment> submitAssignmentBox = new ChoiceBox<>();
    private final Label                 selectedFileLabel   = new Label("No file chosen");
    private final Button                browseButton        = new Button(" Browse PDF…");
    private final Button                submitButton        = StyleUtil.accentBtn("Submit Homework", FontAwesomeSolid.UPLOAD);
    private final Label                 submitMessageLabel  = new Label();
    private final TableView<Submission> mySubmissionsTable  = new TableView<>();

    // Grades
    private final TableView<Grade> gradeTable = new TableView<>();

    // Stat cards
    public StyleUtil.StatCard statCourses, statAssignments, statSubmissions, statGrades;

    private final Scene scene;

    public StudentDashboardView() { scene = buildScene(); }

    private Scene buildScene() {
        ScrollPane sidebar = buildSidebar();
        VBox main    = buildMain();
        SplitPane sp = new SplitPane(sidebar, main);
        sp.setDividerPositions(0.19);
        SplitPane.setResizableWithParent(sidebar, false);
        // Remove SplitPane default padding/border
        sp.setStyle("-fx-box-border:transparent;-fx-padding:0;");
        return new Scene(sp, 1180, 760);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // LIGHT SIDEBAR
    // ══════════════════════════════════════════════════════════════════════════

    private ScrollPane buildSidebar() {
        // CMS Logo
        HBox logo = StyleUtil.cmsLogo(20, 18, "#1a73e8", "#1a73e8");

        // Avatar + name
        StackPane avatar = StyleUtil.avatar("ST", "#8250df");
        welcomeLabel.setStyle("-fx-font-size:13px;-fx-font-weight:bold;-fx-text-fill:#24292f;");
        summaryLabel.setStyle("-fx-font-size:11px;-fx-text-fill:#6e7781;");
        HBox userRow = new HBox(10, avatar, new VBox(3, welcomeLabel, summaryLabel));
        userRow.setAlignment(Pos.CENTER_LEFT);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        VBox sb = new VBox(6,
            logo,
            StyleUtil.sidebarSep(),
            userRow,
            StyleUtil.sidebarSep(),
            StyleUtil.sidebarSectionLabel("STUDENT PORTAL"),
            StyleUtil.navBtn("My Courses",  FontAwesomeSolid.BOOK),
            StyleUtil.navBtn("Assignments", FontAwesomeSolid.TASKS),
            StyleUtil.navBtn("Submit Work", FontAwesomeSolid.UPLOAD),
            StyleUtil.navBtn("My Grades",   FontAwesomeSolid.STAR),
            spacer,
            StyleUtil.sidebarSep(),
            logoutButton
        );
        sb.setPrefWidth(228);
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

    // ══════════════════════════════════════════════════════════════════════════
    // MAIN CONTENT – grows to fill window
    // ══════════════════════════════════════════════════════════════════════════

    private VBox buildMain() {
        // Page header
        Label pageTitle = new Label("Student Dashboard");
        pageTitle.setStyle("-fx-font-size:22px;-fx-font-weight:bold;-fx-text-fill:#1f2328;");
        Label pageSub = new Label("View your courses, assignments and submit your work");
        pageSub.setStyle("-fx-font-size:13px;-fx-text-fill:#6e7781;");

        // Stat cards – stretch with window
        statCourses     = new StyleUtil.StatCard("Enrolled Courses", "0", FontAwesomeSolid.BOOK,         StyleUtil.STAT_BLUE,   StyleUtil.ACCENT);
        statAssignments = new StyleUtil.StatCard("Assignments",       "0", FontAwesomeSolid.TASKS,        StyleUtil.STAT_ORANGE, StyleUtil.WARNING);
        statSubmissions = new StyleUtil.StatCard("Submitted",         "0", FontAwesomeSolid.UPLOAD,       StyleUtil.STAT_PURPLE, "#8250df");
        statGrades      = new StyleUtil.StatCard("Grades Received",   "0", FontAwesomeSolid.STAR,         StyleUtil.STAT_GREEN,  StyleUtil.SUCCESS);
        HBox stats = new HBox(14, statCourses, statAssignments, statSubmissions, statGrades);
        stats.setFillHeight(true);

        // Tabs
        TabPane tabs = new TabPane(
            buildCoursesTab(),
            buildAssignmentsTab(),
            buildSubmitTab(),
            buildGradesTab()
        );
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.getStyleClass().add(Styles.TABS_CLASSIC);
        VBox.setVgrow(tabs, Priority.ALWAYS);

        VBox main = new VBox(18,
            new VBox(3, pageTitle, pageSub),
            stats,
            tabs
        );
        main.setPadding(new Insets(26, 26, 16, 26));
        VBox.setVgrow(main, Priority.ALWAYS);
        return main;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // MY COURSES TAB
    // ══════════════════════════════════════════════════════════════════════════

    private Tab buildCoursesTab() {
        courseTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        courseTable.setPlaceholder(emptyState("Not enrolled in any courses yet", FontAwesomeSolid.BOOK));
        courseTable.getColumns().addAll(
            sCol("Course Name", "name"),
            sCol("Description", "description"),
            teacherCol()
        );
        VBox wrap = tableWrap(courseTable);
        return tabOf("My Courses", FontAwesomeSolid.BOOK, wrap);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // ASSIGNMENTS TAB
    // ══════════════════════════════════════════════════════════════════════════

    private Tab buildAssignmentsTab() {
        courseFilterBox.setMaxWidth(240);
        HBox filterBar = filterBar("Filter by course:", courseFilterBox);

        assignmentTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        assignmentTable.setPlaceholder(emptyState("No assignments found", FontAwesomeSolid.TASKS));

        TableColumn<Assignment, String> dueCol = new TableColumn<>("Due Date");
        dueCol.setCellValueFactory(new PropertyValueFactory<>("dueDate"));
        dueCol.setCellFactory(tc -> dueDateCell());

        assignmentTable.getColumns().addAll(
            sCol("Course", "courseName"),
            sCol("Title",  "title"),
            sCol("Description", "description"),
            dueCol
        );

        VBox content = new VBox(10, filterBar, assignmentTable);
        VBox.setVgrow(assignmentTable, Priority.ALWAYS);
        content.setPadding(new Insets(4));
        return tabOf("Assignments", FontAwesomeSolid.TASKS, content);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // SUBMIT WORK TAB  –  submit button is PROMINENT at the top of the card
    // ══════════════════════════════════════════════════════════════════════════

    private Tab buildSubmitTab() {
        submitCourseBox.setMaxWidth(Double.MAX_VALUE);
        submitAssignmentBox.setMaxWidth(Double.MAX_VALUE);

        // ── Browse button ────────────────────────────────────────────────────
        browseButton.getStyleClass().addAll(Styles.BUTTON_OUTLINED);
        browseButton.setGraphic(StyleUtil.fi(FontAwesomeSolid.FOLDER_OPEN, 14));
        browseButton.setMaxWidth(Double.MAX_VALUE);

        selectedFileLabel.setStyle("-fx-font-size:12px;-fx-text-fill:#6e7781;");
        selectedFileLabel.setWrapText(true);

        // ── Drop zone (compact so it always fits on screen) ───────────────────
        VBox dropZone = new VBox(8);
        dropZone.setAlignment(Pos.CENTER);
        dropZone.setPadding(new Insets(14, 10, 14, 10));
        dropZone.setStyle(
            "-fx-background-color:#f6f8fa;" +
            "-fx-background-radius:10;" +
            "-fx-border-color:#c6d9fb;" +
            "-fx-border-radius:10;" +
            "-fx-border-width:2;" +
            "-fx-border-style:dashed;");
        FontIcon pdfIcon = new FontIcon(FontAwesomeSolid.FILE_PDF);
        pdfIcon.setIconSize(28); pdfIcon.setIconColor(Color.web("#cf222e"));
        Label dropHint = new Label("Select a PDF file to upload");
        dropHint.setStyle("-fx-font-size:11px;-fx-text-fill:#6e7781;");
        dropZone.getChildren().addAll(pdfIcon, dropHint, browseButton, selectedFileLabel);

        // ── Submit button ─────────────────────────────────────────────────────
        submitButton.getStyleClass().add(Styles.LARGE);
        submitButton.setMaxWidth(Double.MAX_VALUE);

        submitMessageLabel.setWrapText(true);
        submitMessageLabel.setMaxWidth(Double.MAX_VALUE);
        submitMessageLabel.setMinHeight(0);

        // ── Upload card – compact spacing, ScrollPane wrapper ensures
        //    the "Choose PDF" area is always reachable even on small windows ───
        VBox uploadCard = new VBox(12,
            StyleUtil.sectionHeader("Submit Homework", FontAwesomeSolid.UPLOAD, StyleUtil.ACCENT),
            sep(),
            frow("Course",     FontAwesomeSolid.BOOK,  submitCourseBox),
            frow("Assignment", FontAwesomeSolid.TASKS, submitAssignmentBox),
            new VBox(6, StyleUtil.fieldLabel("PDF File"), dropZone),
            submitMessageLabel,
            submitButton
        );
        uploadCard.setStyle(StyleUtil.CARD);
        uploadCard.setPadding(new Insets(18));

        // ScrollPane wrapping: fits to width, scrolls vertically as needed
        ScrollPane uploadScroll = new ScrollPane(uploadCard);
        uploadScroll.setFitToWidth(true);
        uploadScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        uploadScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        uploadScroll.setStyle(
            "-fx-background:transparent;" +
            "-fx-background-color:transparent;" +
            "-fx-border-color:transparent;");
        uploadScroll.setMinWidth(310);
        uploadScroll.setMaxWidth(370);
        uploadScroll.setPrefWidth(350);

        // ── My submissions table ───────────────────────────────────────────────
        mySubmissionsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        mySubmissionsTable.setPlaceholder(emptyState("No submissions yet", FontAwesomeSolid.UPLOAD));

        TableColumn<Submission, String> statusCol = new TableColumn<>("Status");
        statusCol.setMaxWidth(110); statusCol.setMinWidth(100);
        statusCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus()));
        statusCol.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setGraphic(null); return; }
                setGraphic(StyleUtil.badge(v, "GRADED".equals(v)));
            }
        });

        mySubmissionsTable.getColumns().addAll(
            sCol("Assignment", "assignmentTitle"),
            sCol("Course",     "courseName"),
            sCol("File",       "originalName"),
            sCol("Submitted",  "submittedAt"),
            statusCol
        );

        // Submissions card – grows to fill remaining space
        VBox submCard = new VBox(12,
            StyleUtil.sectionHeader("My Submissions", FontAwesomeSolid.HISTORY, StyleUtil.ACCENT),
            sep(),
            mySubmissionsTable
        );
        submCard.setStyle(StyleUtil.CARD);
        submCard.setPadding(new Insets(20));
        VBox.setVgrow(mySubmissionsTable, Priority.ALWAYS);
        HBox.setHgrow(submCard, Priority.ALWAYS);

        HBox content = new HBox(20, uploadScroll, submCard);
        content.setPadding(new Insets(4));
        VBox.setVgrow(submCard, Priority.ALWAYS);
        return tabOf("Submit Work", FontAwesomeSolid.UPLOAD, content);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // MY GRADES TAB
    // ══════════════════════════════════════════════════════════════════════════

    private Tab buildGradesTab() {
        gradeTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        gradeTable.setPlaceholder(emptyState("No grades recorded yet", FontAwesomeSolid.STAR));

        TableColumn<Grade, String> gradeCol = new TableColumn<>("Grade");
        gradeCol.setMaxWidth(90); gradeCol.setMinWidth(80);
        gradeCol.setCellValueFactory(new PropertyValueFactory<>("grade"));
        gradeCol.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setGraphic(null); return; }
                setGraphic(StyleUtil.badge(v, StyleUtil.STAT_BLUE, StyleUtil.ACCENT));
            }
        });

        gradeTable.getColumns().addAll(
            sCol("Course",     "courseName"),
            sCol("Assignment", "assignmentTitle"),
            gradeCol,
            sCol("Remarks",    "remarks")
        );

        return tabOf("My Grades", FontAwesomeSolid.STAR, tableWrap(gradeTable));
    }

    // ══════════════════════════════════════════════════════════════════════════
    // UI helpers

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

    /** Wraps a table in a VBox that grows to fill available space. */
    private VBox tableWrap(TableView<?> table) {
        VBox v = new VBox(table);
        VBox.setVgrow(table, Priority.ALWAYS);
        v.setPadding(new Insets(4));
        return v;
    }

    private Tab tabOf(String label, FontAwesomeSolid icon, Node content) {
        FontIcon fi = new FontIcon(icon); fi.setIconSize(13);
        Label lbl = new Label("  " + label, fi);
        VBox.setVgrow(content, Priority.ALWAYS);
        ScrollPane tabScroll = new ScrollPane(content);
        tabScroll.setFitToWidth(true);
        tabScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        tabScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        tabScroll.setStyle(
            "-fx-background:" + StyleUtil.BG_SUBTLE + ";"
            + "-fx-background-color:" + StyleUtil.BG_SUBTLE + ";"
            + "-fx-border-color:transparent;");
        tabScroll.setPadding(new Insets(18));
        Tab t = new Tab(); t.setGraphic(lbl); t.setContent(tabScroll); t.setClosable(false);
        return t;
    }

    private VBox frow(String label, FontAwesomeSolid icon, Node ctrl) {
        HBox lrow = new HBox(6, StyleUtil.fi(icon, 12, StyleUtil.FG_MUTED), StyleUtil.fieldLabel(label));
        lrow.setAlignment(Pos.CENTER_LEFT);
        return new VBox(5, lrow, ctrl);
    }

    private HBox filterBar(String label, Control ctrl) {
        Label l = StyleUtil.fieldLabel(label);
        HBox h = new HBox(10, l, ctrl);
        h.setAlignment(Pos.CENTER_LEFT);
        h.setStyle("-fx-background-color:white;-fx-padding:8 14 8 14;" +
                   "-fx-background-radius:8;-fx-border-color:" + StyleUtil.BORDER_MUTED +
                   ";-fx-border-radius:8;-fx-border-width:1;");
        return h;
    }

    private Separator sep() {
        Separator s = new Separator();
        s.setStyle("-fx-background-color:" + StyleUtil.BORDER_MUTED + ";");
        return s;
    }

    @SuppressWarnings("unchecked")
    private <T> TableColumn<T, String> sCol(String h, String prop) {
        TableColumn<T, String> c = new TableColumn<>(h);
        c.setCellValueFactory(new PropertyValueFactory<>(prop));
        return c;
    }

    /** Teacher name column with icon and "Unassigned" fallback. */
    private TableColumn<Course, String> teacherCol() {
        TableColumn<Course, String> c = new TableColumn<>("Teacher");
        c.setCellValueFactory(new PropertyValueFactory<>("teacherName"));
        c.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null || v.isBlank()) {
                    setGraphic(StyleUtil.badge("Unassigned", StyleUtil.NEUTRAL_LIGHT, StyleUtil.NEUTRAL));
                    return;
                }
                FontIcon fi = new FontIcon(FontAwesomeSolid.CHALKBOARD_TEACHER);
                fi.setIconSize(12); fi.setIconColor(Color.web(StyleUtil.SUCCESS));
                Label l = new Label(" " + v, fi);
                l.setStyle("-fx-font-size:12px;");
                setGraphic(l);
            }
        });
        return c;
    }

    /** Colour-coded due-date pill: red = overdue, yellow = due soon, green = ok. */
    private TableCell<Assignment, String> dueDateCell() {
        return new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setGraphic(null); return; }
                try {
                    LocalDate due = LocalDate.parse(v);
                    LocalDate now = LocalDate.now();
                    boolean overdue = due.isBefore(now);
                    boolean soon    = !overdue && due.isBefore(now.plusDays(3));
                    String bg = overdue ? StyleUtil.DANGER_LIGHT  : soon ? StyleUtil.WARNING_LIGHT : StyleUtil.SUCCESS_LIGHT;
                    String fg = overdue ? StyleUtil.DANGER         : soon ? StyleUtil.WARNING        : StyleUtil.SUCCESS;
                    FontIcon cal = new FontIcon(FontAwesomeSolid.CALENDAR_ALT);
                    cal.setIconSize(11); cal.setIconColor(Color.web(fg));
                    Label lbl = new Label(" " + v, cal);
                    lbl.setStyle("-fx-background-color:"+bg+";-fx-text-fill:"+fg+";" +
                                 "-fx-font-size:11px;-fx-font-weight:bold;" +
                                 "-fx-background-radius:5;-fx-padding:2 8 2 8;");
                    setGraphic(lbl);
                } catch (Exception ex) { setText(v); setGraphic(null); }
            }
        };
    }

    private VBox emptyState(String msg, FontAwesomeSolid icon) {
        FontIcon fi = new FontIcon(icon); fi.setIconSize(32);
        fi.setIconColor(Color.web(StyleUtil.BORDER_DEFAULT));
        Label l = new Label(msg);
        l.setStyle("-fx-text-fill:" + StyleUtil.FG_MUTED + ";-fx-font-size:13px;");
        VBox v = new VBox(10, fi, l); v.setAlignment(Pos.CENTER); return v;
    }

    // ── Submit messages ───────────────────────────────────────────────────────

    public void showSubmitSuccess(String msg) {
        submitMessageLabel.setStyle(
            "-fx-background-color:#dafbe1;-fx-background-radius:8;" +
            "-fx-border-color:#b0efcc;-fx-border-radius:8;-fx-border-width:1;" +
            "-fx-padding:9 12 9 12;-fx-font-size:12px;-fx-font-weight:bold;-fx-text-fill:#1a7f37;");
        submitMessageLabel.setText("  ✓  " + msg);
    }

    public void showSubmitError(String msg) {
        submitMessageLabel.setStyle(
            "-fx-background-color:#ffebe9;-fx-background-radius:8;" +
            "-fx-border-color:#ffcecb;-fx-border-radius:8;-fx-border-width:1;" +
            "-fx-padding:9 12 9 12;-fx-font-size:12px;-fx-font-weight:bold;-fx-text-fill:#cf222e;");
        submitMessageLabel.setText("  ⚠  " + msg);
    }

    public void clearSubmitMessage() { submitMessageLabel.setStyle(""); submitMessageLabel.setText(""); }

    public void setSelectedFileName(String name) {
        boolean ok = !name.equals("No file chosen");
        FontIcon fi = ok ? StyleUtil.fi(FontAwesomeSolid.CHECK_CIRCLE, 13, StyleUtil.SUCCESS) : null;
        selectedFileLabel.setGraphic(fi);
        selectedFileLabel.setStyle(
            "-fx-font-size:12px;-fx-font-weight:" + (ok ? "bold" : "normal") + ";" +
            "-fx-text-fill:" + (ok ? StyleUtil.SUCCESS : StyleUtil.FG_MUTED) + ";");
        selectedFileLabel.setText(" " + name);
    }

    // ── Setters ────────────────────────────────────────────────────────────────

    public void setWelcomeText(String t)     { welcomeLabel.setText(t); }
    public void setCourseSummary(String t)   { summaryLabel.setText(t); }
    public void setAssignmentCount(String t) { if (statAssignments != null) statAssignments.valueLabel.setText(t); }
    public void setGradeCount(String t)      { if (statGrades      != null) statGrades.valueLabel.setText(t); }

    // ── Getters ────────────────────────────────────────────────────────────────

    public Scene getScene()      { return scene; }
    public Button getLogoutButton()               { return logoutButton; }
    public TableView<Course>     getCourseTable()        { return courseTable; }
    public ChoiceBox<Course>     getCourseFilterBox()    { return courseFilterBox; }
    public TableView<Assignment> getAssignmentTable()    { return assignmentTable; }
    public ChoiceBox<Course>     getSubmitCourseBox()    { return submitCourseBox; }
    public ChoiceBox<Assignment> getSubmitAssignmentBox(){ return submitAssignmentBox; }
    public Button                getBrowseButton()       { return browseButton; }
    public Button                getSubmitButton()       { return submitButton; }
    public TableView<Submission> getMySubmissionsTable() { return mySubmissionsTable; }
    public TableView<Grade>      getGradeTable()         { return gradeTable; }
}
