package letit.resources;

import letit.LetItClient;
import letit.LetItException;
import letit.schemas.PublicAdminBlog;
import letit.schemas.PublicAdminBlogListResponse;
import okhttp3.HttpUrl;
import okhttp3.Request;

public class BlogResource {
    private final LetItClient client;

    public BlogResource(LetItClient client) {
        this.client = client;
    }

    public PublicAdminBlogListResponse list(ListAdminBlogRequest input) {
        HttpUrl url = buildListUrl(input);

        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();

        String payload = client.send(request);
        try {
            return client.getObjectMapper().readValue(payload, PublicAdminBlogListResponse.class);
        } catch (Exception exception) {
            throw new LetItException("failed to decode blog list response", exception);
        }
    }

    public PublicAdminBlog get(String slug) {
        if (slug == null || slug.isBlank()) {
            throw new LetItException("slug is required");
        }

        HttpUrl base = HttpUrl.parse(client.getBaseUrl() + "/api/v1/client/admin/blog");
        if (base == null) {
            throw new LetItException("failed to build blog url");
        }

        HttpUrl url = base.newBuilder()
                .addQueryParameter("slug", slug)
                .build();

        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();

        String payload = client.send(request);
        if (payload == null || payload.isBlank() || "null".equals(payload.trim())) {
            return null;
        }

        try {
            return client.getObjectMapper().readValue(payload, PublicAdminBlog.class);
        } catch (Exception exception) {
            throw new LetItException("failed to decode blog response", exception);
        }
    }

    private HttpUrl buildListUrl(ListAdminBlogRequest input) {
        HttpUrl base = HttpUrl.parse(client.getBaseUrl() + "/api/v1/client/admin/blog/list");
        if (base == null) {
            throw new LetItException("failed to build blog list url");
        }

        HttpUrl.Builder builder = base.newBuilder();

        if (input != null) {
            if (input.title != null) {
                builder.addQueryParameter("title", input.title);
            }
            if (input.category != null) {
                builder.addQueryParameter("category", input.category);
            }
            if (input.skip != null) {
                builder.addQueryParameter("skip", String.valueOf(input.skip));
            }
            if (input.limit != null) {
                builder.addQueryParameter("limit", String.valueOf(input.limit));
            }
        }

        return builder.build();
    }
}
