# BBOM pedagogique (Big Ball Of Mud)

Application Spring Boot volontairement inmaintenable pour illustrer une architecture "Big Ball Of Mud" :
- tout le coeur applicatif est dans `src/main/java/fr/amu/univ/miage/m1/glq/mrs/bbom/BbomApplication.java`
- le controleur contient la logique metier (pas de couche service)
- entites, repositories et controleur sont melanges dans un seul fichier

## Fonctionnalites
- CRUD simple produit (`id`, `nom`, `prix`)
- creation/edition de commandes (`id`, `statut`, lignes)
- ajout/suppression de lignes produit dans le formulaire
- sauvegarde en brouillon ou validation directe
- liste des commandes avec edition et validation ligne par ligne
- seed automatique de 10 produits coherents via DataFaker (si base vide)

## Lancer
```bash
./mvnw spring-boot:run
```

## Tester
```bash
./mvnw test
```

## Ecrans
- `/orders` : liste des commandes + creation de produit + bouton "Nouvelle commande"
- `/orders/new` : creation commande
- `/orders/{id}/edit` : edition commande
- `/h2-console` : console H2 (JDBC URL: `jdbc:h2:mem:bbom`)

