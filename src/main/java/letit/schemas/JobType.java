package letit.schemas;

public enum JobType {
    FULL_TIME,
    PART_TIME,
    CONTRACT,
    FREELANCE,
    INTERNSHIP;

    public String value() {
        return name().replace("_", "");
    }
}
