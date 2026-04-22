package ke.chuka.university.lostfound.domain;

import java.util.Objects;

/**
 * Represents a standardized campus location zone.
 */
public class Location {
    private Long id;
    private String zoneName;
    private String building;
    private String description;
    private boolean active;

    public Location() {
        this.active = true;
    }

    public Location(Long id, String zoneName, String building) {
        this.id = id;
        this.zoneName = zoneName;
        this.building = building;
        this.active = true;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getZoneName() {
        return zoneName;
    }

    public void setZoneName(String zoneName) {
        this.zoneName = zoneName;
    }

    public String getBuilding() {
        return building;
    }

    public void setBuilding(String building) {
        this.building = building;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getFullName() {
        return building != null ? zoneName + " (" + building + ")" : zoneName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Location location = (Location) o;
        return Objects.equals(id, location.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return getFullName();
    }
}
