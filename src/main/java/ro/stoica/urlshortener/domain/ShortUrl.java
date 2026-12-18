package ro.stoica.urlshortener.domain;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * "Caietul": o linie in tabel = un cod scurt -> un URL lung.
 */
@Entity
@Table(name = "short_url")
public class ShortUrl {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Codul scurt (base62). Il completam dupa ce primim id-ul din baza de date. */
    @Column(unique = true, length = 16)
    private String code;

    @Column(nullable = false, length = 2048)
    private String longUrl;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    @Column(nullable = false)
    private long clicks;

    protected ShortUrl() {
    }

    public ShortUrl(String longUrl) {
        this.longUrl = longUrl;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getLongUrl() { return longUrl; }
    public Instant getCreatedAt() { return createdAt; }
    public long getClicks() { return clicks; }
    public void incrementClicks() { this.clicks++; }
}
