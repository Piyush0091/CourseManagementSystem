package cms.model.dao;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Abstract base DAO that provides generic CSV file read/write operations.
 *
 * @param <T> the model type managed by this DAO
 */
public abstract class BaseDAO<T> {

    /** Path to the CSV file on disk. */
    protected final Path filePath;

    protected BaseDAO(Path filePath) {
        this.filePath = filePath;
    }

    // ── Template methods ───────────────────────────────────────────────────────

    /** Convert one CSV data-row into a model object. Return null to skip. */
    protected abstract T fromCsvRow(String row);

    /** Convert a model object into a CSV data-row (no newline). */
    protected abstract String toCsvRow(T entity);

    /** The single header line written at the top of the file. */
    protected abstract String csvHeader();

    // ── CRUD helpers ───────────────────────────────────────────────────────────

    /**
     * Read all records from the CSV file.
     * The first line (header) is always skipped.
     */
    public List<T> readAll() {
        List<T> list = new ArrayList<>();
        if (!Files.exists(filePath)) return list;

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(filePath.toFile()),
                        StandardCharsets.UTF_8))) {
            String line;
            boolean first = true;
            while ((line = br.readLine()) != null) {
                if (first) { first = false; continue; } // skip header
                T entity = fromCsvRow(line);
                if (entity != null) list.add(entity);
            }
        } catch (IOException e) {
            System.err.println("Error reading " + filePath + ": " + e.getMessage());
        }
        return list;
    }

    /**
     * Write the full list of records to the CSV file, replacing existing content.
     * Always writes the header first.
     */
    public void writeAll(List<T> entities) {
        try {
            Files.createDirectories(filePath.getParent());
            try (BufferedWriter bw = new BufferedWriter(
                    new OutputStreamWriter(new FileOutputStream(filePath.toFile()),
                            StandardCharsets.UTF_8))) {
                bw.write(csvHeader());
                bw.newLine();
                for (T entity : entities) {
                    bw.write(toCsvRow(entity));
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            System.err.println("Error writing " + filePath + ": " + e.getMessage());
        }
    }

    /**
     * Append a single new record to the CSV file.
     * Creates the file with a header if it does not yet exist.
     */
    public void append(T entity) {
        boolean exists = Files.exists(filePath);
        try {
            Files.createDirectories(filePath.getParent());
            try (BufferedWriter bw = new BufferedWriter(
                    new OutputStreamWriter(
                            new FileOutputStream(filePath.toFile(), true),
                            StandardCharsets.UTF_8))) {
                if (!exists) {
                    bw.write(csvHeader());
                    bw.newLine();
                }
                bw.write(toCsvRow(entity));
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error appending to " + filePath + ": " + e.getMessage());
        }
    }

    /**
     * Generate a unique ID based on current time + nano counter.
     */
    protected String generateId() {
        return String.valueOf(System.currentTimeMillis());
    }

    /** Initialise an empty CSV file with just the header, if it doesn't exist. */
    public void initFile() {
        if (!Files.exists(filePath)) {
            writeAll(new ArrayList<>());
        }
    }
}
