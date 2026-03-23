package cms.model;

/**
 * Model class representing a course assignment.
 */
public class Assignment {

    private String id;
    private String courseId;
    private String courseName;
    private String title;
    private String description;
    private String dueDate;   // stored as String (yyyy-MM-dd)

    // ── Constructors ───────────────────────────────────────────────────────────

    public Assignment() {}

    public Assignment(String id, String courseId, String courseName,
                      String title, String description, String dueDate) {
        this.id          = id;
        this.courseId    = courseId;
        this.courseName  = courseName;
        this.title       = title;
        this.description = description;
        this.dueDate     = dueDate;
    }

    // ── CSV serialization ──────────────────────────────────────────────────────

    public String toCsvRow() {
        return String.join(",",
            escape(id),
            escape(courseId),
            escape(courseName),
            escape(title),
            escape(description),
            escape(dueDate)
        );
    }

    public static Assignment fromCsvRow(String line) {
        if (line == null || line.isBlank()) return null;
        String[] p = parseCsv(line);
        if (p.length < 6) return null;
        return new Assignment(p[0], p[1], p[2], p[3], p[4], p[5]);
    }

    public static String csvHeader() {
        return "id,courseId,courseName,title,description,dueDate";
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

    public String getCourseId()                     { return courseId; }
    public void   setCourseId(String courseId)      { this.courseId = courseId; }

    public String getCourseName()                       { return courseName; }
    public void   setCourseName(String courseName)      { this.courseName = courseName; }

    public String getTitle()                { return title; }
    public void   setTitle(String title)    { this.title = title; }

    public String getDescription()                      { return description; }
    public void   setDescription(String description)    { this.description = description; }

    public String getDueDate()                  { return dueDate; }
    public void   setDueDate(String dueDate)    { this.dueDate = dueDate; }

    @Override
    public String toString() { return title + " (" + courseName + ")"; }
}
