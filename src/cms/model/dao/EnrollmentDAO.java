package cms.model.dao;

import cms.model.Enrollment;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * DAO for enrollments.csv.
 */
public class EnrollmentDAO extends BaseDAO<Enrollment> {

    public EnrollmentDAO(Path dataDir) {
        super(dataDir.resolve("enrollments.csv"));
    }

    @Override protected Enrollment fromCsvRow(String row) { return Enrollment.fromCsvRow(row); }
    @Override protected String toCsvRow(Enrollment e)     { return e.toCsvRow(); }
    @Override protected String csvHeader()                 { return Enrollment.csvHeader(); }

    public Enrollment add(Enrollment enrollment) {
        enrollment.setId(generateId());
        append(enrollment);
        return enrollment;
    }

    public void deleteById(String id) {
        List<Enrollment> list = readAll();
        list.removeIf(e -> e.getId().equals(id));
        writeAll(list);
    }

    public List<Enrollment> findByStudentId(String studentId) {
        return readAll().stream()
                .filter(e -> e.getStudentId().equals(studentId))
                .collect(Collectors.toList());
    }

    public List<Enrollment> findByCourseId(String courseId) {
        return readAll().stream()
                .filter(e -> e.getCourseId().equals(courseId))
                .collect(Collectors.toList());
    }

    /** Check if a student is already enrolled in a course. */
    public boolean isEnrolled(String studentId, String courseId) {
        return readAll().stream()
                .anyMatch(e -> e.getStudentId().equals(studentId)
                            && e.getCourseId().equals(courseId));
    }

    /** Find specific enrollment. */
    public Optional<Enrollment> find(String studentId, String courseId) {
        return readAll().stream()
                .filter(e -> e.getStudentId().equals(studentId)
                          && e.getCourseId().equals(courseId))
                .findFirst();
    }
}
