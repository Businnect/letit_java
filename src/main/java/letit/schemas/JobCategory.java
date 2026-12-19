package letit.schemas;

public enum JobCategory {
    PROGRAMMING,
    BLOCKCHAIN,
    DESIGN,
    MARKETING,
    CUSTOMER_SUPPORT,
    WRITING,
    PRODUCT,
    SERVICE,
    HUMAN_RESOURCE,
    OTHERS;

    public String value() {
        if (this == OTHERS) {
            return "ELSE";
        }
        return name().replace("_", "");
    }
}
