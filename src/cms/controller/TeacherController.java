package cms.controller;

import cms.model.*;
import cms.util.AppContext;
import cms.util.ValidationUtil;
import cms.view.MainApp;
import cms.view.TeacherDashboardView;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.awt.Desktop;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Teacher Controller:
 * - CRUD assignments for their courses
 * - View, open (PDF), and grade student submissions with remarks
 * - Delete grades
 */
public class TeacherController {

    private final TeacherDashboardView view;
    private final AppContext ctx = AppContext.getInstance();
    private final User me;

    public TeacherController(TeacherDashboardView view) {
        this.view = view;
        this.me   = ctx.getCurrentUser();
        bindEvents();
        loadAll();
    }

    // ── Binding ────────────────────────────────────────────────────────────────

    private void bindEvents() {
        view.getLogoutButton().setOnAction(e -> { ctx.logout(); MainApp.showLogin(); });
        view.getCourseFilterBox().setOnAction(e -> refreshAssignmentTable());
        view.getAddAssignmentButton().setOnAction(e -> handleAddAssignment());
        view.getClearAssignmentFormButton().setOnAction(e -> clearAssignmentForm());
        view.getSubmCourseFilter().setOnAction(e -> refreshSubmissions());
    }

    // ── Load ──────────────────────────────────────────────────────────────────

    private void loadAll() {
        List<Course> myCourses = ctx.getCourseDAO().findByTeacherId(me.getId());
        view.setWelcomeText("Welcome, " + me.getFullName());
        view.setCourseSummary(myCourses.size() + " course(s) assigned");

        // Populate course combos
        var obs = FXCollections.observableArrayList(myCourses);
        view.getCourseFilterBox().setItems(obs);
        view.getAssignmentCourseBox().setItems(obs);
        updateStatCards();
        view.getSubmCourseFilter().setItems(FXCollections.observableArrayList(myCourses));

        refreshAssignmentTable();
        refreshSubmissions();
        refreshGradeTable();
        refreshRoster();
    }

    // ══════════════════════════════════════════════════════════════════════════
    // ASSIGNMENTS
    // ══════════════════════════════════════════════════════════════════════════

    private void refreshAssignmentTable() {
        Course sel = view.getCourseFilterBox().getValue();
        List<Assignment> list = (sel == null)
            ? ctx.getCourseDAO().findByTeacherId(me.getId()).stream()
                .flatMap(c -> ctx.getAssignmentDAO().findByCourseId(c.getId()).stream())
                .collect(Collectors.toList())
            : ctx.getAssignmentDAO().findByCourseId(sel.getId());
        view.getAssignmentTable().setItems(FXCollections.observableArrayList(list));
    }

    private void handleAddAssignment() {
        view.clearMessage();
        Course course = view.getAssignmentCourseBox().getValue();
        String title  = view.getAssignmentTitleField().getText().trim();
        String desc   = view.getAssignmentDescField().getText().trim();
        String due    = view.getDueDateString();

        if (course == null) { view.showError("Please select a course."); return; }
        String err = ValidationUtil.validateAssignmentFields(title, desc, due);
        if (err != null) { view.showError(err); return; }

        Assignment a = new Assignment();
        a.setCourseId(course.getId()); a.setCourseName(course.getName());
        a.setTitle(title); a.setDescription(desc); a.setDueDate(due);
        ctx.getAssignmentDAO().add(a);

        view.showSuccess("Assignment \"" + title + "\" created.");
        clearAssignmentForm();
        loadAll();
    }

    public void handleDeleteAssignment(Assignment a) {
        if (confirm("Delete assignment: " + a.getTitle() + "?")) {
            ctx.getAssignmentDAO().deleteById(a.getId());
            view.showSuccess("Assignment deleted.");
            loadAll();
        }
    }

    private void clearAssignmentForm() {
        view.getAssignmentCourseBox().setValue(null);
        view.getAssignmentTitleField().clear();
        view.getAssignmentDescField().clear();
        view.clearDueDatePicker();
    }

