package letit.schemas;

public enum JobLocation {
    REMOTE,
    ONSITE,
    HYBRID;

    public String value() {
        return name();
    }
}
