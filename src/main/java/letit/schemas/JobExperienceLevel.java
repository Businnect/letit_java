package letit.schemas;

public enum JobExperienceLevel {
    ALL,
    JUNIOR,
    MID,
    SENIOR,
    NO_EXPERIENCE_REQUIRED;

    public String value() {
        return name().replace("_", "");
    }
}
