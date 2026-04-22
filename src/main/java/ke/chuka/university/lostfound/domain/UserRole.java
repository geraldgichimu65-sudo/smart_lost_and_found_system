package ke.chuka.university.lostfound.domain;

public enum UserRole {
    STUDENT("Student"),
    STAFF("Staff"),
    ADMIN("Administrator");

    private final String displayName;

    UserRole(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
