package hexlet.code.util;

import hexlet.code.exception.InvalidUrlException;

import java.net.URI;
import java.net.URL;

public class UrlParser {

    private UrlParser() {
    }

    public static String normalizeUrl(String input) {
        if (input == null || input.isBlank()) {
            throw new InvalidUrlException("URL is empty");
        }
        try {
            URL url = new URI(input).toURL();
            String protocol = url.getProtocol();
            String host = url.getHost();
            int port = url.getPort();

            if (protocol == null || protocol.isBlank() || host == null || host.isBlank()) {
                throw new IllegalArgumentException("Invalid URL: " + input);
            }

            var result = protocol + "://" + host;
            if (port != -1) {
                result += ":" + port;
            }
            return result;
        } catch (Exception e) {
            throw new InvalidUrlException("Invalid URL: " + input, e);
        }
    }
}

