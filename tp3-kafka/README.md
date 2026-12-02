# TP3 - Kafka et Spring Boot

Trois microservices Spring Boot (Java 17, Spring Boot 3.3.5, spring-kafka) communiquent de façon asynchrone via Apache Kafka.
(La section 1.9 - philosophes - n'est pas traitée.)

## 1.1 / 1.2 Architecture globale

```
                    POST /commandes (REST)
   Client HTTP  ─────────────────────────►  ┌────────────────────┐
                                            │ commandes-service  │ :8081  (PRODUCTEUR)
                                            └─────────┬──────────┘
                                                      │ publie JSON
                                                      ▼
                                   ┌───────────────────────────────────┐
                                   │  Kafka (broker :9092 / :29092)    │
                                   │  topic « commandes-creees »       │
                                   │  3 partitions, clé = client_id    │
                                   └───────┬───────────────────┬───────┘
                          group clients-group        group statistiques-group
                                           ▼                   ▼
                              ┌───────────────────┐  ┌──────────────────────┐
                              │  clients-service  │  │ statistiques-service │
                              │       :8082       │  │        :8083         │
                              └───────────────────┘  └──────────────────────┘
                     (Kafka UI : http://localhost:8090 pour observer topics / groupes / offsets)
```
Aucun appel REST direct entre les microservices : le producteur ignore qui consomme.

## Démarrage

Infrastructure seule (microservices lancés en local avec `mvn spring-boot:run`) :
```bash
docker compose up -d
docker ps
cd commandes-service && mvn spring-boot:run      # puis idem dans les 2 autres dossiers (terminaux séparés)
```
Tout en Docker (Kafka + 3 microservices) :
```bash
docker compose --profile apps up -d --build
```

## 1.3 / 1.4 Événement et producteur

Topic `commandes-creees`. Message JSON :
```json
{ "commande_id": 10, "client_id": 2, "produit": "PC", "montant": 1200, "date": "2026-11-23" }
```
(`date` ajoutée pour le chiffre d'affaires mensuel, 1.7.)

Dépendance Maven : `org.springframework.kafka:spring-kafka` (+ `spring-boot-starter-web`).
Connexion/sérialisation : `commandes-service/src/main/resources/application.yml`
(`bootstrap-servers`, `JsonSerializer`). Topic créé par le bean `NewTopic` (`KafkaConfig`),
envoi par `CommandeProducer` (`KafkaTemplate`) appelé depuis `CommandeController`.

Publier une commande :
```bash
curl -X POST localhost:8081/commandes -H "Content-Type: application/json" \
  -d '{"client_id":2,"produit":"PC","montant":1200}'
# avec une date explicite :
curl -X POST localhost:8081/commandes -H "Content-Type: application/json" \
  -d '{"client_id":1,"produit":"Souris","montant":25,"date":"2026-10-15"}'
```

## 1.5 Consommateur clients

`CommandeConsumer` (`@KafkaListener`) affiche client, produit, montant et le nombre total de commandes par client.
Consultation : `curl localhost:8082/clients/stats` ou `curl localhost:8082/clients/2/commandes`.
Dans les logs : `[PRODUCER]` (partition/offset) côté commandes, `[CLIENTS]` côté clients ; Kafka UI montre les messages.

## 1.6 Arrêt d'un microservice

Procédure : arrêter clients-service, créer plusieurs commandes, redémarrer clients-service.

- **Les événements ne sont pas perdus** : Kafka les conserve dans le topic (rétention, 7 jours par défaut), indépendamment des consommateurs.
- Le groupe `clients-group` a un offset commité. Au redémarrage, le service reprend à cet offset et consomme d'un coup
  tous les messages manqués (dans l'ordre par partition). Pour un groupe jamais vu, `auto-offset-reset: earliest` relit tout depuis le début.
- Attention : le compteur est **en mémoire** ; après redémarrage il repart de 0 puis est recalculé uniquement avec les messages
  relus/non encore commités (les messages déjà commités avant l'arrêt ne sont pas rejoués). Une vraie base de données résoudrait cela.
- Cela illustre le **découplage temporel** : avec REST, les appels auraient échoué pendant l'arrêt.

## 1.7 Deuxième consommateur : statistiques-service

Groupe `statistiques-group`, reçoit les mêmes événements que clients-service (chaque groupe reçoit tous les messages).
- Nombre de commandes d'un produit : `curl localhost:8083/stats/produits/PC`
- CA d'un mois : `curl localhost:8083/stats/ca/2026-11`
- Vue globale : `curl localhost:8083/stats`

## 1.8 Groupes de consommateurs

`group-id` est paramétrable par la variable d'environnement `GROUP_ID` ; le port par `PORT`.

**Même groupe (`groupe-A`)** : deux instances de clients-service
```bash
cd clients-service
GROUP_ID=groupe-A PORT=8082 mvn spring-boot:run
GROUP_ID=groupe-A PORT=8084 mvn spring-boot:run     # autre terminal
```
Envoyer ~10 commandes avec des `client_id` différents : les messages sont **répartis** entre les deux instances
(le topic a 3 partitions ; chaque partition n'est lue que par un consommateur du groupe). Un message n'est traité qu'une fois
par le groupe. Les messages d'un même client (même clé) vont toujours à la même instance.

**Groupes différents** (`clients-group` et `statistiques-group`, ex. : `GROUP_ID=clients-group` / `GROUP_ID=statistiques-group`) :
**chaque groupe reçoit tous les messages** (mode publication/abonnement).

| Configuration | Comportement |
|---|---|
| Même groupe | partage de la charge (équilibrage / scalabilité horizontale), chaque message traité une seule fois |
| Groupes différents | diffusion : chaque groupe reçoit une copie de tous les messages |

Remarque : au-delà de 3 consommateurs dans un même groupe, les suivants restent inactifs (3 partitions).
Vérifiable avec Kafka UI (onglet Consumers) ou :
`docker exec kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --describe --all-groups`
