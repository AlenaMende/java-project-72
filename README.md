# Page Analyzer (Java)

[![hexlet-check](https://github.com/AlenaMende/java-project-72/actions/workflows/hexlet-check.yml/badge.svg)](https://github.com/AlenaMende/java-project-72/actions)
[![Java CI](https://github.com/AlenaMende/java-project-72/actions/workflows/main.yml/badge.svg)](https://github.com/AlenaMende/java-project-72/actions/workflows/main.yml)
![Coverage](.github/badges/jacoco.svg)

**Page Analyzer** is a Java web application (Javalin) that checks websites for SEO fitness. It stores URLs in a database, performs HTTP requests to the page, and extracts key SEO metadata: `<title>`, `<h1>`, and `<meta name="description">`.


## Demo
Deployed on Render: 
```bash
https://java-project-72-gfmk.onrender.com
```

## Features
- Add URLs with normalization (only `protocol://host[:port]`)
- URL uniqueness check (re-adding does not create a duplicate)
- Run an SEO check on a website with a single button
- Extract `title`, `h1`, `description` from the HTML page (Jsoup)
- List all URLs with the date of the last check and response code
- URL detail page with check history (values truncated to 200 characters)
- Flash messages for success and errors
- PostgreSQL support (production) and H2 (local/tests)

## Technologies 

| Language | Java 21 |
| Web framework | Javalin 7 |
| Templating | JTE |
| DB (prod) | PostgreSQL |
| DB (dev/test) | H2 (in-memory) |
| Connection pool | HikariCP |
| HTTP client | Unirest |
| HTML parser | Jsoup |
| Styles | Tailwind CSS |
| Tests | JUnit 5, AssertJ, Javalin TestTools, MockWebServer |
| CI/CD | GitHub Actions, JaCoCo, Render |


### Requirements

- Java 21
- Node.js 20+ (for building Tailwind CSS)
- Make

### Install and Run


### Clone the repository
```bash
git clone https://github.com/AlenaMende/java-project-72.git
cd java-project-72/app
```

### Build styles and distribution
```bash
make build
```

### Start the application
```bash
make render-start
```
---

<details>
<summary>Автоматические тесты Хекслета</summary>

Тесты запускаются на каждый коммит. За запуск отвечает файл `.github/workflows/hexlet-check.yml` — не удаляйте и не переименовывайте ни его, ни репозиторий.

</details>

## О Хекслете

[Хекслет](https://ru.hexlet.io/) — школа программирования: авторские программы обучения с практикой, поддержкой наставников и реальными проектами, которые остаются в резюме. Этот репозиторий — один из таких проектов.
