package com.apptasticsoftware.rssreader.util;

import com.apptasticsoftware.rssreader.Item;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Represents the difference report between two feed snapshots taken at different points in time.
 * Contains categorized lists of items that were added, removed, or had their content changed.
 *
 * <p>Typical usage scenario: Feed change monitoring, incremental updates, change notification systems.</p>
 *
 * @param <I> the type of Item, typically extending {@link Item}
 */
public class FeedDiffReport<I extends Item> {

    private final List<I> addedItems;
    private final List<I> removedItems;
    private final List<ChangedItem<I>> changedItems;
    private final List<I> unchangedItems;

    /**
     * Constructs a FeedDiffReport with categorized item lists.
     *
     * @param addedItems     items present in the new snapshot but absent in the old snapshot
     * @param removedItems   items present in the old snapshot but absent in the new snapshot
     * @param changedItems   items present in both snapshots but with modified content
     * @param unchangedItems items present in both snapshots with identical content
     */
    public FeedDiffReport(List<I> addedItems, List<I> removedItems,
                          List<ChangedItem<I>> changedItems, List<I> unchangedItems) {
        this.addedItems = addedItems == null ? Collections.emptyList() : Collections.unmodifiableList(addedItems);
        this.removedItems = removedItems == null ? Collections.emptyList() : Collections.unmodifiableList(removedItems);
        this.changedItems = changedItems == null ? Collections.emptyList() : Collections.unmodifiableList(changedItems);
        this.unchangedItems = unchangedItems == null ? Collections.emptyList() : Collections.unmodifiableList(unchangedItems);
    }

    /**
     * Returns an unmodifiable list of items that were added (present in new, absent in old).
     *
     * @return list of added items (never null)
     */
    public List<I> getAddedItems() {
        return addedItems;
    }

    /**
     * Returns an unmodifiable list of items that were removed (present in old, absent in new).
     *
     * @return list of removed items (never null)
     */
    public List<I> getRemovedItems() {
        return removedItems;
    }

    /**
     * Returns an unmodifiable list of items that had their content changed between snapshots.
     *
     * @return list of changed items (never null)
     */
    public List<ChangedItem<I>> getChangedItems() {
        return changedItems;
    }

    /**
     * Returns an unmodifiable list of items that remained unchanged between snapshots.
     *
     * @return list of unchanged items (never null)
     */
    public List<I> getUnchangedItems() {
        return unchangedItems;
    }

    /**
     * Checks whether there are any differences between the two snapshots.
     *
     * @return {@code true} if there is at least one added, removed, or changed item
     */
    public boolean hasChanges() {
        return !addedItems.isEmpty() || !removedItems.isEmpty() || !changedItems.isEmpty();
    }

    /**
     * Returns the total count of all changed items (added + removed + changed).
     *
     * @return total number of differences
     */
    public int getTotalChangeCount() {
        return addedItems.size() + removedItems.size() + changedItems.size();
    }

    /**
     * Returns the number of added items.
     *
     * @return count of added items
     */
    public int getAddedCount() {
        return addedItems.size();
    }

    /**
     * Returns the number of removed items.
     *
     * @return count of removed items
     */
    public int getRemovedCount() {
        return removedItems.size();
    }

    /**
     * Returns the number of changed items.
     *
     * @return count of changed items
     */
    public int getChangedCount() {
        return changedItems.size();
    }

    /**
     * Returns the number of unchanged items.
     *
     * @return count of unchanged items
     */
    public int getUnchangedCount() {
        return unchangedItems.size();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FeedDiffReport<?> that = (FeedDiffReport<?>) o;
        return Objects.equals(addedItems, that.addedItems) &&
                Objects.equals(removedItems, that.removedItems) &&
                Objects.equals(changedItems, that.changedItems) &&
                Objects.equals(unchangedItems, that.unchangedItems);
    }

    @Override
    public int hashCode() {
        return Objects.hash(addedItems, removedItems, changedItems, unchangedItems);
    }

    @Override
    public String toString() {
        return "FeedDiffReport{" +
                "added=" + addedItems.size() +
                ", removed=" + removedItems.size() +
                ", changed=" + changedItems.size() +
                ", unchanged=" + unchangedItems.size() +
                '}';
    }
}
