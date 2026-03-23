package cms.controller;

import cms.model.*;
import cms.util.AppContext;
import cms.util.ValidationUtil;
import cms.view.AdminDashboardView;
import cms.view.MainApp;
import javafx.collections.FXCollections;
import javafx.scene.control.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Admin Controller – manages Users, Courses, and Enrollments only.
 * Assignments and Grades are the Teachers' responsibility.
 */
public class AdminController {

    private final AdminDashboardView view;
    private final AppContext ctx = AppContext.getInstance();

    public AdminController(AdminDashboardView view) {
        this.view = view;
        bindEvents();
        loadAll();
    }

    private void bindEvents() {
        view.getLogoutButton().setOnAction(e -> { ctx.logout(); MainApp.showLogin(); });
        view.getAddUserButton().setOnAction(e -> handleAddUser());
        view.getClearUserFormButton().setOnAction(e -> clearUserForm());
        view.getAddCourseButton().setOnAction(e -> handleAddCourse());
        view.getClearCourseFormButton().setOnAction(e -> clearCourseForm());
        view.getEnrollButton().setOnAction(e -> handleEnroll());
        view.getClearEnrollFormButton().setOnAction(e -> clearEnrollForm());
    }

    private void loadAll() {
        updateStatCards();
        refreshUsers();
        refreshCourses();
        refreshEnrollments();
    }

    // ── Users ──────────────────────────────────────────────────────────────────

    private void refreshUsers() {
        List<User> users = ctx.getUserDAO().readAll();
        view.getUserTable().setItems(FXCollections.observableArrayList(users));
        view.getCourseTeacherBox().setItems(FXCollections.observableArrayList(
            users.stream().filter(u -> u.getRole() == User.Role.TEACHER).collect(Collectors.toList())));
        view.getEnrollStudentBox().setItems(FXCollections.observableArrayList(
            users.stream().filter(u -> u.getRole() == User.Role.STUDENT).collect(Collectors.toList())));
    }

    private void handleAddUser() {
        view.clearMessage();
        String name  = view.getUserNameField().getText().trim();
        String email = view.getUserEmailField().getText().trim();
        String pass  = view.getUserPasswordField().getText();
        String role  = view.getUserRoleBox().getValue();

        String err = ValidationUtil.validateUserFields(name, email, pass, role);
        if (err != null) { view.showError(err); return; }
        if (ctx.getUserDAO().emailExists(email)) { view.showError("Email already registered."); return; }

        User u = new User();
        u.setFullName(name); u.setEmail(email); u.setPassword(pass);
        u.setRole(User.Role.valueOf(role.toUpperCase()));
        ctx.getUserDAO().add(u);
        view.showSuccess("User \"" + name + "\" added successfully.");
        clearUserForm(); refreshUsers();
    }

    public void handleDeleteUser(User user) {
        if (confirm("Delete user: " + user.getFullName() + "?")) {
            ctx.getUserDAO().deleteById(user.getId());
            view.showSuccess("User deleted.");
            refreshUsers();
        }
    }

    private void clearUserForm() {
        view.getUserNameField().clear(); view.getUserEmailField().clear();
        view.getUserPasswordField().clear(); view.getUserRoleBox().setValue(null);
    }

    // ── Courses ────────────────────────────────────────────────────────────────

    private void refreshCourses() {
        List<Course> courses = ctx.getCourseDAO().readAll();
        view.getCourseTable().setItems(FXCollections.observableArrayList(courses));
        view.getEnrollCourseBox().setItems(FXCollections.observableArrayList(courses));
    }

    private void handleAddCourse() {
        view.clearMessage();
        String name = view.getCourseNameField().getText().trim();
        String desc = view.getCourseDescField().getText().trim();
        User teacher = view.getCourseTeacherBox().getValue();

        String err = ValidationUtil.validateCourseFields(name, desc);
        if (err != null) { view.showError(err); return; }

        Course c = new Course();
        c.setName(name); c.setDescription(desc);
        if (teacher != null) { c.setTeacherId(teacher.getId()); c.setTeacherName(teacher.getFullName()); }
        ctx.getCourseDAO().add(c);
        view.showSuccess("Course \"" + name + "\" added.");
        clearCourseForm(); refreshCourses();
    }

