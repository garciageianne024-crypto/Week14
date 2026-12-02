package service;

import exception.DuplicateRecordException;
import model.ItemRecord;

import java.util.ArrayList;

/**
 * Stores accepted records in an ArrayList and rejects duplicate IDs.
 * Comparison rule: IDs are NOT case-sensitive (R001 and r001 are the same).
 */
public class RecordManager {

    private final ArrayList<ItemRecord> records = new ArrayList<>();

    public ItemRecord findById(String recordId) {
        for (ItemRecord r : records) {
            if (r.getRecordId().equalsIgnoreCase(recordId.trim())) {
                return r;
            }
        }
        return null;
    }

    public void addRecord(ItemRecord record) throws DuplicateRecordException {
        if (findById(record.getRecordId()) != null) {
            throw new DuplicateRecordException(
                    "identifier " + record.getRecordId() + " already exists.");
        }
        records.add(record);
    }

    public ArrayList<ItemRecord> getAllRecords() {
        return new ArrayList<>(records);
    }

    public int size() {
        return records.size();
    }
}
