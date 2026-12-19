package letit.resources;

import letit.schemas.FilePayload;
import letit.schemas.PostType;

public class CreateMicropostRequest {
    public String body;
    public String title;
    public PostType postType = PostType.TEXT;
    public boolean allowComments = true;
    public boolean isDraft = false;
    public FilePayload file;

    public CreateMicropostRequest(String body) {
        this.body = body;
    }
}
