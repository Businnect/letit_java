package letit;

import static org.junit.jupiter.api.Assertions.*;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import letit.resources.CreateJobWithCompanyRequest;
import letit.resources.CreateMicropostRequest;
import letit.resources.ListAdminBlogRequest;
import letit.schemas.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

class LetItTest {
    static final String ROW = "{\"title\":\"T\",\"slug\":\"t\",\"body\":\"B\",\"category\":\"GUIDE\",\"summary\":\"\",\"cover\":null,\"is_featured\":false,\"is_unlisted\":false,\"language\":\"en\",\"updated_at\":null,\"author\":null,\"published_at\":\"2026-12-01T00:00:00\"}";

    private HttpServer server;
    private String line;
    private String token;
    private String body;

    /** A local server that answers every call with a fixed status and body and records the last request. */
    private LetItClient mock(int status, String answer) throws Exception {
        stop();
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            token = exchange.getRequestHeaders().getFirst("USER-API-TOKEN");
            line = exchange.getRequestMethod() + " " + exchange.getRequestURI();
            byte[] out = answer.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, status == 204 ? -1 : out.length);
            if (status != 204) exchange.getResponseBody().write(out);
            exchange.close();
        });
        server.start();
        return new LetItClient("http://127.0.0.1:" + server.getAddress().getPort() + "/", "test-token");
    }

    @AfterEach
    void stop() { if (server != null) server.stop(0); }

    /** OkHttp writes a Content-Length line for each part, so only the name and the value are compared. */
    private void assertField(String name, String value) {
        int start = body.indexOf("name=\"" + name + "\"");
        assertTrue(start >= 0, () -> name + " missing in " + body);
        assertTrue(body.substring(body.indexOf("\r\n\r\n", start) + 4).startsWith(value + "\r\n"), () -> name + " differs in " + body);
    }

    private static FilePayload logo() { return new FilePayload("a.png", "abc".getBytes(StandardCharsets.UTF_8), "image/png"); }

    @Test
    void micropostCreateSendsAForm() throws Exception {
        CreateMicropostRequest request = new CreateMicropostRequest("First post");
        request.title = "Hello";
        assertEquals("p1", mock(201, "{\"public_id\":\"p1\",\"link\":\"/post/p1\"}").micropost.create(request).publicId);
        assertEquals("POST /api/v1/client/micropost", line);
        assertEquals("test-token", token);
        assertField("title", "Hello");
        assertField("post_type", "TEXT");
        assertField("allow_comments", "true");
        assertField("is_draft", "false");
    }

    @Test
    void micropostCreateSendsAFile() throws Exception {
        CreateMicropostRequest request = new CreateMicropostRequest("Nice");
        request.postType = PostType.MEDIA;
        request.file = logo();
        mock(201, "{\"public_id\":\"p1\",\"link\":\"/post/p1\"}").micropost.create(request);
        assertTrue(body.contains("name=\"file\"; filename=\"a.png\"\r\nContent-Type: image/png"));
        assertField("file", "abc");
    }

    @Test
    void micropostDeleteAndVoteNameThePostInTheBody() throws Exception {
        mock(204, "").micropost.delete("p1");
        assertEquals("DELETE /api/v1/client/micropost", line);
        assertEquals("{\"public_id\":\"p1\"}", body);
        assertTrue(mock(200, "{\"user_voted\":true}").micropost.vote("p1").userVoted);
        assertEquals("PATCH /api/v1/client/micropost/vote", line);
        assertEquals("{\"public_id\":\"p1\"}", body);
    }

    @Test
    void jobCreateAndDelete() throws Exception {
        CreateJobWithCompanyRequest request = new CreateJobWithCompanyRequest("Acme", "Tools", "https://acme.example", "Dev", "Code", "By mail");
        request.companyLogo = logo();
        request.jobLocation = JobLocation.HYBRID;
        assertEquals("dev-acme", mock(201, "{\"slug\":\"dev-acme\"}").job.createWithCompany(request).slug);
        assertEquals("POST /api/v1/client/job", line);
        assertField("company_name", "Acme");
        assertField("job_location", "HYBRID");
        assertField("company_logo", "abc");
        mock(204, "").job.delete("dev-acme");
        assertEquals("DELETE /api/v1/client/job", line);
        assertEquals("{\"slug\":\"dev-acme\"}", body);
    }

    @Test
    void jobValuesAreTheOnesTheServerReads() {
        assertEquals("FULLTIME", JobType.FULL_TIME.value());
        assertEquals("PARTTIME", JobType.PART_TIME.value());
        assertEquals("CUSTOMERSUPPORT", JobCategory.CUSTOMER_SUPPORT.value());
        assertEquals("HUMANRESOURCE", JobCategory.HUMAN_RESOURCE.value());
        assertEquals("ELSE", JobCategory.OTHERS.value());
        assertEquals("NOEXPERIENCEREQUIRED", JobExperienceLevel.NO_EXPERIENCE_REQUIRED.value());
        assertEquals("PENDING_REVIEW", JobStatus.PENDING_REVIEW.value());
    }

    @Test
    void blogListAndGetAcceptFieldsTheSdkDoesNotKnow() throws Exception {
        ListAdminBlogRequest request = new ListAdminBlogRequest();
        request.category = "GUIDE";
        request.limit = 5;
        PublicAdminBlogListResponse page = mock(200, "{\"list\":[" + ROW + "],\"total_list\":1,\"total_pages\":1}").blog.list(request);
        assertEquals("T", page.list.get(0).title);
        assertNull(page.list.get(0).cover);
        assertEquals("GET /api/v1/client/admin/blog/list?category=GUIDE&limit=5", line);
        assertEquals("t", mock(200, ROW).blog.get("t").slug);
        assertEquals("GET /api/v1/client/admin/blog?slug=t", line);
        assertNull(mock(200, "null").blog.get("none"));
    }

    @Test
    void anErrorCarriesTheMessageOfTheApi() throws Exception {
        LetItClient client = mock(401, "{\"detail\":\"USER-API-TOKEN is not valid\"}");
        LetItException error = assertThrows(LetItException.class, () -> client.blog.get("t"));
        assertEquals("api error: USER-API-TOKEN is not valid", error.getMessage());
    }

    @Test
    void liveSmokeReadOnly() {
        String live = System.getenv("LETIT_TEST_TOKEN");
        Assumptions.assumeTrue(live != null && !live.isBlank(), "LETIT_TEST_TOKEN not set");
        assertTrue(new LetItClient("https://api.letit.com", live).blog.list(null).totalList >= 0);
    }
}
