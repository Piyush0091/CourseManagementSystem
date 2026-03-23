package cms.controller;

import cms.model.*;
import cms.util.AppContext;
import cms.view.MainApp;
import cms.view.StudentDashboardView;
import javafx.collections.FXCollections;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Student Controller – view courses/assignments/grades and submit PDF homework.
 */
public class StudentController {

    private final StudentDashboardView view;
    private final AppContext ctx = AppContext.getInstance();
    private final User me;

    /** The PDF file path currently staged for upload. */
    private Path selectedFilePath;

    public StudentController(StudentDashboardView view) {
        this.view = view;
        this.me   = ctx.getCurrentUser();
        bindEvents();
        loadAll();
    }

    // ── Event binding ──────────────────────────────────────────────────────────

    private void bindEvents() {
        view.getLogoutButton().setOnAction(e -> { ctx.logout(); MainApp.showLogin(); });
        view.getCourseFilterBox().setOnAction(e -> refreshAssignments());
        view.getSubmitCourseBox().setOnAction(e -> refreshSubmitAssignments());
        view.getBrowseButton().setOnAction(e -> handleBrowse());
        view.getSubmitButton().setOnAction(e -> handleSubmit());
    }

    // ── Data load ──────────────────────────────────────────────────────────────

    private void loadAll() {
        view.setWelcomeText("Welcome, " + me.getFullName());

        List<Enrollment> enrollments = ctx.getEnrollmentDAO().findByStudentId(me.getId());
        List<Course> myCourses = enrollments.stream()
            .map(e -> ctx.getCourseDAO().findById(e.getCourseId()).orElse(null))
            .filter(c -> c != null)
            .collect(Collectors.toList());

        view.setCourseSummary(myCourses.size() + " enrolled course(s)");
        view.getCourseTable().setItems(FXCollections.observableArrayList(myCourses));

        // course filter combos
        var obs = FXCollections.observableArrayList(myCourses);
        view.getCourseFilterBox().setItems(obs);
        view.getSubmitCourseBox().setItems(obs);

        long totalAssign = myCourses.stream()
            .mapToLong(c -> ctx.getAssignmentDAO().findByCourseId(c.getId()).size()).sum();
        long totalGrades = ctx.getGradeDAO().findByStudentId(me.getId()).size();

        view.setAssignmentCount(totalAssign + " total assignment(s)");
        view.setGradeCount(totalGrades + " graded item(s)");

        refreshAssignments();
        refreshGrades();
        refreshMySubmissions();
    }

    // ── Assignments ────────────────────────────────────────────────────────────

    private void refreshAssignments() {
        Course sel = view.getCourseFilterBox().getValue();
        List<Assignment> list = (sel != null)
            ? ctx.getAssignmentDAO().findByCourseId(sel.getId())
            : ctx.getEnrollmentDAO().findByStudentId(me.getId()).stream()
                .flatMap(e -> ctx.getAssignmentDAO().findByCourseId(e.getCourseId()).stream())
                .collect(Collectors.toList());
        view.getAssignmentTable().setItems(FXCollections.observableArrayList(list));
    }

    // ── Submit course ➜ assignment chain ───────────────────────────────────────

    private void refreshSubmitAssignments() {
        Course c = view.getSubmitCourseBox().getValue();
        if (c == null) { view.getSubmitAssignmentBox().getItems().clear(); return; }
        List<Assignment> assignments = ctx.getAssignmentDAO().findByCourseId(c.getId());
        view.getSubmitAssignmentBox().setItems(FXCollections.observableArrayList(assignments));
    }

    // ── Browse PDF ─────────────────────────────────────────────────────────────

    private void handleBrowse() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Select Homework PDF");
        fc.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("PDF Documents", "*.pdf"));

        // Get a stage reference from any node
        Stage owner = (Stage) view.getBrowseButton().getScene().getWindow();
        File chosen = fc.showOpenDialog(owner);

        if (chosen != null) {
            selectedFilePath = chosen.toPath();
            view.setSelectedFileName(chosen.getName());
            view.clearSubmitMessage();
        }
    }

    // ── Submit PDF ─────────────────────────────────────────────────────────────

    private void handleSubmit() {
        view.clearSubmitMessage();
        Course     course     = view.getSubmitCourseBox().getValue();
        Assignment assignment = view.getSubmitAssignmentBox().getValue();

        if (course == null) {
            view.showSubmitError("Please select a course."); return;
        }
        if (assignment == null) {
            view.showSubmitError("Please select an assignment."); return;
        }
        if (selectedFilePath == null) {
            view.showSubmitError("Please choose a PDF file to upload."); return;
        }

        try {
            ctx.getSubmissionDAO().submit(
                selectedFilePath,
                me.getId(), me.getFullName(),
                assignment.getId(), assignment.getTitle(),
                course.getId(), course.getName()
            );

            view.showSubmitSuccess(
                "\"" + selectedFilePath.getFileName() + "\" submitted successfully!");

            // Reset form
            view.getSubmitCourseBox().setValue(null);
            view.getSubmitAssignmentBox().getItems().clear();
            view.setSelectedFileName("No file selected");
            selectedFilePath = null;

            refreshMySubmissions();

        } catch (Exception ex) {
            view.showSubmitError("Upload failed: " + ex.getMessage());
        }
    }

    // ── My Submissions ────────────────────────────────────────────────────────

    private void refreshMySubmissions() {
        List<Submission> subs = ctx.getSubmissionDAO().findByStudentId(me.getId());
        view.getMySubmissionsTable().setItems(FXCollections.observableArrayList(subs));
    }

    // ── Grades ────────────────────────────────────────────────────────────────

    private void refreshGrades() {
        List<Grade> grades = ctx.getGradeDAO().findByStudentId(me.getId());
        view.getGradeTable().setItems(FXCollections.observableArrayList(grades));
        view.setGradeCount(grades.size() + " graded item(s)");
    }
}
