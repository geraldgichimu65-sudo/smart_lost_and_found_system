package ke.chuka.university.lostfound.service;

import ke.chuka.university.lostfound.domain.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Core matching engine implementing weighted attribute similarity algorithm.
 * Follows the specification: Category (45%), Location (20%), Brand (15%), Color (10%), Time (10%).
 */
public class MatchingEngine {
    private static final Logger logger = LoggerFactory.getLogger(MatchingEngine.class);

    // Attribute weights as per specification
    private static final double WEIGHT_CATEGORY = 0.45;
    private static final double WEIGHT_LOCATION = 0.20;
    private static final double WEIGHT_BRAND = 0.15;
    private static final double WEIGHT_COLOR = 0.10;
    private static final double WEIGHT_TIME = 0.10;

    // Hybrid scoring weights
    private static final double WEIGHT_TEXT = 0.60;
    private static final double WEIGHT_IMAGE = 0.40;

    // Match threshold
    private static final double MATCH_THRESHOLD = 0.65;

    // Time proximity threshold (24 hours)
    private static final long TIME_PROXIMITY_HOURS = 24;

    private final ImageMatchingService imageMatchingService;

    public MatchingEngine(ImageMatchingService imageMatchingService) {
        this.imageMatchingService = imageMatchingService;
    }

    /**
     * Computes matches for a newly submitted item against all counterpart items.
     * 
     * @param newItem The newly submitted item
     * @param counterpartItems List of items of the opposite type (lost vs found)
     * @return List of matches sorted by similarity score (descending)
     */
    public List<Match> findMatches(Item newItem, List<Item> counterpartItems) {
        logger.debug("Finding matches for item {} against {} candidates", 
                     newItem.getId(), counterpartItems.size());

        List<Match> matches = new ArrayList<>();

        for (Item candidate : counterpartItems) {
            // Skip if not active
            if (candidate.getStatus() != ItemStatus.ACTIVE) {
                continue;
            }

            Match match = computeMatch(newItem, candidate);
            
            if (match.getCompositeSimilarityScore() >= MATCH_THRESHOLD) {
                matches.add(match);
                logger.debug("Match found: {} with score {}%", 
                           candidate.getId(), match.getPercentageScore());
            }
        }

        // Sort by composite score descending
        Collections.sort(matches);

        logger.info("Found {} matches above threshold for item {}", matches.size(), newItem.getId());
        return matches;
    }

    /**
     * Computes a match between two items (one lost, one found).
     */
    private Match computeMatch(Item item1, Item item2) {
        Item lostItem = item1.getType() == ItemType.LOST ? item1 : item2;
        Item foundItem = item1.getType() == ItemType.FOUND ? item1 : item2;

        Match match = new Match();
        match.setLostItemId(lostItem.getId());
        match.setFoundItemId(foundItem.getId());
        match.setLostItem(lostItem);
        match.setFoundItem(foundItem);

        // Check for serial number exact match first
        if (hasSerialNumberMatch(lostItem, foundItem)) {
            match.setSerialNumberMatch(true);
            match.setTextSimilarityScore(1.0);
            match.setImageSimilarityScore(1.0);
            match.setCompositeSimilarityScore(1.0);
            return match;
        }

        // Compute text-based similarity
        double textScore = computeTextSimilarity(lostItem, foundItem);
        match.setTextSimilarityScore(textScore);

        // Compute image-based similarity if both have images
        double imageScore = 0.0;
        if (lostItem.hasImages() && foundItem.hasImages()) {
            imageScore = computeImageSimilarity(lostItem, foundItem);
            match.setImageSimilarityScore(imageScore);
        }

        // Compute composite score
        double compositeScore;
        if (lostItem.hasImages() && foundItem.hasImages()) {
            compositeScore = (textScore * WEIGHT_TEXT) + (imageScore * WEIGHT_IMAGE);
        } else {
            compositeScore = textScore;
        }

        match.setCompositeSimilarityScore(compositeScore);
        return match;
    }

