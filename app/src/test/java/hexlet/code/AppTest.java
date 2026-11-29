package hexlet.code;

import hexlet.code.repository.BaseRepository;
import hexlet.code.repository.UrlRepository;
import io.javalin.Javalin;
import io.javalin.http.HttpStatus;
import io.javalin.testtools.JavalinTest;
import io.javalin.testtools.TestConfig;
import org.junit.jupiter.api.BeforeAll;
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

    @BeforeEach
    void setUp() throws IOException, SQLException {
        app = App.getApp();
        try (var conn = BaseRepository.dataSource.getConnection();
             var stmt = conn.createStatement()) {
            stmt.execute("TRUNCATE TABLE urls RESTART IDENTITY");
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
}

