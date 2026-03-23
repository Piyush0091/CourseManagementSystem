package cms.model;

/**
 * Model class representing a student enrollment in a course.
 */
public class Enrollment {

    private String id;
    private String studentId;
    private String studentName;
    private String courseId;
    private String courseName;

    // ── Constructors ───────────────────────────────────────────────────────────

    public Enrollment() {}

    public Enrollment(String id, String studentId, String studentName,
                      String courseId, String courseName) {
        this.id          = id;
        this.studentId   = studentId;
        this.studentName = studentName;
        this.courseId    = courseId;
        this.courseName  = courseName;
    }

    // ── CSV serialization ──────────────────────────────────────────────────────

    public String toCsvRow() {
        return String.join(",",
            escape(id),
            escape(studentId),
            escape(studentName),
            escape(courseId),
            escape(courseName)
        );
    }

    public static Enrollment fromCsvRow(String line) {
        if (line == null || line.isBlank()) return null;
        String[] p = parseCsv(line);
        if (p.length < 5) return null;
        return new Enrollment(p[0], p[1], p[2], p[3], p[4]);
    }

    public static String csvHeader() {
        return "id,studentId,studentName,courseId,courseName";
    }

    // ── CSV helpers ────────────────────────────────────────────────────────────

    private static String escape(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    private static String[] parseCsv(String line) {
        java.util.List<String> fields = new java.util.ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        sb.append('"'); i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    sb.append(c);
                }
            } else {
                if (c == '"') {
                    inQuotes = true;
                } else if (c == ',') {
                    fields.add(sb.toString().trim());
                    sb.setLength(0);
                } else {
                    sb.append(c);
                }
            }
        }
        fields.add(sb.toString().trim());
        return fields.toArray(new String[0]);
    }

    // ── Getters & Setters ──────────────────────────────────────────────────────

    public String getId()                   { return id; }
    public void   setId(String id)          { this.id = id; }

    public String getStudentId()                    { return studentId; }
    public void   setStudentId(String studentId)    { this.studentId = studentId; }

    public String getStudentName()                      { return studentName; }
    public void   setStudentName(String studentName)    { this.studentName = studentName; }

    public String getCourseId()                     { return courseId; }
    public void   setCourseId(String courseId)      { this.courseId = courseId; }

    public String getCourseName()                       { return courseName; }
    public void   setCourseName(String courseName)      { this.courseName = courseName; }

    @Override
    public String toString() { return studentName + " → " + courseName; }
}
