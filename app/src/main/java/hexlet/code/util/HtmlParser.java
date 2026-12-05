package hexlet.code.util;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

public class HtmlParser {
    public static class ParsedPage {
        private String title;
        private String h1;
        private String description;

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
    }

    public static ParsedPage parse(String html) {
        Document doc = Jsoup.parse(html);
        var page = new ParsedPage();
        page.setTitle(doc.title());
        var h1 = doc.selectFirst("h1");
        page.setH1(h1 != null ? h1.text() : null);
        var metaDesc = doc.selectFirst("meta[name=description]");
        page.setDescription(metaDesc != null ? metaDesc.attr("content") : null);
        return page;
    }
}
