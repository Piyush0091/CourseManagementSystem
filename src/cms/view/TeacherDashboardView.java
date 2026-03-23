package cms.view;

import atlantafx.base.theme.Styles;
import cms.controller.TeacherController;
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
import java.time.format.DateTimeParseException;

/**
 * Teacher Dashboard – polished with stat cards, icon tabs, coloured badges.
 */
public class TeacherDashboardView {

    // Shared
    private final Button logoutButton = StyleUtil.logoutBtn();
    private final Label  messageLabel = new Label();
    private final Label  welcomeLabel = new Label("Welcome");
    private final Label  summaryLabel = new Label();

    // Assignments
    private final ChoiceBox<Course>     courseFilterBox           = new ChoiceBox<>();
    private final ChoiceBox<Course>     assignmentCourseBox       = new ChoiceBox<>();
    private final TextField             assignmentTitleField      = new TextField();
    private final TextArea              assignmentDescField       = new TextArea();
    private final DatePicker            assignmentDueDatePicker   = new DatePicker();
    private final Button                addAssignmentButton       = StyleUtil.accentBtn("Add Assignment", FontAwesomeSolid.PLUS);
    private final Button                clearAssignmentFormButton = StyleUtil.outlineBtn("Clear", FontAwesomeSolid.ERASER);
    private final TableView<Assignment> assignmentTable           = new TableView<>();

    // Submissions
    private final TableView<Submission> submissionTable  = new TableView<>();
    private final ChoiceBox<Course>     submCourseFilter = new ChoiceBox<>();

    // Grades
    private final TableView<Grade>      gradeTable = new TableView<>();

    // Roster
    private final TableView<Enrollment> rosterTable = new TableView<>();

    // Stat cards
    public StyleUtil.StatCard statAssignments, statSubmissions, statGraded, statStudents;

    private final Scene scene;
    private TeacherController controller;

    public TeacherDashboardView() { scene = buildScene(); }
    public void setController(TeacherController c) { this.controller = c; }

    // ── Scene ──────────────────────────────────────────────────────────────────

    private Scene buildScene() {
        ScrollPane sidebar = buildSidebar();
        VBox main    = buildMain();
        SplitPane sp = new SplitPane(sidebar, main);
        sp.setDividerPositions(0.19);
        SplitPane.setResizableWithParent(sidebar, false);
        // Remove SplitPane default padding/border
        sp.setStyle("-fx-box-border:transparent;-fx-padding:0;");
        return new Scene(sp, 1200, 760);
    }

    // ── Sidebar ────────────────────────────────────────────────────────────────

