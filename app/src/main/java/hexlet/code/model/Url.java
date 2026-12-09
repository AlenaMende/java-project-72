package hexlet.code.model;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

public class Url {

    private Long id;
    private String name;
    private Instant createdAt;

    public Url(String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDate getCreatedDate() {
        return createdAt == null ? null : createdAt.atZone(ZoneId.systemDefault()).toLocalDate();
    }
}

