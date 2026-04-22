package ke.chuka.university.lostfound.domain;

public enum MatchStatus {
    PENDING("Pending"),
    ACCEPTED("Accepted"),
    REJECTED("Rejected"),
    VERIFIED("Verified"),
    CLAIMED("Claimed"),
    DISMISSED("Dismissed");

    private final String displayName;

    MatchStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