    // ══════════════════════════════════════════════════════════════════════════
    // SUBMISSIONS
    // ══════════════════════════════════════════════════════════════════════════

    private void refreshSubmissions() {
        Course filter = view.getSubmCourseFilter().getValue();
        List<Course> myCourses = ctx.getCourseDAO().findByTeacherId(me.getId());

        List<Submission> submissions;
        if (filter != null) {
            submissions = ctx.getSubmissionDAO().findByCourseId(filter.getId());
        } else {
            submissions = myCourses.stream()
                .flatMap(c -> ctx.getSubmissionDAO().findByCourseId(c.getId()).stream())
                .collect(Collectors.toList());
        }
        view.getSubmissionTable().setItems(FXCollections.observableArrayList(submissions));
    }

    /** Called by the ChoiceBox onAction binding in view. */
    public void refreshSubmissionsForFilter() { refreshSubmissions(); }

    /** Open the PDF in the system's default viewer. */
    public void handleViewPdf(Submission s) {
        Path file = ctx.getSubmissionDAO().resolveFile(s);
        if (!Files.exists(file)) {
            showAlert("File Not Found",
                "The submitted file could not be found:\n" + file.toAbsolutePath());
            return;
        }
        if (!Desktop.isDesktopSupported()) {
            showAlert("Unsupported", "Desktop API not available on this system.");
            return;
        }
        new Thread(() -> {
            try {
                Desktop.getDesktop().open(file.toFile());
            } catch (IOException ex) {
                Platform.runLater(() ->
                    showAlert("Cannot Open File", ex.getMessage()));
            }
        }).start();
    }

    /**
     * Show a grade dialog for a submission.
     * Pre-fills existing grade/remarks if already graded.
     */
    public void handleGradeSubmission(Submission submission) {
        // Build custom dialog
        Dialog<ButtonType> dlg = new Dialog<>();
        dlg.setTitle("Grade Submission");
        dlg.setHeaderText("Student: " + submission.getStudentName() +
                          "\nAssignment: " + submission.getAssignmentTitle());
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        // Pre-fill existing grade if any
        Optional<Grade> existingGrade = ctx.getGradeDAO()
            .findByStudentAndAssignment(submission.getStudentId(), submission.getAssignmentId());

        TextField gradeField = new TextField(existingGrade.map(Grade::getGrade).orElse(""));
        gradeField.setPromptText("e.g. A, B+, 95");

        TextArea remarksArea = new TextArea(existingGrade.map(Grade::getRemarks).orElse(""));
        remarksArea.setPromptText("Optional feedback / comments for the student…");
        remarksArea.setPrefRowCount(4);
        remarksArea.setWrapText(true);

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(10);
        grid.setPadding(new Insets(16));
        Label gLbl = new Label("Grade:");  gLbl.setStyle("-fx-font-weight:bold;");
        Label rLbl = new Label("Remarks:"); rLbl.setStyle("-fx-font-weight:bold;");
        grid.add(gLbl, 0, 0); grid.add(gradeField, 1, 0);
        grid.add(rLbl, 0, 1); grid.add(remarksArea, 1, 1);
        GridPane.setHgrow(remarksArea, Priority.ALWAYS);
        GridPane.setHgrow(gradeField, Priority.ALWAYS);
        dlg.getDialogPane().setContent(grid);
        dlg.getDialogPane().setPrefWidth(420);

        dlg.showAndWait().ifPresent(btn -> {
            if (btn != ButtonType.OK) return;

            String gradeVal = gradeField.getText().trim();
            String remarks  = remarksArea.getText().trim();

            String err = ValidationUtil.validateGradeField(gradeVal);
            if (err != null) { showAlert("Invalid Grade", err); return; }

            if (existingGrade.isPresent()) {
                Grade g = existingGrade.get();
                g.setGrade(gradeVal); g.setRemarks(remarks);
                ctx.getGradeDAO().update(g);
            } else {
                Grade g = new Grade();
                g.setStudentId(submission.getStudentId());
                g.setStudentName(submission.getStudentName());
                g.setCourseId(submission.getCourseId());
                g.setCourseName(submission.getCourseName());
                g.setAssignmentId(submission.getAssignmentId());
                g.setAssignmentTitle(submission.getAssignmentTitle());
                g.setGrade(gradeVal); g.setRemarks(remarks);
                ctx.getGradeDAO().add(g);
            }

            // Mark submission as GRADED
            submission.setStatus(Submission.Status.GRADED.name());
            ctx.getSubmissionDAO().update(submission);

            view.showSuccess("Grade saved for " + submission.getStudentName() + ".");
            refreshSubmissions();
            refreshGradeTable();
        });
    }

