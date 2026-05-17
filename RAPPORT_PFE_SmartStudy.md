# Rapport de Projet de Fin d'Annee

## Application mobile educative intelligente: SmartStudy

**Etablissement:** [A completer]  
**Filiere:** [A completer]  
**Annee universitaire:** [A completer]  
**Realise par:** [A completer]  
**Encadre par:** [A completer]

---

## Resume

Ce projet presente la conception et le developpement de **SmartStudy**, une application mobile Android destinee a ameliorer l'experience d'apprentissage des etudiants grace a l'intelligence artificielle. L'objectif principal de l'application est d'offrir un environnement d'etude interactif, moderne et accessible, combinant un assistant conversationnel, la generation automatique de quiz, le suivi de progression, la geolocalisation des sessions d'apprentissage ainsi que l'ajout d'une photo souvenir a la fin d'un quiz.

SmartStudy a ete developpee en **Java** sous **Android Studio** en s'appuyant sur une architecture de type **MVVM**. L'application integre plusieurs technologies modernes, notamment **Room** pour le stockage local, **Retrofit** et **OkHttp** pour la communication reseau, **Ollama** pour l'interaction avec un modele d'intelligence artificielle, **Supabase** pour la synchronisation distante des resultats, et **OSMDroid** pour l'affichage cartographique.

Ce projet repond au besoin croissant d'outils pedagogiques intelligents capables d'accompagner l'etudiant de maniere personnalisee. Il constitue egalement une mise en pratique concrete des competences acquises en developpement mobile, en architecture logicielle, en exploitation d'API et en integration de services intelligents.

**Mots-cles:** Android, intelligence artificielle, apprentissage mobile, quiz, Ollama, Room, Supabase, MVVM.

---

## 1. Introduction generale

Avec l'evolution rapide des technologies numeriques, les methodes d'apprentissage traditionnelles sont progressivement completees par des solutions interactives et intelligentes. Les applications mobiles occupent aujourd'hui une place centrale dans la vie quotidienne des etudiants, car elles permettent d'acceder a des ressources pedagogiques a tout moment et en tout lieu.

Dans ce contexte, la mise en place d'une application mobile educative capable de dialoguer avec l'utilisateur, de proposer des quiz adaptes et de suivre les progres realises constitue une solution pertinente. C'est dans cette perspective qu'a ete developpe **SmartStudy**, une application Android qui met l'intelligence artificielle au service de l'apprentissage.

Ce rapport presente les differentes etapes de realisation du projet, depuis l'analyse du besoin jusqu'a la mise en oeuvre technique de l'application.

---

## 2. Contexte et problematique

De nombreux etudiants rencontrent des difficultes pour organiser leur apprentissage, evaluer leur niveau et maintenir une motivation reguliere. Les outils classiques ne proposent pas toujours une interaction dynamique ni un suivi personnalise.

La problematique de ce projet peut etre formulee ainsi:

**Comment concevoir une application mobile intelligente permettant d'accompagner l'etudiant dans son apprentissage, de generer automatiquement des quiz, d'assurer un suivi de progression et de proposer une interaction naturelle avec une intelligence artificielle?**

Pour repondre a cette problematique, SmartStudy vise a fournir une experience d'etude plus engageante, plus flexible et mieux adaptee aux besoins des utilisateurs.

---

## 3. Objectifs du projet

### 3.1 Objectif general

Developper une application mobile Android intelligente permettant d'assister l'etudiant dans ses revisions a travers un assistant IA, des quiz automatiques et des outils de suivi pedagogique.

### 3.2 Objectifs specifiques

- Concevoir une interface mobile simple, moderne et intuitive.
- Integrer un assistant conversationnel base sur l'intelligence artificielle.
- Permettre la generation dynamique de quiz a partir d'un sujet choisi.
- Sauvegarder localement les resultats des quiz.
- Synchroniser certaines donnees de progression avec une base distante.
- Visualiser les sessions de quiz geolocalisees sur une carte.
- Ajouter une dimension interactive grace a la voix, a l'avatar et a la prise de photo.

---

## 4. Presentation generale de l'application

SmartStudy est une application Android orientee apprentissage. Elle propose plusieurs fonctionnalites complementaires:

