package de.htw.securedocs;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = "app.cors.allowed-origins=http://localhost:5173")
@ActiveProfiles("test")
class DocumentApiTests {
    private static final String FRONTEND = "http://localhost:5173";

    @Value("${local.server.port}")
    private int port;

    @Autowired
    private DocumentRepository repository;

    @BeforeEach
    void clearDatabase() {
        repository.deleteAll();
    }

    private HttpRequest.Builder request() {
        return HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/documents"));
    }

    private HttpResponse<String> send(HttpRequest request) throws Exception {
        try (var client = HttpClient.newHttpClient()) {
            return client.send(request, HttpResponse.BodyHandlers.ofString());
        }
    }

    private HttpResponse<String> post(String json) throws Exception {
        return send(request()
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(json))
            .build());
    }

    @Test
    void returnsEmptyListAsJson() throws Exception {
        var response = send(request().GET().build());
        assertEquals(200, response.statusCode());
        assertTrue(response.headers().firstValue("Content-Type").orElse("").startsWith("application/json"));
        assertEquals("[]", response.body());
    }

    @Test
    void postSavesDocumentInDatabase() throws Exception {
        var response = post("{\"filename\":\"vertrag.pdf\",\"description\":\"Mietvertrag\"}");
        assertEquals(201, response.statusCode());
        assertTrue(response.body().contains("\"id\""));
        assertTrue(response.body().contains("vertrag.pdf"));
        assertEquals(1, repository.count());

        var list = send(request().GET().build());
        assertTrue(list.body().contains("vertrag.pdf"));
        assertTrue(list.body().contains("Mietvertrag"));
    }

    @Test
    void rejectsBlankFilename() throws Exception {
        var response = post("{\"filename\":\"  \",\"description\":\"ohne Namen\"}");
        assertEquals(400, response.statusCode());
        assertEquals(0, repository.count());
    }

    @Test
    void allowsConfiguredFrontendOrigin() throws Exception {
        var response = send(request().header("Origin", FRONTEND).GET().build());
        assertEquals(200, response.statusCode());
        assertEquals(FRONTEND, response.headers().firstValue("Access-Control-Allow-Origin").orElse(""));
    }

    @Test
    void allowsPostPreflightFromFrontend() throws Exception {
        var response = send(request()
            .header("Origin", FRONTEND)
            .header("Access-Control-Request-Method", "POST")
            .header("Access-Control-Request-Headers", "content-type")
            .method("OPTIONS", HttpRequest.BodyPublishers.noBody())
            .build());
        assertEquals(200, response.statusCode());
        assertEquals(FRONTEND, response.headers().firstValue("Access-Control-Allow-Origin").orElse(""));
        assertTrue(response.headers().firstValue("Access-Control-Allow-Methods").orElse("").contains("POST"));
    }

    @Test
    void rejectsOtherBrowserOrigins() throws Exception {
        var response = send(request().header("Origin", "https://other.example").GET().build());
        assertEquals(403, response.statusCode());
        assertTrue(response.headers().firstValue("Access-Control-Allow-Origin").isEmpty());
    }
}
