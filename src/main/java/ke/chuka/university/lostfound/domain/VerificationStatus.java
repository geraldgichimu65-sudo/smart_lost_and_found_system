package ke.chuka.university.lostfound.domain;

public enum VerificationStatus {
    PENDING("Pending Admin Review"),
    APPROVED("Approved"),
    REJECTED("Rejected");

    private final String displayName;

    VerificationStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
