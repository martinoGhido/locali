# 🍽 Locali

Web app per cercare ristoranti, bar e osterie per città e lasciare recensioni. Gli utenti registrati aggiungono locali e li recensiscono; i moderatori gestiscono i contenuti e gli altri utenti.

Applicazione full-stack con **Quarkus**: pagine renderizzate lato server con Qute, autenticazione con form e ruoli, API REST JSON e test automatici sui permessi.

![Elenco dei locali con voto medio e categorie](docs/home.jpg)

![Pagina di un locale con le recensioni](docs/dettaglio.jpg)

## Funzionalità

- **Ricerca per città**, senza distinzione tra maiuscole e minuscole ("milano" trova "Milano")
- **Scheda del locale** con foto, categorie, voto medio e recensioni
- **Registrazione e login** con password salvate come hash bcrypt
- **Aggiunta e modifica dei locali**: un locale lo modifica solo chi l'ha creato o un moderatore
- **Recensioni** con voto da 1 a 5 e commento facoltativo
- **Pannello moderatori**: elenco utenti e promozione a moderatore
- **Eliminazione delle recensioni**, riservata ai moderatori
- **API REST** JSON in sola lettura

## Ruoli e permessi

| Azione                          | Visitatore | Utente | Moderatore |
| ------------------------------- | :--------: | :----: | :--------: |
| Cercare e vedere i locali       |     ✅     |   ✅   |     ✅     |
| Aggiungere un locale            |            |   ✅   |     ✅     |
| Recensire un locale             |            |   ✅   |     ✅     |
| Modificare un locale            |            | solo i propri | tutti |
| Eliminare una recensione        |            |        |     ✅     |
| Promuovere un utente            |            |        |     ✅     |

## Sicurezza

- **L'identità arriva sempre dalla sessione.** L'utente corrente viene letto dal cookie di sessione cifrato (`SecurityIdentity`), mai da un parametro inviato dal browser.
- **Login con form di Quarkus** (`/j_security_check`). Utenti, hash delle password e ruoli vengono letti dall'entity `User` tramite Security JPA.
- **Permessi dichiarati sugli endpoint** con `@Authenticated` e `@RolesAllowed("MODERATOR")`. Il controllo "solo il creatore o un moderatore" sta nel service.
- **Protezione CSRF** su tutti i form: ogni POST richiede un token legato al cookie.
- **Validazione dell'input lato server**: lunghezze massime, formato dello username, password di almeno 8 caratteri, foto accettate solo come URL `http(s)`.
- **Le risposte d'errore** sono pagine 403/404 per il browser e JSON per `/api`.
- **Nessuna password nel repository**: in produzione la configurazione arriva da variabili d'ambiente.

## Tecnologie

- **Java 21**, **Quarkus 3**
- **Quarkus REST** + **Qute** (template type-safe con `@CheckedTemplate`)
- **Hibernate ORM con Panache** (pattern repository) e **PostgreSQL**
- **Security JPA**, form authentication, **REST CSRF**
- **JUnit 5** + **REST Assured** per i test di integrazione

## Architettura

```
src/main/java/it/ghidini/locali/
├── entity/        User, Venue, Review (JPA)
├── repository/    Query con Panache (ricerca, voto medio con una sola query)
├── service/       Logica e validazione; controllo "creatore o moderatore"
├── security/      CurrentUser: l'utente della richiesta, letto dalla sessione
├── web/           Pagine HTML (Qute), mapper degli errori, helper per i template
├── api/           API REST JSON con DTO (record) e mapper
├── exception/     Eccezioni di dominio → 400, 403, 404
└── DemoData.java  Dati di prova caricati in dev e test
```

Le richieste seguono il percorso **resource → service → repository**. Le resource non accedono mai direttamente al database. L'API espone DTO dedicati e mai le entity: per esempio, l'hash della password non può finire nel JSON.

## Avvio

Servono **Java 21+** e **Docker** acceso.

```bash
./mvnw quarkus:dev
```

L'app parte su http://localhost:8080. Con i **Dev Services**, Quarkus avvia da solo un container PostgreSQL e lo riempie con i dati di prova, senza bisogno di configurare nulla.

**Senza Docker** puoi usare un PostgreSQL già installato: copia `.env.example` in `.env` e inserisci i dati di connessione (il file `.env` è escluso da git).

### Account di prova

Disponibili in dev, tutti con password `password`:

| Username | Ruolo      |
| -------- | ---------- |
| `giulia` | Moderatore |
| `mario`  | Utente     |
| `luca`   | Utente     |

## Test

```bash
./mvnw test
```

21 test di integrazione (`@QuarkusTest` + REST Assured) controllano soprattutto i permessi:

- senza login non si può aggiungere un locale, e si viene rimandati al login;
- un utente non può modificare il locale di un altro, mentre il creatore e i moderatori sì;
- solo i moderatori eliminano recensioni e accedono al pannello;
- un form senza token CSRF viene rifiutato;
- ricerca, validazione, registrazione e risposte dell'API.

## API REST

| Metodo | Percorso                  | Descrizione                                         |
| ------ | ------------------------- | --------------------------------------------------- |
| GET    | `/api/venues`             | Tutti i locali, con voto medio e numero recensioni  |
| GET    | `/api/venues?city=milano` | Locali di una città                                 |
| GET    | `/api/venues/{id}`        | Un locale con foto e recensioni                     |

Esempio di risposta di `GET /api/venues?city=torino`:

```json
[
  {
    "id": 3,
    "name": "Caffè Lumière",
    "address": "Piazza Castello 3",
    "city": "Torino",
    "categories": ["caffetteria", "colazione"],
    "averageRating": 5.0,
    "reviewCount": 1
  }
]
```

## Produzione

In produzione lo schema del database viene aggiornato senza cancellare i dati e i dati di prova non vengono caricati. La configurazione arriva da variabili d'ambiente:

| Variabile     | Esempio                                     |
| ------------- | ------------------------------------------- |
| `DB_URL`      | `jdbc:postgresql://db.example.com:5432/locali` |
| `DB_USER`     | `locali`                                    |
| `DB_PASSWORD` | —                                           |
| `SESSION_KEY` | stringa casuale di almeno 16 caratteri      |

```bash
./mvnw package
java -jar target/quarkus-app/quarkus-run.jar
```

In `src/main/docker/` ci sono i Dockerfile generati da Quarkus per costruire l'immagine.
