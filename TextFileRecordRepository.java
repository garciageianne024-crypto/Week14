package repository;

import exception.MalformedRecordException;
import model.ItemRecord;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Text-file implementation. One record per line: ID|Name|Quantity
 * Malformed-record policy: SKIP AND REPORT. A bad line is never loaded and
 * never ignored silently; its line number and reason are reported.
 */
public class TextFileRecordRepository implements RecordRepository {

    private static final String DELIMITER = "|";

    private final Path file;

    public TextFileRecordRepository(Path file) {
        this.file = file;
    }

    public Path getFile() {
        return file;
    }

    /** Converts one valid object into one line of text. */
    public String encode(ItemRecord record) {
        return record.getRecordId() + DELIMITER + record.getName()
                + DELIMITER + record.getQuantity();
    }

    /** Converts one line into an object, or explains exactly what is wrong. */
    public ItemRecord decode(String line, int lineNumber) throws MalformedRecordException {
        String[] parts = line.split("\\|", -1);   // -1 keeps empty trailing fields
        if (parts.length != 3) {
            throw new MalformedRecordException(lineNumber,
                    "expected 3 fields (ID|Name|Quantity) but found " + parts.length + ".");
        }
        int quantity;
        try {
            quantity = Integer.parseInt(parts[2].trim());
        } catch (NumberFormatException e) {
            throw new MalformedRecordException(lineNumber,
                    "quantity \"" + parts[2].trim() + "\" is not a whole number.");
        }
        try {
            return new ItemRecord(parts[0], parts[1], quantity);   // validation happens here
        } catch (IllegalArgumentException e) {
            throw new MalformedRecordException(lineNumber, e.getMessage());
        }
    }

    @Override
    public LoadResult loadAll() throws IOException {
        LoadResult result = new LoadResult();
        if (!Files.exists(file)) {
            result.setFileFound(false);      // first run: start with an empty collection
            return result;
        }
        Set<String> seenIds = new HashSet<>();
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (lineNumber == 1 && line.startsWith("\uFEFF")) {
                    line = line.substring(1);        // remove a Notepad byte-order mark
                }
                if (line.trim().isEmpty()) {         // documented: blank lines are allowed
                    result.addBlankLine();
                    continue;
                }
                try {
                    ItemRecord record = decode(line, lineNumber);
                    if (!seenIds.add(record.getRecordId().toLowerCase(Locale.ROOT))) {
                        throw new MalformedRecordException(lineNumber,
                                "duplicate identifier " + record.getRecordId() + ".");
                    }
                    result.addRecord(record);
                } catch (MalformedRecordException e) {
                    result.addProblem(e.getMessage());
                }
            }
        }
        return result;
    }

    @Override
    public void saveAll(List<ItemRecord> records) throws IOException {
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        try (BufferedWriter writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
            for (ItemRecord record : records) {
                writer.write(encode(record));
                writer.newLine();
            }
        } catch (IOException e) {
            Files.deleteIfExists(temp);
            throw e;
        }
        if (Files.exists(file)) {                    // keep the previous version as a backup
            Files.copy(file, file.resolveSibling(file.getFileName() + ".bak"),
                    StandardCopyOption.REPLACE_EXISTING);
        }
        Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
    }
}
