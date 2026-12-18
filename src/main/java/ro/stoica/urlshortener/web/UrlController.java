package ro.stoica.urlshortener.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import ro.stoica.urlshortener.domain.ShortUrl;
import ro.stoica.urlshortener.service.InvalidUrlException;
import ro.stoica.urlshortener.service.UrlService;

import java.net.URI;
import java.time.Instant;

@RestController
public class UrlController {

    public record ShortenRequest(@NotBlank @Size(max = 2048) String longUrl) {
    }

    public record ShortenResponse(String code, String shortUrl, String longUrl, Instant createdAt, long clicks) {
    }

    private final UrlService service;

    public UrlController(UrlService service) {
        this.service = service;
    }

    /** POST /api/urls  {"longUrl": "https://..."}  ->  201 + codul scurt */
    @PostMapping("/api/urls")
    public ResponseEntity<ShortenResponse> shorten(@Valid @RequestBody ShortenRequest request) {
        ShortUrl saved = service.shorten(request.longUrl());
        ShortenResponse body = toResponse(saved);
        return ResponseEntity.created(URI.create(body.shortUrl())).body(body);
    }

    /** GET /api/urls/{code} -> detalii (inclusiv numarul de click-uri), fara redirect */
    @GetMapping("/api/urls/{code}")
    public ResponseEntity<ShortenResponse> info(@PathVariable String code) {
        return service.find(code)
                .map(u -> ResponseEntity.ok(toResponse(u)))
                .orElse(ResponseEntity.notFound().build());
    }

    /** GET /{code} -> 302 catre URL-ul lung ("portarul") */
    @GetMapping("/{code:[0-9a-zA-Z]+}")
    public ResponseEntity<Void> redirect(@PathVariable String code) {
        return service.resolve(code)
                .map(u -> ResponseEntity.status(HttpStatus.FOUND)
                        .location(URI.create(u.getLongUrl()))
                        .<Void>build())
                .orElse(ResponseEntity.notFound().build());
    }

    @ExceptionHandler(InvalidUrlException.class)
    public ProblemDetail handleInvalidUrl(InvalidUrlException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    private static ShortenResponse toResponse(ShortUrl u) {
        String shortUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/{code}").buildAndExpand(u.getCode()).toUriString();
        return new ShortenResponse(u.getCode(), shortUrl, u.getLongUrl(), u.getCreatedAt(), u.getClicks());
    }
}
