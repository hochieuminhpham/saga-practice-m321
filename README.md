Ausgangslage: -> Aufgabe Branch -> /starter

Wenn eine Bestellung über 1.000 CHF ausgelöst wird, lehnt der Payment-Service die Zahlung ab. Zwar wird die Bestellung auf „CANCELLED” gesetzt, der reservierte Lagerbestand im Inventory-Service geht jedoch verloren (Inkonsistenz).

Ihr Auftrag:

Implementieren Sie im Inventory-Service (InventoryController.java) den Kompensations-Endpoint POST /inventory/release, der den Lagerbestand wieder erhöht.

Erweitern Sie ausserdem die Fehlerbehandlung im Order-Service (OrderSagaOrchestrator.java) so, dass bei einem Fehler nach erfolgreicher Reservierung automatisch /inventory/release aufgerufen wird.

Testen Sie das Verhalten auch für den Fall, dass der Payment-Service komplett ausfällt (docker stop payment-service).

Überprüfbares Erfolgskriterium:

GET http://localhost:8082/inventory/item-1 liefert stock: 10.

- POST http://localhost:8081/orders mit {„itemId”: „item-1”, „quantity”: 2, „amount”: 5000.0} liefert den Status „CANCELLED”.

Anschliessend liefert GET http://localhost:8082/inventory/item-1 wieder exakt stock: 10 (und nicht 8).
