package ke.chuka.university.lostfound.service;

import ke.chuka.university.lostfound.domain.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the MatchingEngine.
 */
class MatchingEngineTest {

    @Mock
    private ImageMatchingService imageMatchingService;

    private MatchingEngine matchingEngine;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        matchingEngine = new MatchingEngine(imageMatchingService);
    }

    @Test
    void testExactCategoryMatch() {
        Item lostItem = createTestItem(ItemType.LOST, ItemCategory.ELECTRONICS, 
                                      "Black", "iPhone", 1L, LocalDateTime.now());
        Item foundItem = createTestItem(ItemType.FOUND, ItemCategory.ELECTRONICS, 
                                       "Black", "iPhone", 1L, LocalDateTime.now());

        List<Match> matches = matchingEngine.findMatches(lostItem, Arrays.asList(foundItem));

        assertFalse(matches.isEmpty());
        Match match = matches.get(0);
        assertEquals(1.0, match.getTextSimilarityScore(), 0.01);
    }

    @Test
    void testNoCategoryMatch() {
        Item lostItem = createTestItem(ItemType.LOST, ItemCategory.ELECTRONICS, 
                                      "Black", "iPhone", 1L, LocalDateTime.now());
        Item foundItem = createTestItem(ItemType.FOUND, ItemCategory.BOOKS, 
                                       "Black", "iPhone", 1L, LocalDateTime.now());

        List<Match> matches = matchingEngine.findMatches(lostItem, Arrays.asList(foundItem));

        // Should still match but with lower score due to category mismatch
        if (!matches.isEmpty()) {
            Match match = matches.get(0);
            assertTrue(match.getTextSimilarityScore() < 0.60);
        }
    }

    @Test
    void testSerialNumberOverride() {
        Item lostItem = createTestItem(ItemType.LOST, ItemCategory.ELECTRONICS, 
                                      "Black", "iPhone", 1L, LocalDateTime.now());
        lostItem.setSerialNumber("SN123456");

        Item foundItem = createTestItem(ItemType.FOUND, ItemCategory.BOOKS, 
                                       "Red", "Samsung", 2L, LocalDateTime.now().minusDays(5));
        foundItem.setSerialNumber("SN123456");

        List<Match> matches = matchingEngine.findMatches(lostItem, Arrays.asList(foundItem));

        assertFalse(matches.isEmpty());
        Match match = matches.get(0);
        assertTrue(match.isSerialNumberMatch());
        assertEquals(1.0, match.getCompositeSimilarityScore(), 0.01);
    }

    @Test
    void testThresholdFiltering() {
        Item lostItem = createTestItem(ItemType.LOST, ItemCategory.ELECTRONICS, 
                                      "Black", "iPhone", 1L, LocalDateTime.now());
        
        Item poorMatch = createTestItem(ItemType.FOUND, ItemCategory.BOOKS, 
                                       "Red", "Notebook", 5L, LocalDateTime.now().minusDays(10));

        List<Match> matches = matchingEngine.findMatches(lostItem, Arrays.asList(poorMatch));

        // Poor match should be filtered out (below 65% threshold)
        assertTrue(matches.isEmpty() || matches.get(0).getCompositeSimilarityScore() >= 0.65);
    }

    @Test
    void testHybridScoreWithImages() {
        when(imageMatchingService.computeCosineSimilarity(any(), any())).thenReturn(0.85);

        Item lostItem = createTestItem(ItemType.LOST, ItemCategory.ELECTRONICS, 
                                      "Black", "iPhone", 1L, LocalDateTime.now());
        lostItem.addImage(createTestImage(1L, new float[1280]));

        Item foundItem = createTestItem(ItemType.FOUND, ItemCategory.ELECTRONICS, 
                                       "Black", "iPhone", 1L, LocalDateTime.now());
        foundItem.addImage(createTestImage(2L, new float[1280]));

        List<Match> matches = matchingEngine.findMatches(lostItem, Arrays.asList(foundItem));

        assertFalse(matches.isEmpty());
        Match match = matches.get(0);
        assertTrue(match.getImageSimilarityScore() > 0);
    }

    @Test
    void testTopMatchesLimit() {
        Item lostItem = createTestItem(ItemType.LOST, ItemCategory.ELECTRONICS, 
                                      "Black", "Phone", 1L, LocalDateTime.now());

        List<Item> foundItems = Arrays.asList(
            createTestItem(ItemType.FOUND, ItemCategory.ELECTRONICS, "Black", "Phone", 1L, LocalDateTime.now()),
            createTestItem(ItemType.FOUND, ItemCategory.ELECTRONICS, "Black", "Phone", 1L, LocalDateTime.now()),
            createTestItem(ItemType.FOUND, ItemCategory.ELECTRONICS, "Black", "Phone", 1L, LocalDateTime.now()),
            createTestItem(ItemType.FOUND, ItemCategory.ELECTRONICS, "Black", "Phone", 1L, LocalDateTime.now())
        );

        List<Match> allMatches = matchingEngine.findMatches(lostItem, foundItems);
        List<Match> topMatches = matchingEngine.getTopMatches(allMatches, 3);

        assertTrue(topMatches.size() <= 3);
    }

    private Item createTestItem(ItemType type, ItemCategory category, String color, 
                               String brand, Long locationId, LocalDateTime dateTime) {
        Item item = new Item();
        item.setId((long) (Math.random() * 10000));
        item.setType(type);
        item.setCategory(category);
        item.setPrimaryColor(color);
        item.setBrandModel(brand);
        item.setLocationId(locationId);
        item.setIncidentDateTime(dateTime);
        item.setStatus(ItemStatus.ACTIVE);
        return item;
    }

    private ItemImage createTestImage(Long itemId, float[] embedding) {
        ItemImage image = new ItemImage();
        image.setId((long) (Math.random() * 10000));
        image.setItemId(itemId);
        image.setFileName("test.jpg");
        image.setFilePath("/test/test.jpg");
        image.setEmbeddingVector(embedding);
        return image;
    }
}
