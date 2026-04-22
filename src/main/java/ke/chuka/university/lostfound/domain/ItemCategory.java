package ke.chuka.university.lostfound.domain;

public enum ItemCategory {
    ELECTRONICS("Electronics"),
    DOCUMENTS("Documents"),
    ACCESSORIES("Accessories"),
    CLOTHING("Clothing"),
    KEYS("Keys"),
    BOOKS("Books"),
    PERSONAL_ITEMS("Personal Items"),
    OTHER("Other");

    private final String displayName;

    ItemCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static ItemCategory fromString(String text) {
        for (ItemCategory category : ItemCategory.values()) {
            if (category.displayName.equalsIgnoreCase(text) || 
                category.name().equalsIgnoreCase(text)) {
                return category;
            }
        }
        return OTHER;
    }
}
