package com.apptasticsoftware.rssreader.util;

import com.apptasticsoftware.rssreader.Item;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Represents an item that has undergone content changes between two feed snapshots.
 * Holds references to both the previous and current versions of the item,
 * along with a list of field names that were detected as changed.
 *
 * @param <I> the type of Item, typically extending {@link Item}
 */
public class ChangedItem<I extends Item> {

    private final I previousItem;
    private final I currentItem;
    private final List<String> changedFields;

    /**
     * Constructs a ChangedItem instance.
     *
     * @param previousItem  the item from the earlier feed snapshot (must not be null)
     * @param currentItem   the item from the later feed snapshot (must not be null)
     * @param changedFields list of field names that differ between the two versions
     */
    public ChangedItem(I previousItem, I currentItem, List<String> changedFields) {
        this.previousItem = Objects.requireNonNull(previousItem, "Previous item must not be null");
        this.currentItem = Objects.requireNonNull(currentItem, "Current item must not be null");
        this.changedFields = changedFields == null ? Collections.emptyList() : Collections.unmodifiableList(changedFields);
    }

    /**
     * Returns the item from the earlier feed snapshot.
     *
     * @return previous version of the item
     */
    public I getPreviousItem() {
        return previousItem;
    }

    /**
     * Returns the item from the later feed snapshot.
     *
     * @return current version of the item
     */
    public I getCurrentItem() {
        return currentItem;
    }

    /**
     * Returns an unmodifiable list of field names that were detected as changed
     * between the previous and current versions.
     *
     * @return list of changed field names (never null)
     */
    public List<String> getChangedFields() {
        return changedFields;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ChangedItem<?> that = (ChangedItem<?>) o;
        return Objects.equals(previousItem, that.previousItem) &&
                Objects.equals(currentItem, that.currentItem) &&
                Objects.equals(changedFields, that.changedFields);
    }

    @Override
    public int hashCode() {
        return Objects.hash(previousItem, currentItem, changedFields);
    }

    @Override
    public String toString() {
        return "ChangedItem{" +
                "previousItem=" + previousItem.getGuid().orElse("?") +
                ", currentItem=" + currentItem.getGuid().orElse("?") +
                ", changedFields=" + changedFields +
                '}';
    }
}
