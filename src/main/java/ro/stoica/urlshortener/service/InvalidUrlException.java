package ro.stoica.urlshortener.service;

public class InvalidUrlException extends RuntimeException {

    public InvalidUrlException(String url) {
        super("URL invalid (trebuie sa inceapa cu http:// sau https://): " + url);
    }
}
