package hexlet.code;

import hexlet.code.repository.BaseRepository;
import hexlet.code.repository.UrlRepository;
import hexlet.code.repository.UrlCheckRepository;
import hexlet.code.util.UrlParser;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import io.javalin.Javalin;
import io.javalin.http.HttpStatus;
import io.javalin.testtools.JavalinTest;
import io.javalin.testtools.TestConfig;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.http.HttpClient;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;

public class AppTest {
    private static final TestConfig FOLLOW_REDIRECTS =
            new TestConfig(true, true,
                    HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build());

    private Javalin app;

    private static MockWebServer mockServer;

    @BeforeAll
    static void startMockServer() throws IOException {
        mockServer = new MockWebServer();
        mockServer.start();
    }

    @AfterAll
    static void stopMockServer() throws IOException {
        mockServer.shutdown();
    }

    @BeforeEach
    void setUp() throws IOException, SQLException {
        app = App.getApp();
        try (var conn = BaseRepository.dataSource.getConnection();
             var stmt = conn.createStatement()) {
            stmt.execute("SET REFERENTIAL_INTEGRITY FALSE");
            stmt.execute("TRUNCATE TABLE url_checks RESTART IDENTITY");
            stmt.execute("TRUNCATE TABLE urls RESTART IDENTITY");
            stmt.execute("SET REFERENTIAL_INTEGRITY TRUE");
        }
    }

    @AfterEach
    void tearDown() {
        if (BaseRepository.dataSource != null) {
            BaseRepository.dataSource.close();
        }
    }

    @Test
    void testRootPage() {
        JavalinTest.test(app, (server, client) -> {
            var response = client.get("/");
            assertThat(response.code()).isEqualTo(HttpStatus.OK.getCode());
            assertThat(response.body().string()).contains("Анализатор страниц");
        });
    }

    @Test
    void testUrlsListEmpty() {
        JavalinTest.test(app, (server, client) -> {
            var response = client.get("/urls");
            assertThat(response.code()).isEqualTo(HttpStatus.OK.getCode());
            assertThat(response.body().string()).contains("data-test=\"urls\"");
        });
    }

    @Test
    void testAddUrlRedirects() {
        JavalinTest.test(app, (server, client) -> {
            var response = client.post("/urls", "url=https://example.com");
            assertThat(response.code()).isEqualTo(HttpStatus.FOUND.getCode()); // 302
        });
    }

    @Test
    void testAddUrlAndOpenPage() {
        JavalinTest.test(app, FOLLOW_REDIRECTS, (server, client) -> {
            var response = client.post("/urls", "url=https://example.com");
            assertThat(response.code()).isEqualTo(HttpStatus.OK.getCode());
            assertThat(response.body().string()).contains("https://example.com");
            assertThat(response.body().string()).contains("data-test=\"url\"");
        });
    }

    @Test
    void testAddUrlSavesToDatabase() throws SQLException {
        JavalinTest.test(app, (server, client) -> {
            client.post("/urls", "url=https://example.com/path");
            var repo = new UrlRepository();
            var url = repo.findByName("https://example.com");
            assertThat(url).isPresent();
            assertThat(url.get().getId()).isNotNull();
        });
    }

    @Test
    void testDuplicateUrlNotCreated() throws SQLException {
        JavalinTest.test(app, (server, client) -> {
            client.post("/urls", "url=https://example.com");
            client.post("/urls", "url=https://example.com");
            var repo = new UrlRepository();
            assertThat(repo.findAll()).hasSize(1);
        });
    }

    @Test
    void testInvalidUrlReturns422() {
        JavalinTest.test(app, (server, client) -> {
            var response = client.post("/urls", "url=invalid");
            assertThat(response.code()).isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT.getCode());
            assertThat(response.body().string()).contains("Некорректный URL");
        });
    }

    @Test
    void testUrlNotFound() {
        JavalinTest.test(app, (server, client) -> {
            var response = client.get("/urls/999999");
            assertThat(response.code()).isEqualTo(HttpStatus.NOT_FOUND.getCode());
        });
    }

    @Test
    void testCheckSuccess() throws Exception {
        var html = "<html><head><title>Test Title</title>" +
                "<meta name='description' content='Test Desc'></head>" +
                "<body><h1>Test H1</h1></body></html>";
        mockServer.enqueue(new MockResponse().setResponseCode(200).setBody(html));

        var mockUrl = mockServer.url("/").toString();

        JavalinTest.test(app, (server, client) -> {
            client.post("/urls", "url=" + mockUrl);
            var normalized = UrlParser.normalizeUrl(mockUrl);
            var url = new UrlRepository().findByName(normalized).orElseThrow();

            var response = client.post("/urls/" + url.getId() + "/checks");
            assertThat(response.code()).isEqualTo(302);

            var checks = new UrlCheckRepository().findByUrlId(url.getId());
            assertThat(checks).hasSize(1);
            assertThat(checks.get(0).getStatusCode()).isEqualTo(200);
            assertThat(checks.get(0).getTitle()).isEqualTo("Test Title");
            assertThat(checks.get(0).getH1()).isEqualTo("Test H1");
            assertThat(checks.get(0).getDescription()).isEqualTo("Test Desc");
        });
    }

    @Test
    void testCheckError4xx() throws Exception {
        mockServer.enqueue(new MockResponse().setResponseCode(404));
        var mockUrl = mockServer.url("/").toString();

        JavalinTest.test(app, (server, client) -> {
            client.post("/urls", "url=" + mockUrl);
            var normalized = UrlParser.normalizeUrl(mockUrl);
            var url = new UrlRepository().findByName(normalized).orElseThrow();

            var response = client.post("/urls/" + url.getId() + "/checks");
            assertThat(response.code()).isEqualTo(302);

            var checks = new UrlCheckRepository().findByUrlId(url.getId());
            assertThat(checks).isEmpty();
        });
    }
}

