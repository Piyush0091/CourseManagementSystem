package cms.model;

/**
 * Model representing a student's homework file submission.
 * Files are stored in the ./submissions/ directory.
 * This record tracks the metadata in submissions.csv.
 */
public class Submission {

    public enum Status { SUBMITTED, GRADED }

    private String id;
    private String studentId;
    private String studentName;
    private String assignmentId;
    private String assignmentTitle;
    private String courseId;
    private String courseName;
    private String fileName;       // stored filename inside ./submissions/ dir
    private String originalName;   // original file name as chosen by student
    private String submittedAt;    // ISO date-time string
    private String status;         // SUBMITTED | GRADED

    // ── Constructors ───────────────────────────────────────────────────────────

    public Submission() {}

    public Submission(String id, String studentId, String studentName,
                      String assignmentId, String assignmentTitle,
                      String courseId, String courseName,
                      String fileName, String originalName,
                      String submittedAt, String status) {
        this.id              = id;
        this.studentId       = studentId;
        this.studentName     = studentName;
        this.assignmentId    = assignmentId;
        this.assignmentTitle = assignmentTitle;
        this.courseId        = courseId;
        this.courseName      = courseName;
        this.fileName        = fileName;
        this.originalName    = originalName;
        this.submittedAt     = submittedAt;
        this.status          = status == null ? Status.SUBMITTED.name() : status;
    }

    // ── CSV ────────────────────────────────────────────────────────────────────

    public String toCsvRow() {
        return String.join(",",
            escape(id), escape(studentId), escape(studentName),
            escape(assignmentId), escape(assignmentTitle),
            escape(courseId), escape(courseName),
            escape(fileName), escape(originalName),
            escape(submittedAt), escape(status)
        );
    }

    public static Submission fromCsvRow(String line) {
        if (line == null || line.isBlank()) return null;
        String[] p = parseCsv(line);
        if (p.length < 11) return null;
        return new Submission(p[0], p[1], p[2], p[3], p[4],
                              p[5], p[6], p[7], p[8], p[9], p[10]);
    }

    public static String csvHeader() {
        return "id,studentId,studentName,assignmentId,assignmentTitle," +
               "courseId,courseName,fileName,originalName,submittedAt,status";
    }

    // ── Helpers ────────────────────────────────────────────────────────────────

    private static String escape(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n"))
            return "\"" + s.replace("\"", "\"\"") + "\"";
        return s;
    }

    private static String[] parseCsv(String line) {
        java.util.List<String> f = new java.util.ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean q = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (q) {
                if (c=='"'){if(i+1<line.length()&&line.charAt(i+1)=='"'){sb.append('"');i++;}else q=false;}
                else sb.append(c);
            } else {
                if (c=='"') q=true;
                else if(c==','){f.add(sb.toString().trim());sb.setLength(0);}
                else sb.append(c);
            }
        }
        f.add(sb.toString().trim());
        return f.toArray(new String[0]);
    }

    // ── Getters & Setters ──────────────────────────────────────────────────────

    public String getId()                      { return id; }
    public void   setId(String id)             { this.id = id; }
    public String getStudentId()               { return studentId; }
    public void   setStudentId(String v)       { studentId = v; }
    public String getStudentName()             { return studentName; }
    public void   setStudentName(String v)     { studentName = v; }
    public String getAssignmentId()            { return assignmentId; }
    public void   setAssignmentId(String v)    { assignmentId = v; }
    public String getAssignmentTitle()         { return assignmentTitle; }
    public void   setAssignmentTitle(String v) { assignmentTitle = v; }
    public String getCourseId()                { return courseId; }
    public void   setCourseId(String v)        { courseId = v; }
    public String getCourseName()              { return courseName; }
    public void   setCourseName(String v)      { courseName = v; }
    public String getFileName()                { return fileName; }
    public void   setFileName(String v)        { fileName = v; }
    public String getOriginalName()            { return originalName; }
    public void   setOriginalName(String v)    { originalName = v; }
    public String getSubmittedAt()             { return submittedAt; }
    public void   setSubmittedAt(String v)     { submittedAt = v; }
    public String getStatus()                  { return status; }
    public void   setStatus(String v)          { status = v; }

    /** Convenience check. */
    public boolean isGraded() {
        return Status.GRADED.name().equalsIgnoreCase(status);
    }

    @Override
    public String toString() {
        return studentName + " → " + assignmentTitle + " [" + status + "]";
    }
}