    private ScrollPane buildSidebar() {
        HBox appTitle = StyleUtil.cmsLogo(20, 18, "#1a73e8", "#1a73e8");

        StackPane avatar = StyleUtil.avatar("TE", "#1a73e8");
        welcomeLabel.setStyle("-fx-font-size:13px;-fx-font-weight:bold;-fx-text-fill:#24292f;");
        summaryLabel.setStyle("-fx-font-size:11px;-fx-text-fill:#6e7781;");
        Label roleTag = StyleUtil.badge("TEACHER", StyleUtil.ACCENT_LIGHT, StyleUtil.ACCENT);
        roleTag.setStyle(roleTag.getStyle()+"-fx-font-size:10px;");

        HBox userRow = new HBox(10, avatar, new VBox(3, welcomeLabel, summaryLabel));
        userRow.setAlignment(Pos.CENTER_LEFT);

        Region spacer = new Region(); VBox.setVgrow(spacer, Priority.ALWAYS);

        VBox sb = new VBox(6,
            appTitle, StyleUtil.sidebarSep(),
            userRow,  StyleUtil.sidebarSep(),
            navSectionLabel("PORTAL"),
            StyleUtil.navBtn("Assignments",   FontAwesomeSolid.TASKS),
            StyleUtil.navBtn("Submissions",   FontAwesomeSolid.INBOX),
            StyleUtil.navBtn("Grades",        FontAwesomeSolid.STAR),
            StyleUtil.navBtn("Student Roster",FontAwesomeSolid.USERS),
            spacer, StyleUtil.sidebarSep(), logoutButton
        );
        sb.setPrefWidth(225);
        sb.setPadding(new Insets(22,10,16,10));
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

    // ── Main content ───────────────────────────────────────────────────────────

    private VBox buildMain() {
        Label pageTitle = new Label("Teacher Dashboard");
        pageTitle.setStyle("-fx-font-size:22px;-fx-font-weight:bold;-fx-text-fill:"+StyleUtil.FG_DEFAULT+";");
        Label pageSub = new Label("Create assignments, review submissions, and manage grades");
        pageSub.setStyle("-fx-font-size:13px;-fx-text-fill:"+StyleUtil.FG_MUTED+";");

        // Stat cards
        statAssignments = new StyleUtil.StatCard("Assignments","0",FontAwesomeSolid.TASKS,     StyleUtil.STAT_BLUE,  StyleUtil.ACCENT);
        statSubmissions = new StyleUtil.StatCard("Submissions","0",FontAwesomeSolid.INBOX,     StyleUtil.STAT_ORANGE,StyleUtil.WARNING);
        statGraded      = new StyleUtil.StatCard("Graded",     "0",FontAwesomeSolid.CHECK,     StyleUtil.STAT_GREEN, StyleUtil.SUCCESS);
        statStudents    = new StyleUtil.StatCard("Students",   "0",FontAwesomeSolid.USER_GRADUATE,StyleUtil.STAT_PURPLE,"#8250df");
        HBox stats = new HBox(14, statAssignments, statSubmissions, statGraded, statStudents);
        stats.setMaxWidth(Double.MAX_VALUE);

        messageLabel.setWrapText(true); messageLabel.setMaxWidth(Double.MAX_VALUE);

        TabPane tabs = new TabPane(
            buildAssignmentsTab(),
            buildSubmissionsTab(),
            buildGradesTab(),
            buildRosterTab()
        );
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.getStyleClass().add(Styles.TABS_CLASSIC);
        VBox.setVgrow(tabs, Priority.ALWAYS);

        VBox main = new VBox(16, new VBox(2,pageTitle,pageSub), stats, messageLabel, tabs);
        main.setPadding(new Insets(24,24,16,24));
        VBox.setVgrow(main, Priority.ALWAYS);
        return main;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // ASSIGNMENTS TAB
    // ══════════════════════════════════════════════════════════════════════════

    private Tab buildAssignmentsTab() {
        assignmentCourseBox.setMaxWidth(Double.MAX_VALUE);
        assignmentDescField.setPrefRowCount(4); assignmentDescField.setWrapText(true);
        assignmentDueDatePicker.setMaxWidth(Double.MAX_VALUE);
        assignmentDueDatePicker.setPromptText("Pick a date");
        configure(assignmentTitleField, "e.g. Week 3 Homework");
        courseFilterBox.setMaxWidth(200);

        VBox formCard = formCard("New Assignment", FontAwesomeSolid.TASKS,
            frow("Course",      FontAwesomeSolid.BOOK,          assignmentCourseBox),
            frow("Title",       FontAwesomeSolid.HEADING,       assignmentTitleField),
            frow("Description", FontAwesomeSolid.ALIGN_LEFT,    assignmentDescField),
            frow("Due Date",    FontAwesomeSolid.CALENDAR_ALT,  assignmentDueDatePicker),
            btnRow(addAssignmentButton, clearAssignmentFormButton)
        );

        HBox filterRow = filterRow("Filter by course:", courseFilterBox);

        assignmentTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        assignmentTable.setPlaceholder(emptyState("No assignments yet", FontAwesomeSolid.TASKS));

        // Coloured due-date cell
        TableColumn<Assignment,String> dueCol = new TableColumn<>("Due Date");
        dueCol.setCellValueFactory(new PropertyValueFactory<>("dueDate"));
        dueCol.setCellFactory(tc -> dueDateCell());

        assignmentTable.getColumns().addAll(
            sCol("Course","courseName"), sCol("Title","title"),
            sCol("Description","description"), dueCol,
            actionCol(a -> controller.handleDeleteAssignment(a),
                      StyleUtil.dangerBtn("Delete", FontAwesomeSolid.TRASH_ALT))
        );

        VBox tableContent = new VBox(10, filterRow, assignmentTable);
        VBox.setVgrow(assignmentTable, Priority.ALWAYS);
        HBox content = new HBox(16, vScroll(formCard), tableCard("My Assignments", FontAwesomeSolid.TASKS, tableContent));
        HBox.setHgrow(content.getChildren().get(1), Priority.ALWAYS);
        return tabOf("Assignments", FontAwesomeSolid.TASKS, content);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // SUBMISSIONS TAB
    // ══════════════════════════════════════════════════════════════════════════

    private Tab buildSubmissionsTab() {
        submCourseFilter.setMaxWidth(220);

        HBox filterRow = filterRow("Filter by course:", submCourseFilter);

        submissionTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        submissionTable.setPlaceholder(emptyState("No submissions yet", FontAwesomeSolid.INBOX));

        // Status badge cell
        TableColumn<Submission,String> statusCol = new TableColumn<>("Status");
        statusCol.setMaxWidth(110); statusCol.setMinWidth(100);
        statusCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus()));
        statusCol.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty||v==null){setGraphic(null);return;}
                setGraphic(StyleUtil.badge(v, "GRADED".equals(v)));
            }
        });

        // Actions column
        TableColumn<Submission,Void> actCol = new TableColumn<>("Actions");
        actCol.setMinWidth(200);
        actCol.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty){setGraphic(null);return;}
                Submission s = getTableView().getItems().get(getIndex());
                Button viewBtn  = StyleUtil.outlineBtn("View PDF", FontAwesomeSolid.FILE_PDF);
                Button gradeBtn = StyleUtil.accentBtn("Grade",     FontAwesomeSolid.STAR);
                viewBtn.setOnAction(e  -> controller.handleViewPdf(s));
                gradeBtn.setOnAction(e -> controller.handleGradeSubmission(s));
                HBox h = new HBox(6, viewBtn, gradeBtn);
                setGraphic(h);
            }
        });

        submissionTable.getColumns().addAll(
            sCol("Student","studentName"), sCol("Course","courseName"),
            sCol("Assignment","assignmentTitle"), sCol("Submitted","submittedAt"),
            sCol("File","originalName"), statusCol, actCol
        );

        VBox content = new VBox(10, filterRow, submissionTable);
        content.setPadding(new Insets(4));
        VBox.setVgrow(submissionTable, Priority.ALWAYS);
        submCourseFilter.setOnAction(e -> controller.refreshSubmissionsForFilter());
        return tabOf("Submissions", FontAwesomeSolid.INBOX, content);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // GRADES TAB
    // ══════════════════════════════════════════════════════════════════════════

    private Tab buildGradesTab() {
        gradeTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        gradeTable.setPlaceholder(emptyState("No grades recorded yet", FontAwesomeSolid.STAR));

        TableColumn<Grade,String> gradeCol = new TableColumn<>("Grade");
        gradeCol.setCellValueFactory(new PropertyValueFactory<>("grade"));
        gradeCol.setMaxWidth(80); gradeCol.setMinWidth(70);
        gradeCol.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty||v==null){setGraphic(null);return;}
                setGraphic(StyleUtil.badge(v, StyleUtil.STAT_BLUE, StyleUtil.ACCENT));
            }
        });

        gradeTable.getColumns().addAll(
            sCol("Student","studentName"), sCol("Course","courseName"),
            sCol("Assignment","assignmentTitle"), gradeCol,
            sCol("Remarks","remarks"),
            actionCol(g -> controller.handleDeleteGrade(g),
                      StyleUtil.dangerBtn("Delete", FontAwesomeSolid.TRASH_ALT))
        );

        VBox content = new VBox(gradeTable);
        VBox.setVgrow(gradeTable, Priority.ALWAYS);
        return tabOf("Grades", FontAwesomeSolid.STAR, content);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // ROSTER TAB
    // ══════════════════════════════════════════════════════════════════════════

    private Tab buildRosterTab() {
        rosterTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        rosterTable.setPlaceholder(emptyState("No students enrolled yet", FontAwesomeSolid.USERS));
        rosterTable.getColumns().addAll(
            sCol("Student","studentName"), sCol("Course","courseName"));

        VBox content = new VBox(rosterTable);
        VBox.setVgrow(rosterTable, Priority.ALWAYS);
        return tabOf("Student Roster", FontAwesomeSolid.USERS, content);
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

    private Tab tabOf(String label, FontAwesomeSolid icon, Node content) {
        FontIcon fi = new FontIcon(icon); fi.setIconSize(13);
        Label lbl = new Label("  "+label, fi);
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
        for (Node r: rows) card.getChildren().add(r);
        card.setStyle(StyleUtil.CARD);
        card.setPadding(new Insets(22));
        card.setMinWidth(265); card.setMaxWidth(300);
        return card;
    }

    private VBox tableCard(String title, FontAwesomeSolid icon, Node content) {
        HBox header = StyleUtil.sectionHeader(title, icon, StyleUtil.ACCENT);
        VBox card = new VBox(12, header, sep(), content);
        card.setStyle(StyleUtil.CARD);
        card.setPadding(new Insets(18));
        VBox.setVgrow(content, Priority.ALWAYS);
        return card;
    }

    private VBox frow(String label, FontAwesomeSolid icon, Node ctrl) {
        HBox lrow = new HBox(6, StyleUtil.fi(icon,12,StyleUtil.FG_MUTED), StyleUtil.fieldLabel(label));
        lrow.setAlignment(Pos.CENTER_LEFT);
        return new VBox(5, lrow, ctrl);
    }

    private HBox filterRow(String label, Control ctrl) {
        Label l = StyleUtil.fieldLabel(label);
        HBox h = new HBox(10, l, ctrl); h.setAlignment(Pos.CENTER_LEFT);
        h.setStyle("-fx-background-color:white;-fx-padding:8 12 8 12;" +
                   "-fx-background-radius:8;-fx-border-color:"+StyleUtil.BORDER_MUTED+
                   ";-fx-border-radius:8;-fx-border-width:1;");
        return h;
    }

    private HBox btnRow(Button... btns) {
        HBox h = new HBox(8, btns); h.setAlignment(Pos.CENTER_LEFT); return h;
    }

    @SuppressWarnings("unchecked")
    private <T> TableColumn<T,String> sCol(String h, String prop) {
        TableColumn<T,String> c = new TableColumn<>(h);
        c.setCellValueFactory(new PropertyValueFactory<>(prop)); return c;
    }

    @FunctionalInterface interface RowCb<T> { void run(T item); }

    private <T> TableColumn<T,Void> actionCol(RowCb<T> cb, Button proto) {
        TableColumn<T,Void> col = new TableColumn<>("Action");
        col.setMinWidth(90); col.setMaxWidth(110);
        col.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty){setGraphic(null);return;}
                Button b = cloneBtn(proto);
                b.setOnAction(e -> cb.run(getTableView().getItems().get(getIndex())));
                setGraphic(b);
            }
        });
        return col;
    }

    /** Colour-code due dates: overdue = red, due soon = yellow, ok = green. */
    private TableCell<Assignment,String> dueDateCell() {
        return new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty||v==null){setGraphic(null);return;}
                try {
                    LocalDate due = LocalDate.parse(v);
                    LocalDate now = LocalDate.now();
                    boolean overdue = due.isBefore(now);
                    boolean soon    = !overdue && due.isBefore(now.plusDays(3));
                    String bg = overdue ? StyleUtil.DANGER_LIGHT : soon ? StyleUtil.WARNING_LIGHT : StyleUtil.SUCCESS_LIGHT;
                    String fg = overdue ? StyleUtil.DANGER : soon ? StyleUtil.WARNING : StyleUtil.SUCCESS;
                    FontIcon cal = new FontIcon(FontAwesomeSolid.CALENDAR_ALT);
                    cal.setIconSize(11); cal.setIconColor(Color.web(fg));
                    Label lbl = new Label(" "+v, cal);
                    lbl.setStyle("-fx-background-color:"+bg+";-fx-text-fill:"+fg+";" +
                                 "-fx-font-size:11px;-fx-font-weight:bold;" +
                                 "-fx-background-radius:5;-fx-padding:2 8 2 8;");
                    setGraphic(lbl);
                } catch (Exception ex) {
                    setText(v); setGraphic(null);
                }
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
        FontIcon fi = new FontIcon(icon); fi.setIconSize(32);
        fi.setIconColor(Color.web(StyleUtil.BORDER_DEFAULT));
        Label l = new Label(msg);
        l.setStyle("-fx-text-fill:"+StyleUtil.FG_MUTED+";-fx-font-size:13px;");
        VBox v = new VBox(10, fi, l); v.setAlignment(Pos.CENTER); return v;
    }

    private Separator sep() {
        Separator s = new Separator();
        s.setStyle("-fx-background-color:"+StyleUtil.BORDER_MUTED+";"); return s;
    }

    private Label navSectionLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size:10px;-fx-font-weight:bold;-fx-text-fill:"+StyleUtil.SIDEBAR_MUTED+";-fx-padding:6 0 2 14;");
        return l;
    }

    private void configure(TextField f, String p) { f.setPromptText(p); f.setMaxWidth(Double.MAX_VALUE); }

    // ── Messages ──────────────────────────────────────────────────────────────

    public void showError(String msg) {
        messageLabel.setStyle(
            "-fx-background-color:"+StyleUtil.DANGER_LIGHT+";-fx-background-radius:8;" +
            "-fx-border-color:#ffcecb;-fx-border-radius:8;-fx-border-width:1;" +
            "-fx-padding:10 14 10 14;-fx-font-size:12px;-fx-font-weight:bold;-fx-text-fill:"+StyleUtil.DANGER+";");
        messageLabel.setText("  ⚠  " + msg);
    }

    public void showSuccess(String msg) {
        messageLabel.setStyle(
            "-fx-background-color:"+StyleUtil.SUCCESS_LIGHT+";-fx-background-radius:8;" +
            "-fx-border-color:#b0efcc;-fx-border-radius:8;-fx-border-width:1;" +
            "-fx-padding:10 14 10 14;-fx-font-size:12px;-fx-font-weight:bold;-fx-text-fill:"+StyleUtil.SUCCESS+";");
        messageLabel.setText("  ✓  " + msg);
    }

    public void clearMessage() { messageLabel.setStyle(""); messageLabel.setText(""); }
    public void setWelcomeText(String t)  { welcomeLabel.setText(t); }
    public void setCourseSummary(String t){ summaryLabel.setText(t); }

    // ── Getters ────────────────────────────────────────────────────────────────

    public Scene getScene()                              { return scene; }
    public Button getLogoutButton()                      { return logoutButton; }
    public ChoiceBox<Course>  getCourseFilterBox()       { return courseFilterBox; }
    public ChoiceBox<Course>  getAssignmentCourseBox()   { return assignmentCourseBox; }
    public TextField getAssignmentTitleField()           { return assignmentTitleField; }
    public TextArea  getAssignmentDescField()             { return assignmentDescField; }
    public DatePicker getAssignmentDueDatePicker()       { return assignmentDueDatePicker; }
    public Button getAddAssignmentButton()               { return addAssignmentButton; }
    public Button getClearAssignmentFormButton()         { return clearAssignmentFormButton; }
    public TableView<Assignment> getAssignmentTable()    { return assignmentTable; }
    public TableView<Submission> getSubmissionTable()    { return submissionTable; }
    public ChoiceBox<Course>     getSubmCourseFilter()   { return submCourseFilter; }
    public TableView<Grade>      getGradeTable()         { return gradeTable; }
    public TableView<Enrollment> getRosterTable()        { return rosterTable; }

    public String getDueDateString() {
        LocalDate d = assignmentDueDatePicker.getValue();
        return d != null ? d.toString() : "";
    }
    public void clearDueDatePicker() { assignmentDueDatePicker.setValue(null); }
}
