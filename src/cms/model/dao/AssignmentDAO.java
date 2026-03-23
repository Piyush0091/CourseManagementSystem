package cms.model.dao;

import cms.model.Assignment;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * DAO for assignments.csv.
 */
public class AssignmentDAO extends BaseDAO<Assignment> {

    public AssignmentDAO(Path dataDir) {
        super(dataDir.resolve("assignments.csv"));
    }

    @Override protected Assignment fromCsvRow(String row) { return Assignment.fromCsvRow(row); }
    @Override protected String toCsvRow(Assignment a)     { return a.toCsvRow(); }
    @Override protected String csvHeader()                 { return Assignment.csvHeader(); }

    public Assignment add(Assignment assignment) {
        assignment.setId(generateId());
        append(assignment);
        return assignment;
    }

    public void update(Assignment updated) {
        List<Assignment> list = readAll();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId().equals(updated.getId())) {
                list.set(i, updated);
                break;
            }
        }
        writeAll(list);
    }

    public void deleteById(String id) {
        List<Assignment> list = readAll();
        list.removeIf(a -> a.getId().equals(id));
        writeAll(list);
    }

    /** Delete all assignments belonging to a course. */
    public void deleteByCourseId(String courseId) {
        List<Assignment> list = readAll();
        list.removeIf(a -> a.getCourseId().equals(courseId));
        writeAll(list);
    }

    public Optional<Assignment> findById(String id) {
        return readAll().stream().filter(a -> a.getId().equals(id)).findFirst();
    }

    public List<Assignment> findByCourseId(String courseId) {
        return readAll().stream()
                .filter(a -> a.getCourseId().equals(courseId))
                .collect(Collectors.toList());
    }
}
