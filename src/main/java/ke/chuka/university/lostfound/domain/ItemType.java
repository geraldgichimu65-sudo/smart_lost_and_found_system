package ke.chuka.university.lostfound.domain;

public enum ItemType {
    LOST("Lost"),
    FOUND("Found");

    private final String displayName;

    ItemType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public ItemType getCounterpart() {
        return this == LOST ? FOUND : LOST;
    }
}
