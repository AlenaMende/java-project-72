package hexlet.code.controller;

import hexlet.code.model.Url;
import hexlet.code.model.UrlCheck;
import hexlet.code.repository.UrlCheckRepository;
import hexlet.code.repository.UrlRepository;
import hexlet.code.util.HtmlParser;
import hexlet.code.util.UrlParser;
import hexlet.code.exception.InvalidUrlException;
import io.javalin.http.Context;
import io.javalin.http.NotFoundResponse;
import kong.unirest.Unirest;
import lombok.extern.slf4j.Slf4j;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;


@Slf4j
public class UrlController {
    private static final UrlRepository URL_REPO = new UrlRepository();
    private static final UrlCheckRepository CHECK_REPO = new UrlCheckRepository();

    public static void index(Context ctx) {
        ctx.render("index.jte", Map.of("flashMessage", takeFlash(ctx)));
    }

    public static void list(Context ctx) throws SQLException {
        var urls = URL_REPO.findAll();
        var latestChecks = new HashMap<Long, UrlCheck>();
        for (var url : urls) {
            CHECK_REPO.findLatestByUrlId(url.getId())
                    .ifPresent(check -> latestChecks.put(url.getId(), check));
        }
        ctx.render("urls/index.jte", Map.of(
                "urls", urls,
                "latestChecks", latestChecks,
                "flashMessage", takeFlash(ctx)
        ));
    }

    public static void show(Context ctx) throws SQLException {
        var id = ctx.pathParamAsClass("id", Long.class).get();
        var url = URL_REPO.findById(id)
                .orElseThrow(() -> new NotFoundResponse("URL not found: " + id));
        var checks = CHECK_REPO.findByUrlId(id);
        ctx.render("urls/show.jte", Map.of(
                "url", url,
                "checks", checks,
                "flashMessage", takeFlash(ctx)
        ));
    }

    public static void create(Context ctx) throws SQLException {
        var input = ctx.formParam("url");
        String normalized;
        try {
            normalized = UrlParser.normalizeUrl(input);
        } catch (InvalidUrlException e) {
            ctx.status(422);
            ctx.render("index.jte", Map.of(
                    "flashMessage", "Некорректный URL",
                    "flashType", "error"
            ));
            return;
        }

        var existing = URL_REPO.findByName(normalized);
        if (existing.isPresent()) {
            ctx.sessionAttribute("flash", "Страница уже существует");
            ctx.redirect("/urls/" + existing.get().getId());
            return;
        }

        var url = new Url(normalized);
        URL_REPO.save(url);
        ctx.sessionAttribute("flash", "Страница успешно добавлена");
        ctx.redirect("/urls/" + url.getId());
    }

    public static void check(Context ctx) throws SQLException {
        var urlId = ctx.pathParamAsClass("id", Long.class).get();
        var url = URL_REPO.findById(urlId)
                .orElseThrow(() -> new NotFoundResponse("URL not found: " + urlId));

        try {
            var response = Unirest.get(url.getName()).asString();
            var statusCode = response.getStatus();
            if (statusCode >= 400) {
                ctx.sessionAttribute("flash", "Произошла ошибка при проверке");
                ctx.redirect("/urls/" + urlId);
                return;
            }
            var parsed = HtmlParser.parse(response.getBody());
            var check = new UrlCheck();
            check.setUrlId(urlId);
            check.setStatusCode(statusCode);
            check.setTitle(parsed.getTitle());
            check.setH1(parsed.getH1());
            check.setDescription(parsed.getDescription());
            CHECK_REPO.save(check);
            ctx.sessionAttribute("flash", "Страница успешно проверена");
            ctx.redirect("/urls/" + urlId);
        } catch (Exception e) {
            log.error("Check failed for url {}", urlId, e);
            ctx.sessionAttribute("flash", "Произошла ошибка при проверке");
            ctx.redirect("/urls/" + urlId);
        }
    }

    private static String takeFlash(Context ctx) {
        var flash = (String) ctx.sessionAttribute("flash");
        ctx.sessionAttribute("flash", null);
        return flash != null ? flash : "";
    }
}
