package cms.util;

import java.util.regex.Pattern;

/**
 * Utility class providing static input-validation helpers.
 * All methods are pure functions with no side effects.
 */
public final class ValidationUtil {

    // RFC-5322-inspired but practical email regex
    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    // Date pattern yyyy-MM-dd
    private static final Pattern DATE_PATTERN =
        Pattern.compile("^\\d{4}-\\d{2}-\\d{2}$");

    // Grade pattern: letter grades A-F (with optional +/-) or numeric 0-100
    private static final Pattern GRADE_PATTERN =
        Pattern.compile("^([A-Fa-f][+-]?|\\d{1,3}(\\.\\d+)?|[Ii][Nn][Cc])$");

    private ValidationUtil() {} // non-instantiable utility class

    // ── Validators ─────────────────────────────────────────────────────────────

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    public static boolean isNonBlank(String value) {
        return value != null && !value.isBlank();
    }

    public static boolean isValidDate(String date) {
        if (date == null || !DATE_PATTERN.matcher(date.trim()).matches()) return false;
        try {
            String[] parts = date.split("-");
            int month = Integer.parseInt(parts[1]);
            int day   = Integer.parseInt(parts[2]);
            return month >= 1 && month <= 12 && day >= 1 && day <= 31;
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean isValidGrade(String grade) {
        return grade != null && GRADE_PATTERN.matcher(grade.trim()).matches();
    }

    // ── Message helpers ────────────────────────────────────────────────────────

    public static String validateUserFields(String fullName, String email,
                                            String password, String role) {
        if (!isNonBlank(fullName))   return "Full name is required.";
        if (!isNonBlank(email))      return "Email is required.";
        if (!isValidEmail(email))    return "Email format is invalid (e.g. user@domain.com).";
        if (!isNonBlank(password))   return "Password is required.";
        if (!isValidPassword(password)) return "Password must be at least 6 characters.";
        if (!isNonBlank(role))       return "Role is required.";
        return null; // no error
    }

    public static String validateCourseFields(String name, String description) {
        if (!isNonBlank(name))        return "Course name is required.";
        if (!isNonBlank(description)) return "Course description is required.";
        return null;
    }

    public static String validateAssignmentFields(String title, String description,
                                                   String dueDate) {
        if (!isNonBlank(title))       return "Assignment title is required.";
        if (!isNonBlank(description)) return "Assignment description is required.";
        if (!isNonBlank(dueDate))     return "Due date is required.";
        if (!isValidDate(dueDate))    return "Due date must be in yyyy-MM-dd format (e.g. 2025-12-31).";
        return null;
    }

    public static String validateGradeField(String grade) {
        if (!isNonBlank(grade)) return "Grade is required.";
        if (!isValidGrade(grade))
            return "Grade must be a letter grade (A, B+, C-) or a number (0–100).";
        return null;
    }
}
