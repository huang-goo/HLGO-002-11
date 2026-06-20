package com.apptasticsoftware.rssreader.util;

import com.apptasticsoftware.rssreader.Enclosure;
import com.apptasticsoftware.rssreader.Item;
import com.apptasticsoftware.rssreader.internal.ItemImpl;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SuppressWarnings("java:S5738")
class FeedDiffTest {

    private static ItemImpl createItem(String guid, String title, String link) {
        ItemImpl item = new ItemImpl(Default.getDateTimeParser());
        item.setGuid(guid);
        item.setTitle(title);
        item.setLink(link);
        return item;
    }

    private static ItemImpl createItemWithLink(String link, String title) {
        ItemImpl item = new ItemImpl(Default.getDateTimeParser());
        item.setLink(link);
        item.setTitle(title);
        return item;
    }

    @Test
    void testNoChanges() {
        List<Item> previous = new ArrayList<>();
        previous.add(createItem("guid-1", "Title 1", "https://example.com/1"));
        previous.add(createItem("guid-2", "Title 2", "https://example.com/2"));

        List<Item> current = new ArrayList<>();
        current.add(createItem("guid-1", "Title 1", "https://example.com/1"));
        current.add(createItem("guid-2", "Title 2", "https://example.com/2"));

        FeedDiffReport<Item> report = FeedDiff.diff(previous, current);

        assertThat(report.hasChanges()).isFalse();
        assertThat(report.getAddedItems()).isEmpty();
        assertThat(report.getRemovedItems()).isEmpty();
        assertThat(report.getChangedItems()).isEmpty();
        assertThat(report.getUnchangedItems()).hasSize(2);
        assertThat(report.getTotalChangeCount()).isZero();
    }

    @Test
    void testAddedItems() {
        List<Item> previous = new ArrayList<>();
        previous.add(createItem("guid-1", "Title 1", "https://example.com/1"));

        List<Item> current = new ArrayList<>();
        current.add(createItem("guid-1", "Title 1", "https://example.com/1"));
        current.add(createItem("guid-2", "Title 2", "https://example.com/2"));
        current.add(createItem("guid-3", "Title 3", "https://example.com/3"));

        FeedDiffReport<Item> report = FeedDiff.diff(previous, current);

        assertThat(report.hasChanges()).isTrue();
        assertThat(report.getAddedItems()).hasSize(2);
        assertThat(report.getAddedItems().stream().map(i -> i.getGuid().orElse(null)))
                .containsExactlyInAnyOrder("guid-2", "guid-3");
        assertThat(report.getRemovedItems()).isEmpty();
        assertThat(report.getChangedItems()).isEmpty();
        assertThat(report.getUnchangedItems()).hasSize(1);
        assertThat(report.getAddedCount()).isEqualTo(2);
        assertThat(report.getTotalChangeCount()).isEqualTo(2);
    }

    @Test
    void testRemovedItems() {
        List<Item> previous = new ArrayList<>();
        previous.add(createItem("guid-1", "Title 1", "https://example.com/1"));
        previous.add(createItem("guid-2", "Title 2", "https://example.com/2"));
        previous.add(createItem("guid-3", "Title 3", "https://example.com/3"));

        List<Item> current = new ArrayList<>();
        current.add(createItem("guid-1", "Title 1", "https://example.com/1"));

        FeedDiffReport<Item> report = FeedDiff.diff(previous, current);

        assertThat(report.hasChanges()).isTrue();
        assertThat(report.getAddedItems()).isEmpty();
        assertThat(report.getRemovedItems()).hasSize(2);
        assertThat(report.getRemovedItems().stream().map(i -> i.getGuid().orElse(null)))
                .containsExactlyInAnyOrder("guid-2", "guid-3");
        assertThat(report.getChangedItems()).isEmpty();
        assertThat(report.getUnchangedItems()).hasSize(1);
        assertThat(report.getRemovedCount()).isEqualTo(2);
    }

    @Test
    void testChangedItems_titleChanged() {
        List<Item> previous = new ArrayList<>();
        previous.add(createItem("guid-1", "Old Title", "https://example.com/1"));

        List<Item> current = new ArrayList<>();
        current.add(createItem("guid-1", "New Title", "https://example.com/1"));

        FeedDiffReport<Item> report = FeedDiff.diff(previous, current);

        assertThat(report.hasChanges()).isTrue();
        assertThat(report.getChangedItems()).hasSize(1);
        assertThat(report.getChangedCount()).isEqualTo(1);
        ChangedItem<Item> changed = report.getChangedItems().get(0);
        assertThat(changed.getPreviousItem().getTitle()).contains("Old Title");
        assertThat(changed.getCurrentItem().getTitle()).contains("New Title");
        assertThat(changed.getChangedFields()).containsExactly("title");
    }

