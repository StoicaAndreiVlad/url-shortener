# URL Shortener (Spring Boot + H2)

Varianta simplă a unui URL shortener: primești un link lung, întorci un cod scurt, iar cine intră pe codul scurt e redirecționat spre link-ul lung.

- **Java 25**, **Spring Boot 4.2**, **Spring Data JPA**
- **H2 în memorie** (datele se pierd la restart)
- Codul scurt = id-ul din baza de date encodat în **base62** (fără coliziuni)

## Ce îți trebuie

- JDK 25 (de ex. Eclipse Temurin de pe adoptium.net). Verifici cu `java -version`.
- Git. Maven NU e necesar, proiectul vine cu `mvnw` (Maven Wrapper).
- Opțional: IntelliJ IDEA Community.

## Pornire

```bash
git clone https://github.com/StoicaAndreiVlad/url-shortener.git
cd url-shortener
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

Aplicația pornește pe http://localhost:8080.

În IntelliJ: *File → Open* pe folder, apoi rulezi `UrlShortenerApplication`.

## API

| Metodă | URL | Ce face |
|---|---|---|
| `POST` | `/api/urls` | Creează un link scurt. Body: `{"longUrl": "https://..."}` → `201` |
| `GET` | `/{code}` | Redirect `302` către link-ul lung (și numără click-ul) |
| `GET` | `/api/urls/{code}` | Detalii despre link, inclusiv numărul de click-uri |

### Exemplu cu curl

```bash
curl -X POST http://localhost:8080/api/urls \
  -H "Content-Type: application/json" \
  -d '{"longUrl":"https://www.emag.ro/laptopuri/c"}'
# {"code":"100001","shortUrl":"http://localhost:8080/100001", ...}

curl -i http://localhost:8080/100001
# HTTP/1.1 302
# Location: https://www.emag.ro/laptopuri/c
```

Sau deschide direct `http://localhost:8080/100001` în browser.

## Consola H2

http://localhost:8080/h2-console, cu JDBC URL `jdbc:h2:mem:urlshortener`, user `sa`, fără parolă. Rulează `SELECT * FROM short_url;`.

## Teste

```bash
./mvnw test
```

## Structura

```
src/main/java/ro/stoica/urlshortener/
├── UrlShortenerApplication.java   # main
├── domain/ShortUrl.java           # entitatea (tabelul short_url)
├── domain/ShortUrlRepository.java # acces la DB (Spring Data JPA)
├── service/Base62.java            # id -> cod scurt
├── service/UrlService.java        # logica: shorten / resolve
└── web/UrlController.java         # endpoint-urile REST + redirect
```

## Pașii următori (varianta „de interviu”)

Postgres în loc de H2, Redis cache pe redirect, coduri non-predictibile (permutare a id-ului), expirare, rate limiting.
