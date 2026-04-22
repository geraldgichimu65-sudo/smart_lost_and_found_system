package ke.chuka.university.lostfound.domain;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents an uploaded image with its MobileNet embedding vector.
 */
public class ItemImage {
    private Long id;
    private Long itemId;
    private String fileName;
    private String filePath;
    private float[] embeddingVector;
    private LocalDateTime uploadedAt;

    public ItemImage() {
        this.uploadedAt = LocalDateTime.now();
    }

    public ItemImage(Long itemId, String fileName, String filePath, float[] embeddingVector) {
        this.itemId = itemId;
        this.fileName = fileName;
        this.filePath = filePath;
        this.embeddingVector = embeddingVector;
        this.uploadedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getItemId() {
        return itemId;
    }

    public void setItemId(Long itemId) {
        this.itemId = itemId;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public float[] getEmbeddingVector() {
        return embeddingVector;
    }

    public void setEmbeddingVector(float[] embeddingVector) {
        this.embeddingVector = embeddingVector;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(LocalDateTime uploadedAt) {
        this.uploadedAt = uploadedAt;
    }

    public boolean hasEmbedding() {
        return embeddingVector != null && embeddingVector.length > 0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ItemImage that = (ItemImage) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "ItemImage{" +
                "id=" + id +
                ", itemId=" + itemId +
                ", fileName='" + fileName + '\'' +
                ", hasEmbedding=" + hasEmbedding() +
                '}';
    }
}