    @Test
    void testChangedItems_multipleFieldsChanged() {
        ItemImpl prev = createItem("guid-1", "Old Title", "https://example.com/1");
        prev.setDescription("Old description");
        prev.setPubDate("Mon, 01 Jan 2024 00:00:00 GMT");

        ItemImpl curr = createItem("guid-1", "New Title", "https://example.com/1");
        curr.setDescription("New description");
        curr.setPubDate("Tue, 02 Jan 2024 00:00:00 GMT");

        FeedDiffReport<Item> report = FeedDiff.diff(List.of(prev), List.of(curr));

        assertThat(report.getChangedItems()).hasSize(1);
        ChangedItem<Item> changed = report.getChangedItems().get(0);
        assertThat(changed.getChangedFields()).containsExactlyInAnyOrder("title", "description", "pubDate");
    }

    @Test
    void testChangedItems_descriptionAndContent() {
        ItemImpl prev = createItem("guid-1", "Title", "https://example.com/1");
        prev.setDescription("Old description");

        ItemImpl curr = createItem("guid-1", "Title", "https://example.com/1");
        curr.setContent("New content");

        FeedDiffReport<Item> report = FeedDiff.diff(List.of(prev), List.of(curr));

        assertThat(report.getChangedItems()).hasSize(1);
        ChangedItem<Item> changed = report.getChangedItems().get(0);
        assertThat(changed.getChangedFields()).containsExactlyInAnyOrder("description", "content");
    }

    @Test
    void testChangedItems_categoriesChanged() {
        ItemImpl prev = createItem("guid-1", "Title", "https://example.com/1");
        prev.addCategory("tech");
        prev.addCategory("news");

        ItemImpl curr = createItem("guid-1", "Title", "https://example.com/1");
        curr.addCategory("tech");
        curr.addCategory("sports");

        FeedDiffReport<Item> report = FeedDiff.diff(List.of(prev), List.of(curr));

        assertThat(report.getChangedItems()).hasSize(1);
        assertThat(report.getChangedItems().get(0).getChangedFields()).contains("categories");
    }

    @Test
    void testChangedItems_enclosuresChanged() {
        ItemImpl prev = createItem("guid-1", "Title", "https://example.com/1");
        Enclosure enc1 = new Enclosure();
        enc1.setUrl("https://example.com/audio.mp3");
        enc1.setType("audio/mpeg");
        prev.addEnclosure(enc1);

        ItemImpl curr = createItem("guid-1", "Title", "https://example.com/1");
        Enclosure enc2 = new Enclosure();
        enc2.setUrl("https://example.com/video.mp4");
        enc2.setType("video/mp4");
        curr.addEnclosure(enc2);

        FeedDiffReport<Item> report = FeedDiff.diff(List.of(prev), List.of(curr));

        assertThat(report.getChangedItems()).hasSize(1);
        assertThat(report.getChangedItems().get(0).getChangedFields()).contains("enclosures");
    }

    @Test
    void testFallbackToLinkWhenNoGuid() {
        ItemImpl prev = createItemWithLink("https://example.com/article-1", "Old Title");
        ItemImpl curr = createItemWithLink("https://example.com/article-1", "New Title");

        FeedDiffReport<Item> report = FeedDiff.diff(List.of(prev), List.of(curr));

        assertThat(report.getChangedItems()).hasSize(1);
        assertThat(report.getChangedItems().get(0).getChangedFields()).contains("title");
    }

    @Test
    void testMixedGuidAndLinkIdentifiers() {
        ItemImpl prev1 = createItem("guid-1", "Item 1", "https://example.com/1");
        ItemImpl prev2 = createItemWithLink("https://example.com/2", "Item 2");

        ItemImpl curr1 = createItem("guid-1", "Item 1 Updated", "https://example.com/1");
        ItemImpl curr2 = createItemWithLink("https://example.com/2", "Item 2 Updated");

        FeedDiffReport<Item> report = FeedDiff.diff(List.of(prev1, prev2), List.of(curr1, curr2));

        assertThat(report.getChangedItems()).hasSize(2);
    }

    @Test
    void testEmptyCollections() {
        FeedDiffReport<Item> report = FeedDiff.diff(List.of(), List.of());

        assertThat(report.hasChanges()).isFalse();
        assertThat(report.getAddedItems()).isEmpty();
        assertThat(report.getRemovedItems()).isEmpty();
        assertThat(report.getChangedItems()).isEmpty();
        assertThat(report.getUnchangedItems()).isEmpty();
    }

    @Test
    void testPreviousEmpty() {
        ItemImpl item = createItem("guid-1", "Title", "https://example.com/1");
        FeedDiffReport<Item> report = FeedDiff.diff(List.of(), List.of(item));

        assertThat(report.getAddedItems()).hasSize(1);
        assertThat(report.getRemovedItems()).isEmpty();
    }

