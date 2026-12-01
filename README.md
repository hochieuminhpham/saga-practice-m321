## Problem

In einer monolithischen Anwendung nutzen alle Module die gleiche Datenbank. Wenn die Zahlung bei einer Bestellung nicht klappt, wird die Lagerreservierung automatisch rückgängig gemacht.

Bei einer Microservice-Architektur gilt: Die Datenbank ist pro Service. Jeder Service hat seine eigene Datenbank. Wenn Transaktionen über Grenzen von Netzwerken hinweg verteilt werden (z. B. *Two-Phase Commit*), blockieren sie Ressourcen, funktionieren nicht gut, wenn einzelne Services ausfallen, und sind nicht zuverlässig.

Wenn der "Inventory-Service" Ware reserviert und der "Payment-Service" danach fehlschlägt oder ausfällt, bleiben Daten zwischen den Services in einem inkonsistenten Zustand zurück.

## Konzept

Das "Saga Pattern" löst das Problem, indem es eine große, verteilte Transaktion in eine Reihe kleiner, lokaler Transaktionen aufteilt. Jeder Service hat seine eigene Datenbank-Transaktion und gibt an den nächsten Schritt weiter.

Wenn in einem Schritt ein Fehler auftritt, macht die Saga in der umgekehrten Reihenfolge für alle bisherigen Schritte eine Gegenbuchung. Das System ist konsistent.

```text
[Client] --(1. POST /orders)--> [Order-Service :8081] (Orchestrator) ---> (2. POST /inventory/reserve) --> [Inventory-Service :8082] (eigene H2-DB) --> (3. POST /payments) --> [Payment-Service :8083]

ERFOLG: Order = COMPLETED
FEHLER: KOMPENSATION:
    1. POST /iventory/release Lagerzurückführen
    2. Order = Cancelled
```

## Setup

```bash
git clone https://github.com/hochieuminhpham/saga-practice-m321.git
cd saga-practice-m321
```

```bash
docker compose up --build

# oder

# Tab 1
cd inventory-service; .\mvnw.cmd spring-boot:run

# Tab 2
cd payment-service; .\mvnw.cmd spring-boot:run

# Tab 3
cd order-service; .\mvnw.cmd spring-boot:run

```

### Fehler simulieren
````bash
docker stop payment-service
```

## Aufgabe -> git checkout -b starter

Ausgangslage:

Wenn eine Bestellung über 1.000 CHF ausgelöst wird, lehnt der Payment-Service die Zahlung ab. Zwar wird die Bestellung auf „CANCELLED” gesetzt, der reservierte Lagerbestand im Inventory-Service geht jedoch verloren (Inkonsistenz).

Ihr Auftrag:

Implementieren Sie im Inventory-Service (InventoryController.java) den Kompensations-Endpoint POST /inventory/release, der den Lagerbestand wieder erhöht.

Erweitern Sie ausserdem die Fehlerbehandlung im Order-Service (OrderSagaOrchestrator.java) so, dass bei einem Fehler nach erfolgreicher Reservierung automatisch /inventory/release aufgerufen wird.

Testen Sie das Verhalten auch für den Fall, dass der Payment-Service komplett ausfällt (docker stop payment-service).

Überprüfbares Erfolgskriterium:

GET http://localhost:8082/inventory/item-1 liefert stock: 10.

- POST http://localhost:8081/orders mit {„itemId”: „item-1”, „quantity”: 2, „amount”: 5000.0} liefert den Status „CANCELLED”.

Anschliessend liefert GET http://localhost:8082/inventory/item-1 wieder exakt stock: 10 (und nicht 8).

Der Order-Service übernimmt die Rolle des zentralen Orchestrators und steuert alle Schritte sowie die Kompensation über synchrone REST-Aufrufe (RestClient).

Eine verworfene Alternative war Saga Choreography (Event-Driven mit Kafka).
Bei der Choreography gibt es keinen zentralen Koordinator. Jeder Service publiziert und konsumiert Events über einen Message Broker (z. B. Apache Kafka).

Warum ich Choreography verworfen habe:

- Nachvollziehbarkeit: Der Gesamtprozess ist bei Orchestration an einer einzigen Stelle (OrderSagaOrchestrator.java) lesbar. Bei Choreography verteilt sich die Logik hingegen über viele Event-Handler, was das Debugging und die Wartung erschwert.

Infrastruktur-Aufwand: Ein zusätzlicher Kafka-Broker erhöht die Komplexität und die Startzeit für die Demo und die Klassenaufgabe unnötig.

Wann ist das Saga-Pattern ungeeignet?
Wenn strikte sofortige Konsistenz (ACID) zwingend erforderlich ist, beispielsweise bei gleichzeitigen Buchungen auf demselben Bankkonto, bei denen Zwischenzustände nicht sichtbar sein dürfen.

- Wenn die Services fachlich so eng gekoppelt sind, dass ein sauberer Monolith mit einer gemeinsamen Datenbank die deutlich einfachere und wartbarere Lösung wäre.

## Quellen
Richardson, Chris: Pattern: Saga, microservices.io – https://microservices.io/patterns/data/saga.html

Kamaruzzaman, Md: Microservice Architecture and its 10 Most Important Design Patterns, Towards Data Science

Özkaya, Mehmet: Microservices Database Management Patterns and Principles

Spring Boot Dokumentation – RestClient & Spring Data JPA – https://docs.spring.io/spring-boot/