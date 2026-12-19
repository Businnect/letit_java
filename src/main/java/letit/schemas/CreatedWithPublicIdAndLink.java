package letit.schemas;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CreatedWithPublicIdAndLink {
    @JsonProperty("public_id")
    public String publicId;

    public String link;
}