    /**
     * Computes weighted text-based similarity score.
     */
    private double computeTextSimilarity(Item item1, Item item2) {
        double categoryScore = computeCategorySimilarity(item1.getCategory(), item2.getCategory());
        double locationScore = computeLocationSimilarity(item1.getLocationId(), item2.getLocationId());
        double brandScore = computeStringSimilarity(item1.getBrandModel(), item2.getBrandModel());
        double colorScore = computeStringSimilarity(item1.getPrimaryColor(), item2.getPrimaryColor());
        double timeScore = computeTimeSimilarity(item1.getIncidentDateTime(), item2.getIncidentDateTime());

        double weightedScore = 
            (categoryScore * WEIGHT_CATEGORY) +
            (locationScore * WEIGHT_LOCATION) +
            (brandScore * WEIGHT_BRAND) +
            (colorScore * WEIGHT_COLOR) +
            (timeScore * WEIGHT_TIME);

        return weightedScore;
    }

    /**
     * Category similarity: 1.0 for exact match, 0.0 otherwise.
     */
    private double computeCategorySimilarity(ItemCategory cat1, ItemCategory cat2) {
        if (cat1 == null || cat2 == null) return 0.0;
        return cat1 == cat2 ? 1.0 : 0.0;
    }

    /**
     * Location similarity: 1.0 for exact match, 0.0 otherwise.
     */
    private double computeLocationSimilarity(Long loc1, Long loc2) {
        if (loc1 == null || loc2 == null) return 0.0;
        return loc1.equals(loc2) ? 1.0 : 0.0;
    }

    /**
     * String similarity: 1.0 for exact match (case-insensitive), 
     * 0.5 for partial match, 0.0 for no match.
     */
    private double computeStringSimilarity(String str1, String str2) {
        if (str1 == null || str2 == null || str1.trim().isEmpty() || str2.trim().isEmpty()) {
            return 0.0;
        }

        String s1 = str1.trim().toLowerCase();
        String s2 = str2.trim().toLowerCase();

        if (s1.equals(s2)) {
            return 1.0;
        }

        // Partial match: one contains the other
        if (s1.contains(s2) || s2.contains(s1)) {
            return 0.5;
        }

        return 0.0;
    }

    /**
     * Time similarity: 1.0 if within 24 hours, 0.5 if within 7 days, 0.0 otherwise.
     */
    private double computeTimeSimilarity(LocalDateTime time1, LocalDateTime time2) {
        if (time1 == null || time2 == null) return 0.0;

        long hoursDiff = Math.abs(Duration.between(time1, time2).toHours());

        if (hoursDiff <= TIME_PROXIMITY_HOURS) {
            return 1.0;
        } else if (hoursDiff <= 168) { // 7 days
            return 0.5;
        }

        return 0.0;
    }

    /**
     * Checks if serial numbers match exactly (case-insensitive, whitespace-normalized).
     */
    private boolean hasSerialNumberMatch(Item item1, Item item2) {
        if (!item1.hasSerialNumber() || !item2.hasSerialNumber()) {
            return false;
        }

        String serial1 = normalizeString(item1.getSerialNumber());
        String serial2 = normalizeString(item2.getSerialNumber());

        return serial1.equals(serial2);
    }

    /**
     * Computes image similarity using MobileNet embeddings and cosine similarity.
     */
    private double computeImageSimilarity(Item item1, Item item2) {
        try {
            List<ItemImage> images1 = item1.getImages();
            List<ItemImage> images2 = item2.getImages();

            if (images1.isEmpty() || images2.isEmpty()) {
                return 0.0;
            }

            // Use first image from each item for comparison
            ItemImage img1 = images1.get(0);
            ItemImage img2 = images2.get(0);

            if (!img1.hasEmbedding() || !img2.hasEmbedding()) {
                return 0.0;
            }

            return imageMatchingService.computeCosineSimilarity(
                img1.getEmbeddingVector(), 
                img2.getEmbeddingVector()
            );

        } catch (Exception e) {
            logger.error("Error computing image similarity", e);
            return 0.0;
        }
    }

    /**
     * Normalizes a string for comparison: lowercase, trim, remove extra whitespace.
     */
    private String normalizeString(String str) {
        if (str == null) return "";
        return str.trim().toLowerCase().replaceAll("\\s+", " ");
    }

    /**
     * Returns the top N matches from a list.
     */
    public List<Match> getTopMatches(List<Match> matches, int topN) {
        if (matches.size() <= topN) {
            return matches;
        }
        return matches.subList(0, topN);
    }
}
