package cms.model.dao;

import cms.model.Grade;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * DAO for grades.csv.
 */
public class GradeDAO extends BaseDAO<Grade> {

    public GradeDAO(Path dataDir) {
        super(dataDir.resolve("grades.csv"));
    }

    @Override protected Grade fromCsvRow(String row) { return Grade.fromCsvRow(row); }
    @Override protected String toCsvRow(Grade g)     { return g.toCsvRow(); }
    @Override protected String csvHeader()            { return Grade.csvHeader(); }

    public Grade add(Grade grade) {
        grade.setId(generateId());
        append(grade);
        return grade;
    }

    public void update(Grade updated) {
        List<Grade> list = readAll();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId().equals(updated.getId())) {
                list.set(i, updated);
                break;
            }
        }
        writeAll(list);
    }

    public void deleteById(String id) {
        List<Grade> list = readAll();
        list.removeIf(g -> g.getId().equals(id));
        writeAll(list);
    }

    public Optional<Grade> findById(String id) {
        return readAll().stream().filter(g -> g.getId().equals(id)).findFirst();
    }

    public List<Grade> findByStudentId(String studentId) {
        return readAll().stream()
                .filter(g -> g.getStudentId().equals(studentId))
                .collect(Collectors.toList());
    }

    public List<Grade> findByCourseId(String courseId) {
        return readAll().stream()
                .filter(g -> g.getCourseId().equals(courseId))
                .collect(Collectors.toList());
    }

    public List<Grade> findByAssignmentId(String assignmentId) {
        return readAll().stream()
                .filter(g -> g.getAssignmentId().equals(assignmentId))
                .collect(Collectors.toList());
    }

    /** Find existing grade for a specific student+assignment combination. */
    public Optional<Grade> findByStudentAndAssignment(String studentId, String assignmentId) {
        return readAll().stream()
                .filter(g -> g.getStudentId().equals(studentId)
                          && g.getAssignmentId().equals(assignmentId))
                .findFirst();
    }
}
