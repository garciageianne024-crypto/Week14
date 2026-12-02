package repository;

import model.ItemRecord;

import java.util.ArrayList;
import java.util.List;

/**
 * Everything learned while loading a file: the valid records, a
 * report of every rejected line, and how many blank lines were ignored.
 */
public class LoadResult {

    private final List<ItemRecord> records = new ArrayList<>();
    private final List<String> problems = new ArrayList<>();
    private int blankLines = 0;
    private boolean fileFound = true;

    public List<ItemRecord> getRecords() { return records; }
    public List<String> getProblems() { return problems; }
    public int getBlankLines() { return blankLines; }
    public boolean isFileFound() { return fileFound; }

    void addRecord(ItemRecord record) { records.add(record); }
    void addProblem(String problem) { problems.add(problem); }
    void addBlankLine() { blankLines++; }
    void setFileFound(boolean fileFound) { this.fileFound = fileFound; }
}
