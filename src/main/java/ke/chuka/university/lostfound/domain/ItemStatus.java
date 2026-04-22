package ke.chuka.university.lostfound.domain;

public enum ItemStatus {
    ACTIVE("Active"),
    MATCHED("Matched"),
    CLAIMED("Claimed"),
    CLOSED("Closed"),
    ARCHIVED("Archived");

    private final String displayName;

    ItemStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
