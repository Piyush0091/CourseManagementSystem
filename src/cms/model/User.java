package cms.model;

/**
 * Model class representing a system user.
 * Roles: Admin, Teacher, Student
 */
public class User {

    public enum Role { ADMIN, TEACHER, STUDENT }

    private String id;
    private String fullName;
    private String email;
    private String password;
    private Role   role;

    // ── Constructors ───────────────────────────────────────────────────────────

    public User() {}

    public User(String id, String fullName, String email, String password, Role role) {
        this.id       = id;
        this.fullName = fullName;
        this.email    = email;
        this.password = password;
        this.role     = role;
    }

    // ── CSV serialization ──────────────────────────────────────────────────────

    /** Returns a CSV row: id,fullName,email,password,role */
    public String toCsvRow() {
        return String.join(",",
            escape(id),
            escape(fullName),
            escape(email),
            escape(password),
            role.name()
        );
    }

    /** Parse a CSV row into a User. Returns null on malformed input. */
    public static User fromCsvRow(String line) {
        if (line == null || line.isBlank()) return null;
        String[] p = line.split(",", -1);
        if (p.length < 5) return null;
        try {
            Role r = Role.valueOf(p[4].trim().toUpperCase());
            return new User(unescape(p[0]), unescape(p[1]),
                            unescape(p[2]), unescape(p[3]), r);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /** CSV header row */
    public static String csvHeader() {
        return "id,fullName,email,password,role";
    }

    // ── Helpers ────────────────────────────────────────────────────────────────

    private static String escape(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    private static String unescape(String s) {
        if (s == null) return "";
        s = s.trim();
        if (s.startsWith("\"") && s.endsWith("\"")) {
            s = s.substring(1, s.length() - 1).replace("\"\"", "\"");
        }
        return s;
    }

    // ── Getters & Setters ──────────────────────────────────────────────────────

    public String getId()               { return id; }
    public void   setId(String id)      { this.id = id; }

    public String getFullName()                 { return fullName; }
    public void   setFullName(String fullName)  { this.fullName = fullName; }

    public String getEmail()                { return email; }
    public void   setEmail(String email)    { this.email = email; }

    public String getPassword()                 { return password; }
    public void   setPassword(String password)  { this.password = password; }

    public Role getRole()           { return role; }
    public void setRole(Role role)  { this.role = role; }

    @Override
    public String toString() { return fullName + " (" + role + ")"; }
}
