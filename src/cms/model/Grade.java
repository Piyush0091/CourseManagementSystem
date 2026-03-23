package cms.model;

/**
 * Model class representing a student grade for an assignment.
 * v2: includes `remarks` field for teacher feedback.
 */
public class Grade {

    private String id;
    private String studentId;
    private String studentName;
    private String courseId;
    private String courseName;
    private String assignmentId;
    private String assignmentTitle;
    private String grade;
    private String remarks;

    public Grade() {}

    public Grade(String id, String studentId, String studentName,
                 String courseId, String courseName,
                 String assignmentId, String assignmentTitle,
                 String grade, String remarks) {
        this.id = id; this.studentId = studentId; this.studentName = studentName;
        this.courseId = courseId; this.courseName = courseName;
        this.assignmentId = assignmentId; this.assignmentTitle = assignmentTitle;
        this.grade = grade; this.remarks = remarks == null ? "" : remarks;
    }

    public String toCsvRow() {
        return String.join(",", escape(id), escape(studentId), escape(studentName),
            escape(courseId), escape(courseName), escape(assignmentId),
            escape(assignmentTitle), escape(grade), escape(remarks));
    }

    public static Grade fromCsvRow(String line) {
        if (line == null || line.isBlank()) return null;
        String[] p = parseCsv(line);
        if (p.length < 8) return null;
        String rem = p.length >= 9 ? p[8] : "";
        return new Grade(p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7], rem);
    }

    public static String csvHeader() {
        return "id,studentId,studentName,courseId,courseName,assignmentId,assignmentTitle,grade,remarks";
    }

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
                if (c == '"') { if (i+1 < line.length() && line.charAt(i+1)=='"'){sb.append('"');i++;}else q=false; }
                else sb.append(c);
            } else {
                if (c=='"') q=true;
                else if (c==','){f.add(sb.toString().trim());sb.setLength(0);}
                else sb.append(c);
            }
        }
        f.add(sb.toString().trim());
        return f.toArray(new String[0]);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String v) { studentId = v; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String v) { studentName = v; }
    public String getCourseId() { return courseId; }
    public void setCourseId(String v) { courseId = v; }
    public String getCourseName() { return courseName; }
    public void setCourseName(String v) { courseName = v; }
    public String getAssignmentId() { return assignmentId; }
    public void setAssignmentId(String v) { assignmentId = v; }
    public String getAssignmentTitle() { return assignmentTitle; }
    public void setAssignmentTitle(String v) { assignmentTitle = v; }
    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }
    public String getRemarks() { return remarks == null ? "" : remarks; }
    public void setRemarks(String v) { remarks = v == null ? "" : v; }
}