- **Chat IA:** l'utilisateur peut poser des questions a un assistant pedagogique appele *Study Buddy*.
- **Quiz intelligents:** l'application genere automatiquement des quiz a choix multiples sur un theme donne.
- **Suivi de progression:** les quiz termines sont conserves avec leur score.
- **Revue des reponses:** l'utilisateur peut revisiter ses reponses et comparer avec les bonnes solutions.
- **Carte des quiz:** les quiz realises avec position disponible peuvent etre visualises sur une carte.
- **Photo de fin de quiz:** une photo peut etre capturee apres le resultat pour enrichir l'historique.
- **Parametrage IA:** l'URL du serveur Ollama peut etre modifiee depuis l'application.

L'application s'adresse principalement aux etudiants souhaitant reviser de facon autonome et interactive.

---

## 5. Analyse fonctionnelle

### 5.1 Acteurs

Le principal acteur du systeme est:

- **L'etudiant / utilisateur**, qui consulte les fonctionnalites, communique avec l'assistant IA, lance des quiz et suit sa progression.

### 5.2 Besoins fonctionnels

L'application doit permettre a l'utilisateur de:

- acceder a une page d'accueil centralisant les fonctionnalites;
- converser avec un assistant intelligent;
- choisir un sujet de quiz ou saisir un theme personnalise;
- repondre a une serie de questions a choix multiples;
- consulter son score final;
- revoir les reponses donnees et les corrections;
- consulter son historique de quiz;
- visualiser les quiz geolocalises sur une carte;
- configurer le point d'acces du service IA;
- enregistrer une photo liee a un quiz.

### 5.3 Besoins non fonctionnels

L'application doit egalement respecter plusieurs contraintes:

- offrir une interface fluide et simple d'utilisation;
- garantir une architecture claire et maintenable;
- fonctionner sur une large plage d'appareils Android a partir de **minSdk 24**;
- assurer un stockage local fiable;
- permettre l'evolution future du projet.

---

## 6. Parcours utilisateur

Le fonctionnement global de l'application peut etre resume comme suit:

1. L'utilisateur ouvre l'application et visualise l'ecran de demarrage.
2. Il accede a la page d'accueil qui propose les principales actions.
3. Il peut:
   - ouvrir le chat IA pour poser une question;
   - lancer un quiz en choisissant une matiere ou un sujet;
   - consulter sa progression;
   - afficher la carte des quiz;
   - modifier les parametres.
4. Lors d'un quiz, il repond aux questions proposees.
5. A la fin, il obtient son score puis peut:
   - revoir les reponses;
   - retourner a l'accueil;
   - prendre une photo si le quiz a bien ete sauvegarde.

---

## 7. Choix techniques et technologies utilisees

La realisation de SmartStudy s'appuie sur un ensemble d'outils et de bibliotheques adaptes au developpement mobile moderne.

### 7.1 Langage et environnement

- **Java 11**
- **Android Studio**
- **Gradle Kotlin DSL**

### 7.2 Architecture logicielle

Le projet suit une architecture **MVVM (Model - View - ViewModel)**.

- **Model:** represente les donnees et la logique metier.
- **View:** correspond aux activites Android et aux layouts XML.
- **ViewModel:** assure la liaison entre l'interface et les donnees.

Cette architecture facilite:

- la separation des responsabilites;
- la lisibilite du code;
- la maintenance;
- l'evolution future de l'application.

### 7.3 Bibliotheques principales

- **AndroidX AppCompat / Material Design** pour l'interface utilisateur.
- **Lifecycle ViewModel / LiveData** pour la gestion reactive de l'etat.
- **Room** pour la base de donnees locale.
- **Retrofit** pour les appels HTTP.
- **OkHttp** pour la gestion reseau et le debug.
- **OSMDroid** pour l'affichage cartographique sans dependance a Google Maps.
- **Filament** pour l'affichage d'un avatar 3D plus realiste.
- **TextToSpeech** et **Speech Recognizer** pour l'interaction vocale.

### 7.4 Services externes

- **Ollama** pour la conversation IA et la generation de quiz.
- **Supabase** pour la synchronisation distante de la progression.

---

## 8. Architecture du projet

Le projet est organise en plusieurs couches:

### 8.1 Couche presentation

Elle contient les ecrans de l'application:

