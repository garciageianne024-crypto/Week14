package repository;

import model.ItemRecord;

import java.io.IOException;
import java.util.List;

/**
 * Contract for loading and saving records. The rest of the program depends
 * on this interface, not on a particular storage format.
 */
public interface RecordRepository {

    LoadResult loadAll() throws IOException;

    void saveAll(List<ItemRecord> records) throws IOException;
}
