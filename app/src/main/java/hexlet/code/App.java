package hexlet.code;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import hexlet.code.repository.BaseRepository;
import hexlet.code.model.Url;
import hexlet.code.repository.UrlRepository;
import hexlet.code.util.UrlParser;
import io.javalin.Javalin;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.stream.Collectors;

import gg.jte.ContentType;
import gg.jte.TemplateEngine;
import gg.jte.resolve.DirectoryCodeResolver;
import gg.jte.resolve.ResourceCodeResolver;
import io.javalin.http.staticfiles.Location;
import io.javalin.rendering.template.JavalinJte;
import io.javalin.http.Context;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static hexlet.code.util.UrlParser.normalizeUrl;

public class App {

    private static final Logger log = LoggerFactory.getLogger(App.class);

    private static final Path TEMPLATES_PATH = Path.of("src", "main", "resources", "templates");
    private static final Path STATIC_PATH = Path.of("src", "main", "resources", "static");
    private static final Path JTE_CLASSES_PATH = Path.of("jte-classes");

    private static String getMode() {
        return System.getenv().getOrDefault("APP_ENV", "production");
    }

    private static boolean isDevelopment() {
        return getMode().equals("development") && Files.isDirectory(TEMPLATES_PATH);
    }

    private static TemplateEngine createTemplateEngine() {
        if (isDevelopment()) {
            var codeResolver = new DirectoryCodeResolver(TEMPLATES_PATH);
            return TemplateEngine.create(codeResolver, JTE_CLASSES_PATH, ContentType.Html);
        }
        var classLoader = App.class.getClassLoader();
        var codeResolver = new ResourceCodeResolver("templates", classLoader);
        return TemplateEngine.create(codeResolver, ContentType.Html);
    }

    public static Javalin getApp() throws IOException, SQLException {

        var jdbcUrl = System.getenv("JDBC_DATABASE_URL");
        if (jdbcUrl == null || jdbcUrl.isBlank()) {
            jdbcUrl = "jdbc:h2:mem:project;DB_CLOSE_DELAY=-1;";
        }

        var hikariConfig = new HikariConfig();
        hikariConfig.setJdbcUrl(jdbcUrl);

        var dataSource = new HikariDataSource(hikariConfig);

        var sql = readResourceFile("schema.sql");
        log.info(sql);
        try (var connection = dataSource.getConnection();
             var statement = connection.createStatement()) {
            statement.execute(sql);
        }

        BaseRepository.dataSource = dataSource;

        return Javalin.create(config -> {
            config.bundledPlugins.enableDevLogging();
            config.fileRenderer(new JavalinJte(createTemplateEngine()));

            if (isDevelopment()) {
                config.staticFiles.add(STATIC_PATH.toString(), Location.EXTERNAL);
            } else {
                config.staticFiles.add("/static", Location.CLASSPATH);
            }

            var portEnv = System.getenv("PORT");
            if (portEnv != null && !portEnv.isEmpty()) {
                config.jetty.port = Integer.parseInt(portEnv);
            } else {
                config.jetty.port = 7070;
            }

            config.routes.get("/", ctx -> {
                ctx.render("index.jte", Map.of("flashMessage", takeFlash(ctx)));
            });

            config.routes.post("/urls", ctx -> {
                var input = ctx.formParam("url");
                String normalized;
                try {
                    normalized = normalizeUrl(input);
                } catch (Exception e) {
                    ctx.status(422);
                    ctx.render("index.jte", java.util.Map.of(
                            "flashMessage", "Некорректный URL",
                            "flashType", "error"
                    ));
                    return;
                }

                var repo = new UrlRepository();
                var existing = repo.findByName(normalized);
                if (existing.isPresent()) {
                    ctx.sessionAttribute("flash", "Страница уже существует");
                    ctx.redirect("/urls/" + existing.get().getId());
                    return;
                }

                var url = new Url(normalized);
                repo.save(url);
                ctx.sessionAttribute("flash", "Страница успешно добавлена");
                ctx.redirect("/urls/" + url.getId());
            });

            config.routes.get("/urls", ctx -> {
                var urls = new UrlRepository().findAll();
                ctx.render("urls/index.jte", Map.of(
                        "urls", urls,
                        "flashMessage", takeFlash(ctx)
                ));
            });

            config.routes.get("/urls/{id}", ctx -> {
                var id = ctx.pathParamAsClass("id", Long.class).get();
                var url = new UrlRepository().findById(id);
                if (url.isEmpty()) {
                    ctx.status(404).result("Not found");
                    return;
                }
                ctx.render("urls/show.jte", Map.of(
                        "url", url.get(),
                        "flashMessage", takeFlash(ctx)
                ));
            });
        });
    }

    private static String takeFlash(Context ctx) {
        String  flash = (String) ctx.sessionAttribute("flash");
        ctx.sessionAttribute("flash", null);
        return flash != null ? flash : "";
    }

    private static String readResourceFile(String fileName) throws IOException {

        var inputStream = App.class.getClassLoader().getResourceAsStream(fileName);
        if (inputStream == null) {
            throw new IOException("Resource not found: " + fileName);
        }
        try (BufferedReader reader =
                     new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            return reader.lines().collect(Collectors.joining("\n"));
        }
    }

    public static void main(String[] args) throws IOException, SQLException {

        getApp().start();
    }
}
