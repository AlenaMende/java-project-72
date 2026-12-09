package hexlet.code.model;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

public class UrlCheck {

    private Long id;
    private Integer statusCode;
    private String title;
    private String h1;
    private String description;
    private Long urlId;
    private Instant createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(Integer statusCode) {
        this.statusCode = statusCode;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getH1() {
        return h1;
    }

    public void setH1(String h1) {
        this.h1 = h1;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getUrlId() {
        return urlId;
    }

    public void setUrlId(Long urlId) {
        this.urlId = urlId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public String getTruncatedH1() {
        return truncate(h1);
    }
    public String getTruncatedTitle() {
        return truncate(title);
    }
    public String getTruncatedDescription() {
        return truncate(description);
    }

    private static String truncate(String value) {
        if (value == null) return "";
        if (value.length() <= 200) return value;
        return value.substring(0, 200) + "...";
    }

    public LocalDate getCreatedDate() {
        return createdAt == null ? null : createdAt.atZone(ZoneId.systemDefault()).toLocalDate();
    }
}
