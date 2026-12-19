# LetIt Java SDK

A professional Java client for the LetIt API, featuring high-performance support for **Microposts**, **Job**, and **Admin Blog** management.

## API Documentation

For detailed information on the underlying REST API, endpoints, and authentication schemas, please visit the official documentation:

- **API Reference**: https://api.letit.com/docs/client/

## Features

- **Job Management**: Full support for creating job postings with company logos, descriptions, and metadata.
- **Micropost System**: Create text posts or file-based updates with attachment support.
- **Micropost Votes**: Toggle user vote state for a micropost.
- **Admin Blog API**: List public admin articles with filters and fetch article details by slug.
- **HTTP Client Support**: Built on `OkHttp` with centralized authentication and API error handling.

## Installation

Build it once with Maven:

```bash
git clone https://github.com/Businnect/letit_java.git
cd letit_java && mvn install
```

Then add it to your `pom.xml`:

```xml
<dependency>
  <groupId>com.businnect</groupId>
  <artifactId>letit_java</artifactId>
  <version>0.0.1</version>
</dependency>
```

## Quick Start

### Initialize the Client

The client can be initialized with an explicit API key and base URL.

```java
import letit.LetItClient;

public class Main {
    public static void main(String[] args) {
        LetItClient client = new LetItClient("https://api.letit.com", "your-api-token");
    }
}
```

### Create a Job with a Company Logo

The SDK handles multipart form construction and file uploads automatically.

```java
import letit.LetItClient;
import letit.resources.CreateJobWithCompanyRequest;
import letit.schemas.FilePayload;
import letit.schemas.JobLocation;

import java.nio.file.Files;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) throws Exception {
        LetItClient client = new LetItClient("https://api.letit.com", "your-api-token");

        CreateJobWithCompanyRequest request = new CreateJobWithCompanyRequest(
                "Acme Corp",
                "Building next-gen developer tools.",
                "https://acme.example",
                "Senior Java Developer",
                "Building production SDKs and integrations.",
                "https://acme.example/careers"
        );
        request.jobLocation = JobLocation.REMOTE;
        request.companyLogo = new FilePayload(
                "logo.png",
                Files.readAllBytes(Path.of("logo.png")),
                "image/png"
        );

        var response = client.job.createWithCompany(request);
        System.out.println("Job created successfully: " + response.slug);
    }
}
```

### Create a Micropost

Create a post with a title and a body.

```java
import letit.LetItClient;
import letit.resources.CreateMicropostRequest;
import letit.schemas.PostType;

public class Main {
    public static void main(String[] args) {
        LetItClient client = new LetItClient("https://api.letit.com", "your-api-token");

        CreateMicropostRequest request = new CreateMicropostRequest("The Java SDK is now live!");
        request.title = "New Update";
        request.postType = PostType.TEXT;

        var response = client.micropost.create(request);
        System.out.println("Post created with ID: " + response.publicId);
    }
}
```

### Vote a Micropost

Toggle the vote state for the authenticated user on a micropost.

```java
import letit.LetItClient;

public class Main {
    public static void main(String[] args) {
        LetItClient client = new LetItClient("https://api.letit.com", "your-api-token");

        var voteResponse = client.micropost.vote("micropost-public-id");
        System.out.println("User voted: " + voteResponse.userVoted);
    }
}
```

### List Admin Blog Articles

Retrieve public admin blog articles with optional filtering and pagination.

```java
import letit.LetItClient;
import letit.resources.ListAdminBlogRequest;

public class Main {
    public static void main(String[] args) {
        LetItClient client = new LetItClient("https://api.letit.com", "your-api-token");

        ListAdminBlogRequest request = new ListAdminBlogRequest();
        request.title = "release";
        request.skip = 0;
        request.limit = 10;

        var response = client.blog.list(request);
        System.out.println("Total pages: " + response.totalPages);
        for (var blog : response.list) {
            System.out.println(blog.slug + " -> " + blog.title);
        }
    }
}
```

### Get Admin Blog by Slug

Fetch one public admin article by slug.

```java
import letit.LetItClient;

public class Main {
    public static void main(String[] args) {
        LetItClient client = new LetItClient("https://api.letit.com", "your-api-token");

        var blog = client.blog.get("example-slug");
        if (blog == null) {
            System.out.println("Blog not found");
            return;
        }

        System.out.println(blog.title);
    }
}
```

## What the Server Needs

- A post needs a title.
- A job needs a company logo, sent as an image. Without one the server answers `Missing required field: company_logo`.
- Create an API token in [your developer settings](https://letit.com/settings/developer).

## Tests

```bash
mvn test
```

The tests use a local mock and send nothing to LetIt. Set `LETIT_TEST_TOKEN` to also run one live test, which only reads the list of published articles.

## License

MIT
