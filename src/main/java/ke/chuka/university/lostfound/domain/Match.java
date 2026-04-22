package ke.chuka.university.lostfound.domain;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents a computed match between a lost and found item.
 */
public class Match implements Comparable<Match> {
    private Long id;
    private Long lostItemId;
    private Long foundItemId;
    private double textSimilarityScore;
    private double imageSimilarityScore;
    private double compositeSimilarityScore;
    private boolean serialNumberMatch;
    private MatchStatus status;
    private LocalDateTime matchedAt;
    private LocalDateTime updatedAt;

    // Transient fields for display purposes
    private Item lostItem;
    private Item foundItem;

    public Match() {
        this.matchedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.status = MatchStatus.PENDING;
    }

    public Match(Long lostItemId, Long foundItemId, double textScore, 
                 double imageScore, double compositeScore) {
        this();
        this.lostItemId = lostItemId;
        this.foundItemId = foundItemId;
        this.textSimilarityScore = textScore;
        this.imageSimilarityScore = imageScore;
        this.compositeSimilarityScore = compositeScore;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getLostItemId() {
        return lostItemId;
    }

    public void setLostItemId(Long lostItemId) {
        this.lostItemId = lostItemId;
    }

    public Long getFoundItemId() {
        return foundItemId;
    }

    public void setFoundItemId(Long foundItemId) {
        this.foundItemId = foundItemId;
    }

    public double getTextSimilarityScore() {
        return textSimilarityScore;
    }

    public void setTextSimilarityScore(double textSimilarityScore) {
        this.textSimilarityScore = textSimilarityScore;
    }

    public double getImageSimilarityScore() {
        return imageSimilarityScore;
    }

    public void setImageSimilarityScore(double imageSimilarityScore) {
        this.imageSimilarityScore = imageSimilarityScore;
    }

    public double getCompositeSimilarityScore() {
        return compositeSimilarityScore;
    }

    public void setCompositeSimilarityScore(double compositeSimilarityScore) {
        this.compositeSimilarityScore = compositeSimilarityScore;
    }

    public boolean isSerialNumberMatch() {
        return serialNumberMatch;
    }

    public void setSerialNumberMatch(boolean serialNumberMatch) {
        this.serialNumberMatch = serialNumberMatch;
    }

    public MatchStatus getStatus() {
        return status;
    }

    public void setStatus(MatchStatus status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now();
    }

    public LocalDateTime getMatchedAt() {
        return matchedAt;
    }

    public void setMatchedAt(LocalDateTime matchedAt) {
        this.matchedAt = matchedAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Item getLostItem() {
        return lostItem;
    }

    public void setLostItem(Item lostItem) {
        this.lostItem = lostItem;
    }

    public Item getFoundItem() {
        return foundItem;
    }

    public void setFoundItem(Item foundItem) {
        this.foundItem = foundItem;
    }

    public int getPercentageScore() {
        return (int) Math.round(compositeSimilarityScore * 100);
    }

    public String getScoreCategory() {
        int percentage = getPercentageScore();
        if (percentage >= 80) return "HIGH";
        if (percentage >= 65) return "MEDIUM";
        return "LOW";
    }

    @Override
    public int compareTo(Match other) {
        return Double.compare(other.compositeSimilarityScore, this.compositeSimilarityScore);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Match match = (Match) o;
        return Objects.equals(id, match.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Match{" +
                "id=" + id +
                ", lostItemId=" + lostItemId +
                ", foundItemId=" + foundItemId +
                ", score=" + getPercentageScore() + "%" +
                ", status=" + status +
                '}';
    }
}
