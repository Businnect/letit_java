package letit.schemas;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MicropostVoteResponse {
    @JsonProperty("user_voted")
    public boolean userVoted;
}
