package com.apptasticsoftware.rssreader.util;

import com.apptasticsoftware.rssreader.Enclosure;
import com.apptasticsoftware.rssreader.Item;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Utility class for computing differences between two snapshots of a feed's item collection.
 *
 * <p>Items are matched by their GUID first. If an item lacks a GUID, the link is used as a fallback
 * identifier. Items present in the new snapshot but not in the old are reported as <em>added</em>.
 * Items present in the old snapshot but not in the new are reported as <em>removed</em>. Items
 * present in both but with differing content are reported as <em>changed</em>, with a list of
 * the field names that differ.</p>
 *
 * <p>Typical usage:</p>
 * <pre>{@code
 * List<Item> previousSnapshot = ...;
 * List<Item> currentSnapshot = ...;
 * FeedDiffReport<Item> report = FeedDiff.diff(previousSnapshot, currentSnapshot);
 *
 * if (report.hasChanges()) {
 *     report.getAddedItems().forEach(item -> ...);
 *     report.getRemovedItems().forEach(item -> ...);
 *     report.getChangedItems().forEach(changed -> ...);
 * }
 * }</pre>
 */
public final class FeedDiff {

    private FeedDiff() {
    }

    /**
     * Computes the difference between two feed item snapshots.
     *
     * @param previousItems items from the earlier feed snapshot
     * @param currentItems  items from the later feed snapshot
     * @param <I>           the type of Item
     * @return a report containing added, removed, changed, and unchanged items
     * @throws NullPointerException if either collection is null
     */
    public static <I extends Item> FeedDiffReport<I> diff(Collection<I> previousItems,
                                                           Collection<I> currentItems) {
        Objects.requireNonNull(previousItems, "Previous items must not be null");
        Objects.requireNonNull(currentItems, "Current items must not be null");

        Map<String, I> previousById = indexByIdentifier(previousItems);
        Map<String, I> currentById = indexByIdentifier(currentItems);

        List<I> added = new ArrayList<>();
        List<I> removed = new ArrayList<>();
        List<ChangedItem<I>> changed = new ArrayList<>();
        List<I> unchanged = new ArrayList<>();

        for (Map.Entry<String, I> entry : currentById.entrySet()) {
            String id = entry.getKey();
            I current = entry.getValue();
            I previous = previousById.get(id);
            if (previous == null) {
                added.add(current);
            } else {
                List<String> changedFields = detectChangedFields(previous, current);
                if (changedFields.isEmpty()) {
                    unchanged.add(current);
                } else {
                    changed.add(new ChangedItem<>(previous, current, changedFields));
                }
            }
        }

        for (Map.Entry<String, I> entry : previousById.entrySet()) {
            if (!currentById.containsKey(entry.getKey())) {
                removed.add(entry.getValue());
            }
        }

        return new FeedDiffReport<>(added, removed, changed, unchanged);
    }

    /**
     * Computes the difference using two streams of feed items.
     *
     * @param previousItems items from the earlier feed snapshot
     * @param currentItems  items from the later feed snapshot
     * @param <I>           the type of Item
     * @return a report containing added, removed, changed, and unchanged items
     * @throws NullPointerException if either stream is null
     */
    public static <I extends Item> FeedDiffReport<I> diff(Stream<I> previousItems,
                                                           Stream<I> currentItems) {
        Objects.requireNonNull(previousItems, "Previous items stream must not be null");
        Objects.requireNonNull(currentItems, "Current items stream must not be null");
        return diff(previousItems.collect(Collectors.toList()), currentItems.collect(Collectors.toList()));
    }

    private static <I extends Item> Map<String, I> indexByIdentifier(Collection<I> items) {
        Map<String, I> index = new LinkedHashMap<>();
        for (I item : items) {
            String id = resolveIdentifier(item);
            if (id != null) {
                index.putIfAbsent(id, item);
            }
        }
        return index;
    }

    /**
     * Resolves the unique identifier for an item.
     * Priority: GUID > link.
     *
     * @param item the item to identify
     * @return the resolved identifier, or null if neither GUID nor link is present
     */
    static String resolveIdentifier(Item item) {
        Optional<String> guid = item.getGuid();
        if (guid.isPresent() && !guid.get().isBlank()) {
            return guid.get();
        }
        Optional<String> link = item.getLink();
        if (link.isPresent() && !link.get().isBlank()) {
            return link.get();
        }
        return null;
    }

    private static List<String> detectChangedFields(Item previous, Item current) {
        List<String> changed = new ArrayList<>();

        if (!Objects.equals(previous.getTitle(), current.getTitle())) {
            changed.add("title");
        }
        if (!Objects.equals(previous.getDescription(), current.getDescription())) {
            changed.add("description");
        }
        if (!Objects.equals(previous.getContent(), current.getContent())) {
            changed.add("content");
        }
        if (!Objects.equals(previous.getLink(), current.getLink())) {
            changed.add("link");
        }
        if (!Objects.equals(previous.getAuthor(), current.getAuthor())) {
            changed.add("author");
        }
        if (!Objects.equals(previous.getCategories(), current.getCategories())) {
            changed.add("categories");
        }
        if (!Objects.equals(previous.getGuid(), current.getGuid())) {
            changed.add("guid");
        }
        if (!Objects.equals(previous.getIsPermaLink(), current.getIsPermaLink())) {
            changed.add("isPermaLink");
        }
        if (!Objects.equals(previous.getPubDate(), current.getPubDate())) {
            changed.add("pubDate");
        }
        if (!Objects.equals(previous.getUpdated(), current.getUpdated())) {
            changed.add("updated");
        }
        if (!Objects.equals(previous.getComments(), current.getComments())) {
            changed.add("comments");
        }
        if (!equalsEnclosures(previous.getEnclosures(), current.getEnclosures())) {
            changed.add("enclosures");
        }

        return changed;
    }

    private static boolean equalsEnclosures(List<Enclosure> a, List<Enclosure> b) {
        if (a == null && b == null) return true;
        if (a == null || b == null) return false;
        if (a.size() != b.size()) return false;
        return a.equals(b);
    }
}
