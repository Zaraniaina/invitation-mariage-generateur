#### j'ai deja preparer le projet avec les lib requise.

Projet : Générateur d'invitations de mariage (Java 21 + Spring Boot + Vaadin 25)
Contexte

Je souhaite développer une application web moderne permettant de gérer les informations d'un mariage et de générer automatiquement des invitations personnalisées au format PDF pour chaque invité.

L'application doit être développée avec les technologies suivantes :

Java 21
Spring Boot 3
Vaadin 25
Spring Data JPA
Maven
Base de données H2 (développement)
OpenHTMLToPDF pour la génération des PDF
Architecture MVC + Services + Repository
Interface moderne avec les composants Vaadin
Fonctionnalités
1. Gestion du mariage (CRUD)

Créer un module permettant de gérer les informations du mariage.

Un seul mariage sera actif, mais le module doit être conçu comme un CRUD.

Champs
id
nomMari
nomMariee
dateMariage
lieuMariage

Fonctionnalités :

Ajouter
Modifier
Supprimer
Consulter
2. Gestion du programme (CRUD)

Créer un module permettant de gérer le déroulement de la journée.

Champs
id
heure
activite
description
ordre

Fonctionnalités :

Ajouter
Modifier
Supprimer
Liste triée par ordre
Monter / Descendre dans l'ordre du programme

Exemple :

09:00 Accueil

10:00 Cérémonie

12:00 Photos

13:00 Déjeuner

16:00 Gâteau

17:00 Danse

3. Gestion des invités (CRUD)

Créer un module complet de gestion des invités.

Champs
id
nomInvite
nombrePersonnes
numeroTable

Fonctionnalités :

Ajouter
Modifier
Supprimer
Recherche par nom
Tri par numéro de table
4. Tableau de bord

Afficher :

Nombre total d'invités
Nombre total de personnes invitées (somme de nombrePersonnes)
Nombre de tables utilisées
Nombre d'activités du programme
Date du mariage
5. Génération PDF

Créer un service permettant de générer une invitation PDF personnalisée pour chaque invité.

Le PDF doit contenir automatiquement :

Nom du mari
Nom de la mariée
Date du mariage
Lieu du mariage
Nom de l'invité
Nombre de personnes invitées
Numéro de table
Programme complet du mariage

Le design du PDF doit être élégant avec une mise en page HTML/CSS convertie en PDF via OpenHTMLToPDF.

6. Téléchargement

Depuis la fiche d'un invité :

Bouton "Prévisualiser"
Bouton "Télécharger le PDF"
7. Interface Vaadin

Créer une interface professionnelle comprenant :

Menu latéral
Tableau de bord
Mariage
Programme
Invités
Génération PDF
8. Écrans CRUD

Chaque CRUD doit comporter :

Grid Vaadin
Recherche
Bouton Ajouter
Bouton Modifier
Bouton Supprimer
Dialog de saisie
Validation des champs
Notifications de succès ou d'erreur
9. Structure du projet

Respecter une architecture claire :

src/main/java/

entity
repository
service
service/impl
view
config
pdf
util
10. Base de données

Créer automatiquement les tables via JPA.

Mariage
id
nom_mari
nom_mariee
date_mariage
lieu_mariage
Programme
id
heure
activite
description
ordre
Invite
id
nom_invite
nombre_personnes
numero_table
11. Qualité du code

Le code doit être :

propre
commenté
orienté objet
facilement maintenable
conforme aux bonnes pratiques Spring Boot
utiliser l'injection de dépendances
éviter le code dupliqué
12. Résultat attendu

Le projet doit être entièrement fonctionnel et compilable avec Maven.

À chaque étape de développement, générer le code complet des classes (Entity, Repository, Service, View, génération PDF, etc.) sans laisser de méthodes vides.