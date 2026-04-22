package ke.chuka.university.lostfound.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Unified entity for both lost and found items.
 * Follows single responsibility principle with clear separation of concerns.
 */
public class Item {
    private Long id;
    private ItemType type;
    private ItemCategory category;
    private String primaryColor;
    private String brandModel;
    private Long locationId;
    private String locationName;
    private LocalDateTime incidentDateTime;
    private String description;
    private String serialNumber;
    private String uniqueMarkings;
    private ItemStatus status;
    private Long submittedBy;
    private String submitterName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<ItemImage> images;

    public Item() {
        this.status = ItemStatus.ACTIVE;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.images = new ArrayList<>();
    }

    // Builder pattern for complex object construction
    public static class Builder {
        private final Item item;

        public Builder(ItemType type) {
            item = new Item();
            item.type = type;
        }

        public Builder category(ItemCategory category) {
            item.category = category;
            return this;
        }

        public Builder primaryColor(String color) {
            item.primaryColor = color;
            return this;
        }

        public Builder brandModel(String brandModel) {
            item.brandModel = brandModel;
            return this;
        }

        public Builder location(Long locationId, String locationName) {
            item.locationId = locationId;
            item.locationName = locationName;
            return this;
        }

        public Builder incidentDateTime(LocalDateTime dateTime) {
            item.incidentDateTime = dateTime;
            return this;
        }

        public Builder description(String description) {
            item.description = description;
            return this;
        }

        public Builder serialNumber(String serialNumber) {
            item.serialNumber = serialNumber;
            return this;
        }

        public Builder uniqueMarkings(String markings) {
            item.uniqueMarkings = markings;
            return this;
        }

        public Builder submittedBy(Long userId, String userName) {
            item.submittedBy = userId;
            item.submitterName = userName;
            return this;
        }

        public Item build() {
            if (item.category == null) {
                throw new IllegalStateException("Category is required");
            }
            if (item.locationId == null) {
                throw new IllegalStateException("Location is required");
            }
            if (item.incidentDateTime == null) {
                throw new IllegalStateException("Incident date/time is required");
            }
            return item;
        }
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ItemType getType() {
        return type;
    }

    public void setType(ItemType type) {
        this.type = type;
    }

    public ItemCategory getCategory() {
        return category;
    }

    public void setCategory(ItemCategory category) {
        this.category = category;
    }

    public String getPrimaryColor() {
        return primaryColor;
    }

    public void setPrimaryColor(String primaryColor) {
        this.primaryColor = primaryColor;
    }

    public String getBrandModel() {
        return brandModel;
    }

    public void setBrandModel(String brandModel) {
        this.brandModel = brandModel;
    }

    public Long getLocationId() {
        return locationId;
    }

    public void setLocationId(Long locationId) {
        this.locationId = locationId;
    }

    public String getLocationName() {
        return locationName;
    }

    public void setLocationName(String locationName) {
        this.locationName = locationName;
    }

    public LocalDateTime getIncidentDateTime() {
        return incidentDateTime;
    }

    public void setIncidentDateTime(LocalDateTime incidentDateTime) {
        this.incidentDateTime = incidentDateTime;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public String getUniqueMarkings() {
        return uniqueMarkings;
    }

    public void setUniqueMarkings(String uniqueMarkings) {
        this.uniqueMarkings = uniqueMarkings;
    }

    public ItemStatus getStatus() {
        return status;
    }

    public void setStatus(ItemStatus status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now();
    }

    public Long getSubmittedBy() {
        return submittedBy;
    }

    public void setSubmittedBy(Long submittedBy) {
        this.submittedBy = submittedBy;
    }

    public String getSubmitterName() {
        return submitterName;
    }

    public void setSubmitterName(String submitterName) {
        this.submitterName = submitterName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<ItemImage> getImages() {
        return new ArrayList<>(images);
    }

    public void setImages(List<ItemImage> images) {
        this.images = images != null ? new ArrayList<>(images) : new ArrayList<>();
    }

    public void addImage(ItemImage image) {
        if (this.images == null) {
            this.images = new ArrayList<>();
        }
        this.images.add(image);
    }

    public boolean hasSerialNumber() {
        return serialNumber != null && !serialNumber.trim().isEmpty();
    }

    public boolean hasImages() {
        return images != null && !images.isEmpty();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Item item = (Item) o;
        return Objects.equals(id, item.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Item{" +
                "id=" + id +
                ", type=" + type +
                ", category=" + category +
                ", brandModel='" + brandModel + '\'' +
                ", location='" + locationName + '\'' +
                ", status=" + status +
                '}';
    }
}
