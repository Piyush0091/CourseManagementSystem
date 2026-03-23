package cms.util;

import cms.model.User;
import cms.model.dao.*;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Application-wide singleton context.
 * Holds all DAO instances and the currently logged-in user.
 */
public class AppContext {

    private static AppContext instance;

    private final UserDAO       userDAO;
    private final CourseDAO     courseDAO;
    private final AssignmentDAO assignmentDAO;
    private final GradeDAO      gradeDAO;
    private final EnrollmentDAO enrollmentDAO;
    private final SubmissionDAO submissionDAO;

    private User currentUser;

    private AppContext(Path dataDir) {
        userDAO       = new UserDAO(dataDir);
        courseDAO     = new CourseDAO(dataDir);
        assignmentDAO = new AssignmentDAO(dataDir);
        gradeDAO      = new GradeDAO(dataDir);
        enrollmentDAO = new EnrollmentDAO(dataDir);
        submissionDAO = new SubmissionDAO(dataDir);

        userDAO.initFile();
        courseDAO.initFile();
        assignmentDAO.initFile();
        gradeDAO.initFile();
        enrollmentDAO.initFile();
        submissionDAO.initFile();

        userDAO.seedDefaultAdmin();
    }

    public static void init(Path dataDir) { instance = new AppContext(dataDir); }
    public static void init()             { init(Paths.get("data")); }

    public static AppContext getInstance() {
        if (instance == null) init();
        return instance;
    }

    public UserDAO       getUserDAO()       { return userDAO; }
    public CourseDAO     getCourseDAO()     { return courseDAO; }
    public AssignmentDAO getAssignmentDAO() { return assignmentDAO; }
    public GradeDAO      getGradeDAO()      { return gradeDAO; }
    public EnrollmentDAO getEnrollmentDAO() { return enrollmentDAO; }
    public SubmissionDAO getSubmissionDAO() { return submissionDAO; }

    public User getCurrentUser()                 { return currentUser; }
    public void setCurrentUser(User currentUser) { this.currentUser = currentUser; }
    public void logout()                         { currentUser = null; }
}