    @Test
    void testCurrentEmpty() {
        ItemImpl item = createItem("guid-1", "Title", "https://example.com/1");
        FeedDiffReport<Item> report = FeedDiff.diff(List.of(item), List.of());

        assertThat(report.getAddedItems()).isEmpty();
        assertThat(report.getRemovedItems()).hasSize(1);
    }

    @Test
    void testDiffWithStreams() {
        ItemImpl prev = createItem("guid-1", "Old Title", "https://example.com/1");
        ItemImpl curr = createItem("guid-1", "New Title", "https://example.com/1");

        FeedDiffReport<Item> report = FeedDiff.diff(Stream.of(prev), Stream.of(curr));

        assertThat(report.getChangedItems()).hasSize(1);
    }

    @Test
    void testNullPreviousThrows() {
        assertThatThrownBy(() -> FeedDiff.diff(null, List.of()))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Previous items must not be null");
    }

    @Test
    void testNullCurrentThrows() {
        assertThatThrownBy(() -> FeedDiff.diff(List.of(), (List<Item>) null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Current items must not be null");
    }

    @Test
    void testNullStreamPreviousThrows() {
        assertThatThrownBy(() -> FeedDiff.diff((Stream<Item>) null, Stream.empty()))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void testNullStreamCurrentThrows() {
        assertThatThrownBy(() -> FeedDiff.diff(Stream.empty(), (Stream<Item>) null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void testCombinedScenario() {
        ItemImpl unchanged = createItem("guid-keep", "Keep Me", "https://example.com/keep");
        ItemImpl oldRemoved = createItem("guid-remove", "Remove Me", "https://example.com/remove");
        ItemImpl oldChanged = createItem("guid-change", "Old Content", "https://example.com/change");
        ItemImpl newChanged = createItem("guid-change", "New Content", "https://example.com/change");
        ItemImpl newAdded = createItem("guid-add", "Add Me", "https://example.com/add");

        List<Item> previous = List.of(unchanged, oldRemoved, oldChanged);
        List<Item> current = List.of(unchanged, newChanged, newAdded);

        FeedDiffReport<Item> report = FeedDiff.diff(previous, current);

        assertThat(report.hasChanges()).isTrue();
        assertThat(report.getAddedCount()).isEqualTo(1);
        assertThat(report.getRemovedCount()).isEqualTo(1);
        assertThat(report.getChangedCount()).isEqualTo(1);
        assertThat(report.getUnchangedCount()).isEqualTo(1);
        assertThat(report.getTotalChangeCount()).isEqualTo(3);

        assertThat(report.getAddedItems().get(0).getGuid()).contains("guid-add");
        assertThat(report.getRemovedItems().get(0).getGuid()).contains("guid-remove");
        assertThat(report.getChangedItems().get(0).getChangedFields()).contains("title");
        assertThat(report.getUnchangedItems().get(0).getGuid()).contains("guid-keep");
    }

    @Test
    void testResolveIdentifier_prefersGuidOverLink() {
        ItemImpl item = createItem("the-guid", "Title", "https://example.com/link");
        String id = FeedDiff.resolveIdentifier(item);
        assertThat(id).isEqualTo("the-guid");
    }

    @Test
    void testResolveIdentifier_fallsBackToLink() {
        ItemImpl item = createItemWithLink("https://example.com/link", "Title");
        String id = FeedDiff.resolveIdentifier(item);
        assertThat(id).isEqualTo("https://example.com/link");
    }

    @Test
    void testResolveIdentifier_blankGuidFallsBackToLink() {
        ItemImpl item = new ItemImpl(Default.getDateTimeParser());
        item.setGuid("   ");
        item.setLink("https://example.com/link");
        String id = FeedDiff.resolveIdentifier(item);
        assertThat(id).isEqualTo("https://example.com/link");
    }

    @Test
    void testResolveIdentifier_noIdentifierReturnsNull() {
        ItemImpl item = new ItemImpl(Default.getDateTimeParser());
        String id = FeedDiff.resolveIdentifier(item);
        assertThat(id).isNull();
    }

    @Test
    void testFeedDiffReportToString() {
        FeedDiffReport<Item> report = FeedDiff.diff(
                List.of(createItem("guid-1", "T1", "l1")),
                List.of(createItem("guid-1", "T1", "l1"), createItem("guid-2", "T2", "l2"))
        );
        String str = report.toString();
        assertThat(str).contains("added=1");
        assertThat(str).contains("removed=0");
        assertThat(str).contains("unchanged=1");
    }

    @Test
    void testChangedItemToString() {
        ItemImpl prev = createItem("guid-1", "Old", "l1");
        ItemImpl curr = createItem("guid-1", "New", "l1");
        ChangedItem<Item> changed = new ChangedItem<>(prev, curr, List.of("title"));
        String str = changed.toString();
        assertThat(str).contains("guid-1");
        assertThat(str).contains("title");
    }
}
