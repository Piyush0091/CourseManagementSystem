package cms.model.dao;

import cms.model.Course;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/**
 * DAO for courses.csv.
 */
public class CourseDAO extends BaseDAO<Course> {

    public CourseDAO(Path dataDir) {
        super(dataDir.resolve("courses.csv"));
    }

    @Override protected Course fromCsvRow(String row) { return Course.fromCsvRow(row); }
    @Override protected String toCsvRow(Course c)     { return c.toCsvRow(); }
    @Override protected String csvHeader()             { return Course.csvHeader(); }

    public Course add(Course course) {
        course.setId(generateId());
        append(course);
        return course;
    }

    public void update(Course updated) {
        List<Course> list = readAll();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId().equals(updated.getId())) {
                list.set(i, updated);
                break;
            }
        }
        writeAll(list);
    }

    public void deleteById(String id) {
        List<Course> list = readAll();
        list.removeIf(c -> c.getId().equals(id));
        writeAll(list);
    }

    public Optional<Course> findById(String id) {
        return readAll().stream()
                .filter(c -> c.getId().equals(id))
                .findFirst();
    }

    /** All courses assigned to a specific teacher. */
    public List<Course> findByTeacherId(String teacherId) {
        return readAll().stream()
                .filter(c -> teacherId.equals(c.getTeacherId()))
                .collect(java.util.stream.Collectors.toList());
    }
}