- `SplashActivity`
- `HomeActivity`
- `ChatActivity`
- `QuizSetupActivity`
- `QuizActivity`
- `ResultActivity`
- `ProgressActivity`
- `ReviewActivity`
- `SettingsActivity`
- `MapActivity`

Chaque ecran s'appuie sur un **ViewModel** dedie pour isoler la logique de presentation.

### 8.2 Couche domaine

Elle contient les modeles metier principaux:

- `Quiz`
- `ChatMessage`
- `StudyRepository`

Cette couche decrit les objets manipules par l'application ainsi que le contrat principal d'acces aux donnees.

### 8.3 Couche donnees

Elle regroupe:

- la base locale Room;
- le DAO de gestion des quiz;
- l'implementation du repository;
- les API distantes Ollama et Supabase;
- les preferences locales de configuration.

L'element central de cette couche est `StudyRepositoryImpl`, qui orchestre:

- l'envoi des messages vers l'IA;
- la generation des quiz;
- la sauvegarde locale des resultats;
- la synchronisation des progres vers Supabase.

---

## 9. Description detaillee des fonctionnalites

### 9.1 Ecran de demarrage

L'application debute par un ecran **Splash** qui affiche une interface de lancement pendant environ deux secondes avant de rediriger l'utilisateur vers la page d'accueil.

### 9.2 Page d'accueil

La page d'accueil constitue le centre de navigation de l'application. Elle donne acces aux fonctions principales:

- discussion avec l'IA;
- lancement d'un quiz;
- consultation de la progression;
- affichage de la carte;
- acces aux parametres.

### 9.3 Assistant conversationnel intelligent

L'ecran **Chat** permet a l'utilisateur de dialoguer avec *Study Buddy*, un assistant pedagogique intelligent.

Fonctionnement:

- les messages de l'utilisateur sont stockes dans l'historique de conversation;
- un message systeme encadre le comportement de l'assistant pour fournir des reponses pedagogiques, concises et structurees;
- la requete est envoyee au serveur **Ollama** via l'endpoint `api/chat`;
- la reponse est affichee dans une liste de messages.

L'ecran integre egalement:

- **la saisie vocale**, pour dicter une question;
- **la synthese vocale**, pour lire la reponse de l'assistant;
- **un avatar interactif**, pouvant indiquer visuellement l'etat de l'assistant.

Cette fonctionnalite renforce l'immersion et l'accessibilite de l'application.

### 9.4 Generation de quiz

L'utilisateur peut lancer un quiz depuis l'ecran de configuration.

Deux modes sont pris en charge:

- **quiz dynamiques**, generes par l'IA a partir d'un sujet fourni;
- **quiz statiques de secours**, disponibles hors ligne pour certains themes comme Android, React, Java et Kotlin.

Pour les quiz dynamiques:

- l'application envoie a Ollama une consigne stricte demandant un objet JSON;
- le quiz doit contenir exactement 5 questions a choix multiples;
- chaque question comporte 4 propositions et un indice de bonne reponse;
- le JSON est ensuite analyse et transforme en objet metier `Quiz`.

Cette approche permet de generer un contenu pedagogique varie et personnalise.

### 9.5 Passage du quiz

Pendant le quiz:

- une question est affichee a la fois;
- les reponses sont proposees sous forme de boutons radio;
- une barre de progression renseigne l'avancement;
- l'utilisateur soumet chaque reponse successivement.

L'application peut egalement recuperer la **derniere position geographique connue** afin d'associer la session de quiz a un lieu.

### 9.6 Affichage du resultat

A la fin du quiz, l'utilisateur accede a un ecran de resultat affichant:

- le score obtenu;
- un bouton de retour a l'accueil;
- un acces a la revue detaillee;
- un bouton pour prendre ou reprendre une photo.

### 9.7 Revue des reponses

L'ecran **Review** permet de revisiter un quiz termine. L'utilisateur peut:

- consulter chaque question;
- voir sa reponse;
- comparer avec la bonne reponse;
- visualiser eventuellement la photo associee au quiz.

Cette fonctionnalite est importante sur le plan pedagogique, car elle favorise l'apprentissage par correction.

### 9.8 Suivi de progression

L'ecran **Progress** affiche l'historique des quiz enregistres localement. Chaque element contient des informations telles que:

- le sujet;
- la date;
- le score;
- l'acces vers la revue detaillee.