    public void handleDeleteCourse(Course course) {
        if (confirm("Delete course: " + course.getName() + "? This also removes its assignments.")) {
            ctx.getCourseDAO().deleteById(course.getId());
            ctx.getAssignmentDAO().deleteByCourseId(course.getId());
            view.showSuccess("Course deleted.");
            refreshCourses();
        }
    }

    public void handleAssignTeacher(Course course) {
        List<User> teachers = ctx.getUserDAO().readAll().stream()
            .filter(u -> u.getRole() == User.Role.TEACHER).collect(Collectors.toList());
        if (teachers.isEmpty()) { view.showError("No teachers registered."); return; }
        ChoiceDialog<User> dlg = new ChoiceDialog<>(null, teachers);
        dlg.setTitle("Assign Teacher"); dlg.setHeaderText("Course: " + course.getName());
        dlg.setContentText("Select teacher:");
        dlg.showAndWait().ifPresent(t -> {
            course.setTeacherId(t.getId()); course.setTeacherName(t.getFullName());
            ctx.getCourseDAO().update(course);
            view.showSuccess("Teacher assigned."); refreshCourses();
        });
    }

    private void clearCourseForm() {
        view.getCourseNameField().clear(); view.getCourseDescField().clear();
        view.getCourseTeacherBox().setValue(null);
    }

    // ── Enrollments ────────────────────────────────────────────────────────────

    private void refreshEnrollments() {
        view.getEnrollmentTable().setItems(
            FXCollections.observableArrayList(ctx.getEnrollmentDAO().readAll()));
    }

    private void handleEnroll() {
        view.clearMessage();
        User student   = view.getEnrollStudentBox().getValue();
        Course course  = view.getEnrollCourseBox().getValue();
        if (student == null || course == null) { view.showError("Please select a student and a course."); return; }
        if (ctx.getEnrollmentDAO().isEnrolled(student.getId(), course.getId())) {
            view.showError("Student is already enrolled in this course."); return;
        }
        Enrollment e = new Enrollment();
        e.setStudentId(student.getId()); e.setStudentName(student.getFullName());
        e.setCourseId(course.getId());   e.setCourseName(course.getName());
        ctx.getEnrollmentDAO().add(e);
        view.showSuccess("Student enrolled successfully.");
        clearEnrollForm(); refreshEnrollments();
    }

    public void handleUnenroll(Enrollment e) {
        if (confirm("Remove " + e.getStudentName() + " from " + e.getCourseName() + "?")) {
            ctx.getEnrollmentDAO().deleteById(e.getId());
            view.showSuccess("Enrollment removed."); refreshEnrollments();
        }
    }

    private void clearEnrollForm() {
        view.getEnrollStudentBox().setValue(null); view.getEnrollCourseBox().setValue(null);
    }


    // ── Stat card updates ──────────────────────────────────────────────────────

    private void updateStatCards() {
        java.util.List<cms.model.User> allUsers = ctx.getUserDAO().readAll();
        long teachers = allUsers.stream().filter(u -> u.getRole() == cms.model.User.Role.TEACHER).count();
        if (view.statUsersCard   != null) view.statUsersCard.valueLabel.setText(String.valueOf(allUsers.size()));
        if (view.statCoursesCard != null) view.statCoursesCard.valueLabel.setText(String.valueOf(ctx.getCourseDAO().readAll().size()));
        if (view.statEnrollCard  != null) view.statEnrollCard.valueLabel.setText(String.valueOf(ctx.getEnrollmentDAO().readAll().size()));
        if (view.statTeachersCard != null) view.statTeachersCard.valueLabel.setText(String.valueOf(teachers));
    }

    private boolean confirm(String msg) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION);
        a.setTitle("Confirm"); a.setHeaderText(null); a.setContentText(msg);
        return a.showAndWait().filter(b -> b == ButtonType.OK).isPresent();
    }
}
