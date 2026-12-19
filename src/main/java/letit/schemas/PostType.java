package letit.schemas;

public enum PostType {
    TEXT,
    MEDIA;

    public String value() {
        return name();
    }
}
