package cms.model.dao;

import cms.model.Submission;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * DAO for submissions.csv.
 * Also manages copying uploaded PDF files into the ./submissions/ directory.
 */
public class SubmissionDAO extends BaseDAO<Submission> {

    /** Directory where PDF files are stored. */
    private final Path storageDir;

    private static final DateTimeFormatter DT_FMT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public SubmissionDAO(Path dataDir) {
        super(dataDir.resolve("submissions.csv"));
        // ./submissions/ lives next to ./data/
        this.storageDir = dataDir.resolveSibling("submissions");
    }

    // ── BaseDAO implementation ─────────────────────────────────────────────────

    @Override protected Submission fromCsvRow(String row) { return Submission.fromCsvRow(row); }
    @Override protected String toCsvRow(Submission s)     { return s.toCsvRow(); }
    @Override protected String csvHeader()                 { return Submission.csvHeader(); }

    // ── File management ────────────────────────────────────────────────────────

    /**
     * Copy the chosen PDF file into the storage directory with a safe unique name,
     * create a Submission record in the CSV, and return the saved entity.
     *
     * @param sourcePath  absolute path of the selected PDF file
     * @param studentId   student uploading
     * @param studentName student's display name
     * @param assignmentId target assignment
     * @param assignmentTitle  display name of the assignment
     * @param courseId    associated course
     * @param courseName  course display name
     */
    public Submission submit(Path sourcePath,
                             String studentId, String studentName,
                             String assignmentId, String assignmentTitle,
                             String courseId, String courseName) throws IOException {
        // Ensure storage directory exists
        Files.createDirectories(storageDir);

        // Build unique storage filename: {assignId}_{studentId}_{ts}.pdf
        String ts         = String.valueOf(System.currentTimeMillis());
        String storedName = assignmentId + "_" + studentId + "_" + ts + ".pdf";
        Path   dest       = storageDir.resolve(storedName);

        Files.copy(sourcePath, dest, StandardCopyOption.REPLACE_EXISTING);

        Submission s = new Submission();
        s.setStudentId(studentId);
        s.setStudentName(studentName);
        s.setAssignmentId(assignmentId);
        s.setAssignmentTitle(assignmentTitle);
        s.setCourseId(courseId);
        s.setCourseName(courseName);
        s.setFileName(storedName);
        s.setOriginalName(sourcePath.getFileName().toString());
        s.setSubmittedAt(LocalDateTime.now().format(DT_FMT));
        s.setStatus(Submission.Status.SUBMITTED.name());

        add(s);
        return s;
    }

    /** Return the full {@link Path} for the stored file of a submission. */
    public Path resolveFile(Submission s) {
        return storageDir.resolve(s.getFileName());
    }

    // ── CRUD ──────────────────────────────────────────────────────────────────

    public Submission add(Submission s) {
        s.setId(generateId());
        append(s);
        return s;
    }

    public void update(Submission updated) {
        List<Submission> list = readAll();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId().equals(updated.getId())) {
                list.set(i, updated); break;
            }
        }
        writeAll(list);
    }

    public void deleteById(String id) {
        Submission toDelete = findById(id).orElse(null);
        if (toDelete != null) {
            // Delete stored file as well
            try { Files.deleteIfExists(storageDir.resolve(toDelete.getFileName())); }
            catch (IOException ignored) {}
        }
        List<Submission> list = readAll();
        list.removeIf(s -> s.getId().equals(id));
        writeAll(list);
    }

    public Optional<Submission> findById(String id) {
        return readAll().stream().filter(s -> s.getId().equals(id)).findFirst();
    }

    public List<Submission> findByStudentId(String studentId) {
        return readAll().stream().filter(s -> s.getStudentId().equals(studentId))
                .collect(Collectors.toList());
    }

    public List<Submission> findByAssignmentId(String assignmentId) {
        return readAll().stream().filter(s -> s.getAssignmentId().equals(assignmentId))
                .collect(Collectors.toList());
    }

    public List<Submission> findByCourseId(String courseId) {
        return readAll().stream().filter(s -> s.getCourseId().equals(courseId))
                .collect(Collectors.toList());
    }

    /** Check if a student already submitted for this assignment. */
    public boolean hasSubmitted(String studentId, String assignmentId) {
        return readAll().stream()
                .anyMatch(s -> s.getStudentId().equals(studentId)
                            && s.getAssignmentId().equals(assignmentId));
    }
}
