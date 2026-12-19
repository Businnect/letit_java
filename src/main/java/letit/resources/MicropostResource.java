package letit.resources;

import letit.LetItClient;
import letit.LetItException;
import letit.schemas.CreatedWithPublicIdAndLink;
import letit.schemas.FilePayload;
import letit.schemas.MicropostVoteResponse;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.Request;
import okhttp3.RequestBody;

import java.util.HashMap;
import java.util.Map;

public class MicropostResource {
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private final LetItClient client;

    public MicropostResource(LetItClient client) {
        this.client = client;
    }

    public CreatedWithPublicIdAndLink create(CreateMicropostRequest input) {
        MultipartBody.Builder builder = new MultipartBody.Builder().setType(MultipartBody.FORM)
                .addFormDataPart("body", input.body)
                .addFormDataPart("post_type", input.postType.value())
                .addFormDataPart("allow_comments", String.valueOf(input.allowComments))
                .addFormDataPart("is_draft", String.valueOf(input.isDraft));

        if (input.title != null) {
            builder.addFormDataPart("title", input.title);
        }

        if (input.file != null) {
            builder.addFormDataPart("file", input.file.filename,
                    buildFileBody(input.file));
        }

        Request request = new Request.Builder()
                .url(client.getBaseUrl() + "/api/v1/client/micropost")
                .post(builder.build())
                .build();

        String payload = client.send(request);
        try {
            return client.getObjectMapper().readValue(payload, CreatedWithPublicIdAndLink.class);
        } catch (Exception exception) {
            throw new LetItException("failed to decode micropost response", exception);
        }
    }

    public void delete(String publicId) {
        Map<String, String> body = new HashMap<>();
        body.put("public_id", publicId);

        try {
            String json = client.getObjectMapper().writeValueAsString(body);
            Request request = new Request.Builder()
                    .url(client.getBaseUrl() + "/api/v1/client/micropost")
                    .delete(RequestBody.create(json, JSON))
                    .build();

            client.send(request);
        } catch (Exception exception) {
            throw new LetItException("failed to delete micropost", exception);
        }
    }

    public MicropostVoteResponse vote(String publicId) {
        Map<String, String> body = new HashMap<>();
        body.put("public_id", publicId);

        try {
            String json = client.getObjectMapper().writeValueAsString(body);
            Request request = new Request.Builder()
                    .url(client.getBaseUrl() + "/api/v1/client/micropost/vote")
                    .patch(RequestBody.create(json, JSON))
                    .build();

            String payload = client.send(request);
            return client.getObjectMapper().readValue(payload, MicropostVoteResponse.class);
        } catch (Exception exception) {
            throw new LetItException("failed to vote micropost", exception);
        }
    }

    private RequestBody buildFileBody(FilePayload filePayload) {
        MediaType mediaType = filePayload.mimeType != null
                ? MediaType.get(filePayload.mimeType)
                : MediaType.get("application/octet-stream");
        return RequestBody.create(filePayload.bytes, mediaType);
    }
}
