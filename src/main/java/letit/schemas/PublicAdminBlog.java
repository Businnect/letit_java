package letit.schemas;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PublicAdminBlog {
    public String body;
    public String category;
    public String cover;

    @JsonProperty("is_featured")
    public boolean isFeatured;

    @JsonProperty("published_at")
    public String publishedAt;

    public String slug;
    public String summary;
    public String title;
}
