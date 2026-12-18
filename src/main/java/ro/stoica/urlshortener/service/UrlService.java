package ro.stoica.urlshortener.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.stoica.urlshortener.domain.ShortUrl;
import ro.stoica.urlshortener.domain.ShortUrlRepository;

import java.net.URI;
import java.util.Optional;

@Service
public class UrlService {

    /**
     * Pornim id-urile de la un offset mare ca sa avem coduri de minim 6 caractere
     * (62^5 = 916_132_832), nu "1", "2", "3"...
     */
    static final long CODE_OFFSET = 916_132_832L;

    private final ShortUrlRepository repository;

    public UrlService(ShortUrlRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ShortUrl shorten(String longUrl) {
        validate(longUrl);
        ShortUrl saved = repository.save(new ShortUrl(longUrl));
        saved.setCode(Base62.encode(saved.getId() + CODE_OFFSET));
        return saved;
    }

    /** Cauta codul si numara click-ul. */
    @Transactional
    public Optional<ShortUrl> resolve(String code) {
        Optional<ShortUrl> found = repository.findByCode(code);
        found.ifPresent(ShortUrl::incrementClicks);
        return found;
    }

    @Transactional(readOnly = true)
    public Optional<ShortUrl> find(String code) {
        return repository.findByCode(code);
    }

    private static void validate(String longUrl) {
        try {
            URI uri = URI.create(longUrl);
            String scheme = uri.getScheme();
            if (scheme == null
                    || !(scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))
                    || uri.getHost() == null) {
                throw new InvalidUrlException(longUrl);
            }
        } catch (IllegalArgumentException e) {
            throw new InvalidUrlException(longUrl);
        }
    }
}
