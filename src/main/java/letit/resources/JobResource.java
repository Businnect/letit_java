package letit.resources;

import letit.LetItClient;
import letit.LetItException;
import letit.schemas.FilePayload;
import letit.schemas.UserJobCreatedByUser;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.Request;
import okhttp3.RequestBody;

import java.util.HashMap;
import java.util.Map;

public class JobResource {
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private final LetItClient client;

    public JobResource(LetItClient client) {
        this.client = client;
    }

    public UserJobCreatedByUser createWithCompany(CreateJobWithCompanyRequest input) {
        MultipartBody.Builder builder = new MultipartBody.Builder().setType(MultipartBody.FORM)
                .addFormDataPart("company_name", input.companyName)
                .addFormDataPart("company_description", input.companyDescription)
                .addFormDataPart("company_website", input.companyWebsite)
                .addFormDataPart("job_title", input.jobTitle)
                .addFormDataPart("job_description", input.jobDescription)
                .addFormDataPart("job_how_to_apply", input.jobHowToApply)
                .addFormDataPart("job_pay_in_cryptocurrency", String.valueOf(input.jobPayInCryptocurrency))
                .addFormDataPart("job_location", input.jobLocation.value());

        if (input.companyLogo != null) {
            builder.addFormDataPart("company_logo", input.companyLogo.filename,
                    buildFileBody(input.companyLogo));
        }

        Request request = new Request.Builder()
                .url(client.getBaseUrl() + "/api/v1/client/job")
                .post(builder.build())
                .build();

        String payload = client.send(request);
        try {
            return client.getObjectMapper().readValue(payload, UserJobCreatedByUser.class);
        } catch (Exception exception) {
            throw new LetItException("failed to decode job response", exception);
        }
    }

    public void delete(String slug) {
        Map<String, String> body = new HashMap<>();
        body.put("slug", slug);

        try {
            String json = client.getObjectMapper().writeValueAsString(body);
            Request request = new Request.Builder()
                    .url(client.getBaseUrl() + "/api/v1/client/job")
                    .delete(RequestBody.create(json, JSON))
                    .build();

            client.send(request);
        } catch (Exception exception) {
            throw new LetItException("failed to delete job", exception);
        }
    }

    private RequestBody buildFileBody(FilePayload filePayload) {
        MediaType mediaType = filePayload.mimeType != null
                ? MediaType.get(filePayload.mimeType)
                : MediaType.get("application/octet-stream");
        return RequestBody.create(filePayload.bytes, mediaType);
    }
}
