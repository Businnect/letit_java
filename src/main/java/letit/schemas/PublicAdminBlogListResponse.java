package letit.schemas;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PublicAdminBlogListResponse {
    public List<PublicAdminBlog> list;

    @JsonProperty("total_list")
    public long totalList;

    @JsonProperty("total_pages")
    public long totalPages;
}
