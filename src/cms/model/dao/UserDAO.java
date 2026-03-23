package cms.model.dao;

import cms.model.User;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/**
 * DAO for users.csv.
 * Supports add, update, delete, and authentication queries.
 */
public class UserDAO extends BaseDAO<User> {

    public UserDAO(Path dataDir) {
        super(dataDir.resolve("users.csv"));
    }

    // ── BaseDAO implementation ─────────────────────────────────────────────────

    @Override
    protected User fromCsvRow(String row) { return User.fromCsvRow(row); }

    @Override
    protected String toCsvRow(User u) { return u.toCsvRow(); }

    @Override
    protected String csvHeader() { return User.csvHeader(); }

    // ── Business operations ────────────────────────────────────────────────────

    /** Add a new user; assigns a generated ID. Returns the saved user. */
    public User add(User user) {
        user.setId(generateId());
        append(user);
        return user;
    }

    /** Update an existing user by matching ID. No-op if not found. */
    public void update(User updated) {
        List<User> list = readAll();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId().equals(updated.getId())) {
                list.set(i, updated);
                break;
            }
        }
        writeAll(list);
    }

    /** Delete a user by ID. */
    public void deleteById(String id) {
        List<User> list = readAll();
        list.removeIf(u -> u.getId().equals(id));
        writeAll(list);
    }

    /** Find user by ID. */
    public Optional<User> findById(String id) {
        return readAll().stream()
                .filter(u -> u.getId().equals(id))
                .findFirst();
    }

    /** Find user by email (case-insensitive). */
    public Optional<User> findByEmail(String email) {
        return readAll().stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }

    /** Authenticate: returns the user if email+password match, otherwise empty. */
    public Optional<User> authenticate(String email, String password) {
        return readAll().stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(email)
                          && u.getPassword().equals(password))
                .findFirst();
    }

    /** Check whether an email is already registered. */
    public boolean emailExists(String email) {
        return readAll().stream()
                .anyMatch(u -> u.getEmail().equalsIgnoreCase(email));
    }

    /** Seed default Admin account if the file is empty. */
    public void seedDefaultAdmin() {
        if (readAll().isEmpty()) {
            User admin = new User();
            admin.setId("1");
            admin.setFullName("Admin User");
            admin.setEmail("admin@cms.com");
            admin.setPassword("admin123");
            admin.setRole(User.Role.ADMIN);
            List<User> list = new java.util.ArrayList<>();
            list.add(admin);
            writeAll(list);
        }
    }
}
