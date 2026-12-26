# Projet_Lutins_Service_Transport

Service **Transport** du projet EAI « La fabrique du Père Noël » (Spring Boot 4.2.1, Java 17).
Il gère **cinq traîneaux, un par zone** (`AF`, `EU`, `AM`, `AS`, `OC`). Les colis prêts s'accumulent par zone ; le responsable Transport lance une tournée, qui emporte tous les colis en attente de la zone. Une zone **bloquée** ne peut pas partir.

## Lancer le service

```bash
docker compose up -d        # RabbitMQ : AMQP 5672, console http://localhost:15672 (guest / guest)
./mvnw spring-boot:run      # le service écoute sur http://localhost:8086
./mvnw test                 # tests unitaires (pas besoin de RabbitMQ)
```

La base H2 du service est dans `./data/transport` (ignorée par Git). Les 5 zones sont créées au premier démarrage. Aucun accès aux données des autres services : tout passe par des messages.

## Messages AMQP

Exchange `noel.events` (topic, durable) · file du service `q.transport` (durable). Messages en JSON (`application/json`, persistants).

| Sens | Routing key | Message | Contenu | Effet |
|---|---|---|---|---|
| reçoit (Logistique) | `logistique.colis.pret` | `ColisPret` | `colisId`, `commandeId`, `enfantId`, `zone` | le colis attend le prochain départ de sa zone |
| publie (→ Commandes, Logistique) | `transport.tournee.demarree` | `TourneeDemarree` | `tourneeId`, `zone`, `colis[{colisId, commandeId}]` | |
| publie (→ Commandes) | `transport.tournee.terminee` | `TourneeTerminee` | `tourneeId`, `zone`, `colis[{colisId, commandeId}]` | |
| publie (→ Commandes) | `transport.zone.bloquee` | `ZoneBloquee` | `zone` | |
| publie (→ Commandes) | `transport.zone.debloquee` | `ZoneDebloquee` | `zone` | |

Propriétés des messages publiés : `message_id` (UUID), `correlation_id` (`tourneeId` ou code de zone), `type` (nom du message), `timestamp`, `delivery_mode` persistant.

Points de conception :
- **Idempotence** : un `ColisPret` reçu deux fois ne crée qu'un seul colis.
- **Publication après validation** de la transaction : un événement n'est jamais annoncé pour un fait non enregistré.
- Bloquer une zone déjà bloquée (ou débloquer une zone libre) ne publie rien.
- Une tournée déjà partie n'est pas interrompue par un blocage : le blocage empêche seulement les **nouveaux** départs.

## API REST (responsable Transport)

| Méthode | URL | Rôle |
|---|---|---|
| POST | `/tournees` `{"zone":"EU"}` | démarre la tournée de la zone (201). **409** si zone bloquée, traîneau déjà en tournée ou aucun colis en attente ; 404 si zone inconnue |
| POST | `/tournees/{id}/fin` | fin de tournée : colis livrés. 409 si déjà terminée |
| GET | `/tournees?statut=EN_COURS&zone=EU` | liste des tournées (filtres facultatifs) |
| GET | `/tournees/{id}` | une tournée avec ses colis |
| GET | `/zones` | état des 5 zones (bloquée ?, traîneau en tournée ?, colis en attente) |
| POST | `/zones/{code}/blocage` | bloque la zone |
| POST | `/zones/{code}/deblocage` | débloque la zone |

## Tester à la main sans les autres services

1. Dans la console RabbitMQ (http://localhost:15672), exchange `noel.events` → *Publish message* : routing key `logistique.colis.pret`, payload
   `{"colisId":1,"commandeId":1,"enfantId":10,"zone":"EU"}`
2. `GET http://localhost:8086/zones` → la zone `EU` a 1 colis en attente.
3. `POST http://localhost:8086/zones/EU/blocage` puis `POST http://localhost:8086/tournees` `{"zone":"EU"}` → **409**.
4. `POST http://localhost:8086/zones/EU/deblocage` puis de nouveau `POST /tournees` → 201 et un message `TourneeDemarree` est publié.
5. `POST http://localhost:8086/tournees/1/fin` → colis livrés, `TourneeTerminee` publié.
