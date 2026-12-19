package letit.schemas;

public enum JobStatus {
    DRAFT,
    PAID,
    CONFIRMED,
    HOLD,
    REVIEW,
    CLOSED,
    PENDING_REVIEW,
    REJECTED;

    public String value() {
        return name();
    }
}
