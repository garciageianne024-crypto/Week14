package model;

/**
 * One record with an ID, a name, and a quantity.
 * Every value is validated BEFORE it is assigned, so an invalid
 * ItemRecord object can never be created.
 */
public class ItemRecord {

    private final String recordId;
    private final String name;
    private final int quantity;

    public ItemRecord(String recordId, String name, int quantity) {
        if (recordId == null || recordId.trim().isEmpty()) {
            throw new IllegalArgumentException("record ID must not be blank.");
        }
        if (recordId.contains("|")) {
            throw new IllegalArgumentException("record ID must not contain the | character.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("name must not be blank.");
        }
        if (name.contains("|")) {
            throw new IllegalArgumentException("name must not contain the | character.");
        }
        if (quantity < 1) {
            throw new IllegalArgumentException(
                    "quantity must be 1 or higher. You entered " + quantity + ".");
        }
        this.recordId = recordId.trim();
        this.name = name.trim();
        this.quantity = quantity;
    }

    public String getRecordId() {
        return recordId;
    }

    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }

    @Override
    public String toString() {
        return recordId + " | " + name + " | Quantity: " + quantity;
    }
}