L'objectif est de permettre a l'utilisateur de mesurer son evolution dans le temps.

### 9.9 Carte des quiz

L'ecran **Map** repose sur **OSMDroid** et permet d'afficher les quiz geolocalises sur une carte.

Chaque marqueur represente une session de quiz comprenant:

- le sujet;
- le score;
- la position enregistree.

L'application peut aussi afficher la position actuelle de l'utilisateur si les autorisations de localisation sont accordees.

### 9.10 Parametrage du service IA

L'ecran **Settings** permet de configurer l'adresse du serveur **Ollama**. Cette option est utile car le serveur peut etre execute:

- sur l'emulateur Android via `http://10.0.2.2:11434/`;
- sur une machine locale;
- sur une adresse reseau locale pour un appareil physique.

La valeur est conservee dans les **SharedPreferences**.

---

## 10. Gestion des donnees

### 10.1 Base locale Room

Les quiz termines sont sauvegardes dans une base locale nommee `smart_study_db`.

L'entite principale `QuizEntity` contient notamment:

- l'identifiant;
- le sujet;
- le score;
- la date;
- la liste des questions;
- les reponses de l'utilisateur;
- la latitude;
- la longitude;
- le chemin de la photo.

Cette persistence locale permet de consulter l'historique meme sans connexion Internet.

### 10.2 Synchronisation distante

Apres la sauvegarde locale d'un quiz, certaines donnees de progression sont envoyees vers **Supabase**, notamment:

- le sujet;
- le score;
- le nombre total de questions;
- la date de completion.

Cette synchronisation ajoute une dimension distante au projet et ouvre la voie a des extensions futures comme les statistiques en ligne ou les tableaux de bord.

---

## 11. Aspects intelligents du projet

L'un des points forts de SmartStudy est l'integration de l'intelligence artificielle dans plusieurs parties de l'application.

### 11.1 IA conversationnelle

L'assistant repond aux questions de l'utilisateur en adoptant un style pedagogique, court et clair. Le prompt systeme impose un comportement de tuteur amical, avec des explications progressives et des exemples simples.

### 11.2 IA de generation de quiz

L'intelligence artificielle ne se limite pas au dialogue: elle permet egalement de creer automatiquement des quiz selon le theme choisi. Cela rend l'application plus flexible qu'une simple banque de questions statiques.

### 11.3 Interaction vocale et avatar

L'utilisation de la reconnaissance vocale, de la synthese vocale et d'un avatar visuel rend l'experience plus naturelle et plus engageante. Cette dimension humaine renforce l'attractivite de l'application.

---

## 12. Securite, compatibilite et performance

Plusieurs choix techniques ont ete effectues pour assurer un fonctionnement fiable:

- compatibilite Android a partir de la version correspondant a **API 24**;
- gestion des permissions reseau et localisation;
- verification de la disponibilite des applications systeme pour la camera et la reconnaissance vocale;
- utilisation de delais reseau adaptes via OkHttp;
- journalisation des appels HTTP en mode debug.

Le projet prevoit egalement une configuration reseau specifique via `network_security_config`, ce qui peut faciliter certains usages en environnement de developpement local.

---

## 13. Tests et validation

Le projet contient les bases necessaires a la mise en place des tests Android (`androidTest`) et des tests unitaires (`test`). Toutefois, dans sa version actuelle, la validation repose principalement sur des **tests fonctionnels manuels** executes sur l'application.

Les scenarios de validation les plus importants sont:

- ouverture correcte des ecrans;
- communication avec le serveur Ollama;
- generation et affichage des quiz;
- calcul du score;
- sauvegarde locale dans Room;
- affichage de l'historique;
- revue des reponses;
- affichage de la carte et des marqueurs;
- prise de photo apres quiz;
- lecture vocale de la reponse de l'assistant.

Pour une version future, il serait pertinent d'ajouter:

- des tests unitaires sur les ViewModels;
- des tests d'integration sur le repository;
- des tests instrumentes sur les parcours critiques.

---

## 14. Difficultes rencontrees

La realisation d'un projet comme SmartStudy peut faire apparaitre plusieurs difficultes techniques:

- integration coherente de plusieurs services externes;
- gestion des erreurs reseau et des formats de reponse IA;
- prise en compte des permissions Android;
- gestion combinee de la voix, de l'avatar, de la camera et de la localisation;
- stockage d'objets complexes dans Room;
- maintien d'une architecture claire malgre la diversite des fonctionnalites.

Le choix d'une architecture MVVM et d'un repository central a permis de mieux organiser ces differentes responsabilites.

---

## 15. Limites actuelles du projet

Malgre ses points forts, l'application presente encore certaines limites:

- absence de systeme d'authentification utilisateur;
- couverture de tests encore limitee;
- dependance a la disponibilite d'un serveur Ollama pour les fonctions IA dynamiques;
- quiz statiques hors ligne disponibles seulement pour quelques matieres;
- synchronisation distante encore partielle, centree sur la progression.

Ces limites n'enlevent pas la valeur du projet, mais montrent les axes naturels d'amelioration.

---

## 16. Perspectives d'amelioration

Plusieurs extensions peuvent etre envisagees pour faire evoluer SmartStudy:

- ajout d'un systeme de connexion et de profils etudiants;
- personnalisation des parcours selon le niveau de l'utilisateur;
- recommandations automatiques de sujets a reviser;
- statistiques avancees et graphiques de progression;
- enrichissement de la base de quiz hors ligne;
- mode multilingue;
- sauvegarde cloud complete de l'historique;
- classement entre utilisateurs;
- ajout d'une reconnaissance OCR pour generer un quiz a partir d'un document ou d'une image.

---

## 17. Bilan personnel et apport pedagogique

La realisation de SmartStudy a permis de mobiliser et de consolider plusieurs competences importantes:

- developpement mobile Android en Java;
- structuration d'un projet selon une architecture logicielle moderne;
- utilisation de bases de donnees locales avec Room;
- consommation d'API REST avec Retrofit;
- integration de fonctionnalites avancees du mobile comme la camera, la voix et la localisation;
- exploitation de l'intelligence artificielle dans un contexte concret.

Ce projet constitue ainsi une experience complete, a la fois technique et methodologique, illustrant la capacite a concevoir une application reelle de bout en bout.

---

## 18. Conclusion generale

En conclusion, **SmartStudy** est une application mobile educative innovante qui combine intelligence artificielle, quiz interactifs, suivi de progression et outils multimedia afin d'accompagner l'etudiant dans son apprentissage.

Le projet repond de maniere pertinente a la problematique de depart en proposant une solution moderne, flexible et evolutive. Il demontre qu'il est possible d'integrer des technologies intelligentes dans une application Android tout en conservant une architecture claire et une experience utilisateur riche.

SmartStudy represente donc une base solide pour un projet de fin d'annee, aussi bien du point de vue technique que du point de vue pedagogique.

---

## 19. Annexes techniques

### 19.1 Configuration principale du projet

- **Nom de l'application:** SmartStudy
- **Langage:** Java
- **compileSdk:** 36
- **targetSdk:** 36
- **minSdk:** 24
- **Base locale:** Room
- **IA conversationnelle:** Ollama
- **Synchronisation cloud:** Supabase
- **Carte:** OSMDroid

### 19.2 Ecrans principaux

- Splash
- Home
- Chat
- Quiz Setup
- Quiz
- Result
- Review
- Progress
- Map
- Settings

### 19.3 Structure simplifiee du projet

```text
app/
 ├─ data/
 │  ├─ local/
 │  ├─ remote/
 │  └─ repository/
 ├─ domain/
 │  ├─ model/
 │  └─ repository/
 ├─ ui/
 │  ├─ chat/
 │  ├─ home/
 │  ├─ map/
 │  ├─ progress/
 │  ├─ quiz/
 │  ├─ quizsetup/
 │  ├─ result/
 │  ├─ review/
 │  ├─ settings/
 │  └─ splash/
 └─ res/
```

---

## 20. Remarque finale

Ce document peut etre adapte facilement en y ajoutant:

- la page de garde officielle de ton etablissement;
- les noms des membres du groupe;
- le nom de l'encadrant;
- des captures d'ecran de l'application;
- un diagramme de cas d'utilisation;
- un diagramme de classes;
- un diagramme de sequence pour le chat ou le quiz.

Si besoin, ce rapport peut ensuite etre transforme en **version plus academique**, **version courte pour soutenance**, ou **version Word prete a imprimer**.
