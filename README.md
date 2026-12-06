# E-Bank — Event Sourcing & CQRS avec Axon Framework

Microservice **`ebank-command-service`** (partie écriture / *command side*) d'une application bancaire construite selon les patterns **CQRS** et **Event Sourcing**, avec **Spring Boot 4** et **Axon Framework 4.13**.

## Stack technique

| Élément | Version / choix |
|---|---|
| Java | 21 |
| Spring Boot | 4.2.0 |
| Spring Cloud | 2026.0.0 |
| Axon Framework | 4.13.2 (`axon-spring-boot-starter`) |
| Event Store | JPA sur base **H2** en mémoire (sans Axon Server) |
| Documentation API | SpringDoc OpenAPI (Swagger UI) |
| Port | `8077` |

## Lancer le projet

```bash
cd ebank-command-service
mvn clean install
mvn spring-boot:run
```

Puis ouvrir :

- Swagger UI : http://localhost:8077/swagger-ui.html
- Console H2 : http://localhost:8077/h2-console

![Swagger UI](images/01-swagger-ui.png)

---

## Étape 11 : Vérifier le résultat

### 1. Créer un compte : `POST /commandes/accounts/create`

On envoie un solde initial et une devise. Le contrôleur crée une `CreateAccountCommand` et l'envoie sur le `CommandGateway`. L'agrégat `AccountAggregate` la traite et émet un `AccountCreatedEvent`. La réponse contient **l'identifiant du compte** créé.

```json
{
  "initialBalance": 5000,
  "currency": "MAD"
}
```

![Requête de création de compte](images/02-create-account-request.png)

Réponse **200** avec l'id du compte :

![Réponse : id du compte](images/03-create-account-response.png)

### 2. Vérifier l'Event Store dans la console H2 (`/h2-console`)

Sans Axon Server, Axon stocke les événements en base via JPA. Il crée automatiquement ses tables : `DOMAIN_EVENT_ENTRY`, `SNAPSHOT_EVENT_ENTRY`, `TOKEN_ENTRY`, `SAGA_ENTRY`, `ASSOCIATION_VALUE_ENTRY`, `DEAD_LETTER_ENTRY`.

![Tables Axon dans H2](images/04-h2-tables.png)

La table **`DOMAIN_EVENT_ENTRY`** contient les événements, avec notamment `event_identifier`, `aggregate_identifier`, `sequence_number`, `payload_type` et `payload`. L'événement de création du compte y est bien enregistré :

```sql
SELECT * FROM DOMAIN_EVENT_ENTRY;
```

![Contenu de DOMAIN_EVENT_ENTRY](images/05-h2-domain-event-entry.png)

### 3. Consulter les événements d'un agrégat : `GET /eventstore/{accountId}`

Cet endpoint lit l'Event Store et renvoie **tous les événements** de l'agrégat, dans l'ordre (`sequenceNumber`). On y retrouve le `payload` de l'`AccountCreatedEvent` (id, solde, devise, statut `CREATED`) et ses métadonnées (`traceId`, `correlationId`).

![Événements de l'agrégat](images/06-eventstore-get.png)

### 4. Tester le cas d'erreur : solde négatif

La règle métier vérifiée dans le `@CommandHandler` de l'agrégat interdit un solde initial négatif.

```json
{
  "initialBalance": -5000,
  "currency": "MAD"
}
```

On obtient bien un code **500** avec le message `initial balance cannot be negative`. Aucun événement n'est enregistré.

![Réponse 500 : solde négatif](images/07-negative-balance-request.png)



---

## Rappel : l'événement est une classe partagée

Un événement comme `AccountCreatedEvent` est **partagé entre la partie écriture (command) et la partie lecture (query)** :

- la partie **command** le produit (`AggregateLifecycle.apply(...)`) et l'enregistre dans l'Event Store ;
- la partie **query** le consomme (`@EventHandler`) pour mettre à jour ses projections (base de lecture).

Axon identifie un événement par son **nom de classe complet** (`payloadType`, ici `com.es.cqrs.ebankcommandservice.events.AccountCreatedEvent`). Les deux côtés doivent donc utiliser exactement la même classe. En pratique, on la place dans un module commun (par exemple `common-api`) dont dépendent les deux services.

---

## Problème rencontré : `No handler was subscribed for command`

![Erreur No handler](images/09-no-handler-error.png)

Cette erreur signifie qu'Axon n'a trouvé **aucun `@CommandHandler`** pour la commande envoyée. Ici, la cause était une version d'Axon incompatible avec Spring Boot 4 : l'auto-configuration ne se chargeait pas, ce qui provoquait aussi l'erreur `required a bean of type EventStore`. Le passage à **Axon Framework 4.13.2**, la première ligne 4.x qui supporte Spring Boot 4, a réglé le problème.
