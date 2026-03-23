package cms.model;

/**
 * Model class representing a course.
 */
public class Course {

    private String id;
    private String name;
    private String description;
    private String teacherId;      // may be empty
    private String teacherName;    // may be empty

    // ── Constructors ───────────────────────────────────────────────────────────

    public Course() {}

    public Course(String id, String name, String description,
                  String teacherId, String teacherName) {
        this.id          = id;
        this.name        = name;
        this.description = description;
        this.teacherId   = teacherId   == null ? "" : teacherId;
        this.teacherName = teacherName == null ? "" : teacherName;
    }

    // ── CSV serialization ──────────────────────────────────────────────────────

    public String toCsvRow() {
        return String.join(",",
            escape(id),
            escape(name),
            escape(description),
            escape(teacherId),
            escape(teacherName)
        );
    }

    public static Course fromCsvRow(String line) {
        if (line == null || line.isBlank()) return null;
        String[] p = parseCsv(line);
        if (p.length < 5) return null;
        return new Course(p[0], p[1], p[2], p[3], p[4]);
    }

    public static String csvHeader() {
        return "id,name,description,teacherId,teacherName";
    }

    // ── CSV helpers ────────────────────────────────────────────────────────────

    private static String escape(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    /** Minimal RFC-4180 CSV field parser (handles quoted fields with commas). */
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

    public String getName()                 { return name; }
    public void   setName(String name)      { this.name = name; }

    public String getDescription()                      { return description; }
    public void   setDescription(String description)    { this.description = description; }

    public String getTeacherId()                    { return teacherId; }
    public void   setTeacherId(String teacherId)    { this.teacherId = teacherId == null ? "" : teacherId; }

    public String getTeacherName()                      { return teacherName; }
    public void   setTeacherName(String teacherName)    { this.teacherName = teacherName == null ? "" : teacherName; }

    @Override
    public String toString() { return name; }
}