    // ══════════════════════════════════════════════════════════════════════════
    // GRADES
    // ══════════════════════════════════════════════════════════════════════════

    private void refreshGradeTable() {
        List<Course> myCourses = ctx.getCourseDAO().findByTeacherId(me.getId());
        List<Grade> grades = myCourses.stream()
            .flatMap(c -> ctx.getGradeDAO().findByCourseId(c.getId()).stream())
            .collect(Collectors.toList());
        view.getGradeTable().setItems(FXCollections.observableArrayList(grades));
    }

    public void handleDeleteGrade(Grade grade) {
        if (confirm("Delete grade for " + grade.getStudentName() + "?")) {
            ctx.getGradeDAO().deleteById(grade.getId());
            // Reset submission status back to SUBMITTED
            ctx.getSubmissionDAO()
               .findByAssignmentId(grade.getAssignmentId())
               .stream()
               .filter(s -> s.getStudentId().equals(grade.getStudentId()))
               .findFirst()
               .ifPresent(s -> {
                   s.setStatus(Submission.Status.SUBMITTED.name());
                   ctx.getSubmissionDAO().update(s);
               });
            view.showSuccess("Grade deleted."); refreshGradeTable(); refreshSubmissions();
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // ROSTER
    // ══════════════════════════════════════════════════════════════════════════

    private void refreshRoster() {
        List<Course> myCourses = ctx.getCourseDAO().findByTeacherId(me.getId());
        List<Enrollment> enrollments = myCourses.stream()
            .flatMap(c -> ctx.getEnrollmentDAO().findByCourseId(c.getId()).stream())
            .collect(Collectors.toList());
        view.getRosterTable().setItems(FXCollections.observableArrayList(enrollments));
    }


    // ── Stat cards ─────────────────────────────────────────────────────────────

    private void updateStatCards() {
        java.util.List<cms.model.Course> myCourses = ctx.getCourseDAO().findByTeacherId(me.getId());
        long assigns = myCourses.stream()
            .mapToLong(c -> ctx.getAssignmentDAO().findByCourseId(c.getId()).size()).sum();
        long submissions = myCourses.stream()
            .mapToLong(c -> ctx.getSubmissionDAO().findByCourseId(c.getId()).size()).sum();
        long graded = ctx.getSubmissionDAO().readAll().stream()
            .filter(s -> myCourses.stream().anyMatch(c -> c.getId().equals(s.getCourseId())))
            .filter(cms.model.Submission::isGraded).count();
        long students = myCourses.stream()
            .flatMap(c -> ctx.getEnrollmentDAO().findByCourseId(c.getId()).stream())
            .map(cms.model.Enrollment::getStudentId)
            .distinct().count();
        if (view.statAssignments != null) view.statAssignments.valueLabel.setText(String.valueOf(assigns));
        if (view.statSubmissions != null) view.statSubmissions.valueLabel.setText(String.valueOf(submissions));
        if (view.statGraded      != null) view.statGraded.valueLabel.setText(String.valueOf(graded));
        if (view.statStudents    != null) view.statStudents.valueLabel.setText(String.valueOf(students));
    }

    // ── Utility ────────────────────────────────────────────────────────────────

    private boolean confirm(String msg) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION);
        a.setHeaderText(null); a.setContentText(msg);
        return a.showAndWait().filter(b -> b == ButtonType.OK).isPresent();
    }

    private void showAlert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING);
        a.setTitle(title); a.setHeaderText(null); a.setContentText(msg); a.show();
    }
}
