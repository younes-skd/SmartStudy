# Presentation de Soutenance

## SmartStudy
### Application mobile educative intelligente

**Realise par:** [A completer]  
**Encadre par:** [A completer]  
**Etablissement:** [A completer]  
**Annee universitaire:** [A completer]

---

## Diapositive 1 - Titre

**SmartStudy**  
Application mobile educative intelligente

- Application Android dediee a l'apprentissage
- Integration d'un assistant IA
- Generation automatique de quiz
- Suivi de progression de l'etudiant

**Phrase a dire a l'oral:**  
Bonjour, aujourd'hui je vais vous presenter notre projet de fin d'annee intitule SmartStudy, une application mobile educative intelligente qui vise a accompagner l'etudiant dans son apprentissage grace a l'intelligence artificielle.

---

## Diapositive 2 - Contexte

### Contexte du projet

- Les etudiants utilisent de plus en plus les applications mobiles pour apprendre
- Les methodes classiques manquent parfois d'interactivite et de personnalisation
- L'intelligence artificielle permet aujourd'hui de rendre l'apprentissage plus dynamique

**Phrase a dire a l'oral:**  
Nous sommes partis du constat que les etudiants ont besoin d'outils plus interactifs, plus accessibles et plus intelligents pour apprendre de maniere autonome.

---

## Diapositive 3 - Problematique

### Problematique

**Comment concevoir une application mobile intelligente capable d'assister l'etudiant, de generer des quiz automatiquement, et de suivre sa progression de maniere simple et efficace ?**

**Phrase a dire a l'oral:**  
Notre problematique principale etait donc de combiner apprentissage mobile, intelligence artificielle et suivi pedagogique dans une seule application simple a utiliser.

---

## Diapositive 4 - Objectifs

### Objectifs du projet

- Developper une application Android educative
- Integrer un assistant conversationnel intelligent
- Generer automatiquement des quiz sur differents sujets
- Sauvegarder et suivre les resultats de l'utilisateur
- Ajouter des fonctionnalites modernes comme la voix, la carte et la photo

**Phrase a dire a l'oral:**  
L'objectif etait de proposer une application complete qui ne se limite pas a poser des questions, mais qui accompagne reellement l'etudiant dans son parcours d'apprentissage.

---

## Diapositive 5 - Solution proposee

### Solution: SmartStudy

SmartStudy est une application Android qui permet de:

- discuter avec une IA pedagogique;
- generer des quiz intelligents;
- consulter ses resultats;
- revoir ses reponses;
- visualiser les quiz sur une carte;
- enrichir l'experience avec la voix et la prise de photo.

**Phrase a dire a l'oral:**  
La solution proposee est SmartStudy, une application mobile moderne qui centralise plusieurs services utiles a l'etudiant dans un seul environnement.

---

## Diapositive 6 - Fonctionnalites principales

### Fonctionnalites

- Chat avec l'assistant IA *Study Buddy*
- Generation de quiz sur un sujet choisi
- Quiz statiques hors ligne pour certains themes
- Calcul du score final
- Historique des quiz effectues
- Revue detaillee des reponses
- Localisation des quiz sur carte
- Parametrage du serveur IA
- Lecture vocale et saisie vocale

**Phrase a dire a l'oral:**  
L'application propose un ensemble de fonctionnalites qui rendent l'apprentissage plus interactif, plus motivant et mieux structure.

---

## Diapositive 7 - Parcours utilisateur

### Parcours general

1. L'utilisateur ouvre l'application
2. Il accede a la page d'accueil
3. Il choisit soit le chat IA, soit un quiz
4. Il passe le quiz et obtient son score
5. Il peut consulter l'historique, revoir les reponses ou visualiser ses quiz sur la carte

**Phrase a dire a l'oral:**  
Le parcours utilisateur est volontairement simple afin de garantir une prise en main rapide et intuitive.

---

## Diapositive 8 - Architecture

### Architecture adoptee

Le projet suit l'architecture **MVVM**:

- **Model:** donnees et logique metier
- **View:** activites Android et interfaces XML
- **ViewModel:** gestion de l'etat et liaison entre vue et donnees

**Avantages:**

- bonne organisation du code
- separation des responsabilites
- maintenance plus simple
- meilleure evolutivite

**Phrase a dire a l'oral:**  
Nous avons choisi l'architecture MVVM car elle permet de structurer proprement l'application et de separer la logique metier de l'interface utilisateur.

---

## Diapositive 9 - Technologies utilisees

### Technologies

- **Java 11**
- **Android Studio**
- **Room**
- **Retrofit**
- **OkHttp**
- **LiveData / ViewModel**
- **OSMDroid**
- **Ollama**
- **Supabase**
- **TextToSpeech / Speech Recognizer**
- **Filament** pour l'avatar 3D

**Phrase a dire a l'oral:**  
Nous avons utilise des technologies modernes et adaptees au developpement Android, ainsi que des services externes pour enrichir les fonctionnalites intelligentes de l'application.

---

## Diapositive 10 - Module Chat IA

### Chat intelligent

- Discussion avec l'assistant *Study Buddy*
- Reponses pedagogiques et concises
- Communication avec Ollama via API
- Saisie texte ou vocale
- Reponse lisible et egalement prononcee vocalement

**Phrase a dire a l'oral:**  
Le module de chat permet a l'utilisateur d'interagir avec un tuteur virtuel capable d'expliquer des notions de facon simple et claire.

---

## Diapositive 11 - Module Quiz

### Generation et passage du quiz

- Choix d'une matiere ou saisie d'un sujet personnalise
- Generation automatique des questions via IA
- Questions a choix multiples
- Affichage progressif des questions
- Calcul automatique du score

**Phrase a dire a l'oral:**  
Le module quiz constitue le coeur pedagogique de l'application, car il permet d'evaluer rapidement la comprehension de l'etudiant sur un sujet donne.

---

## Diapositive 12 - Suivi et revue

### Suivi de progression

- Historique local des quiz
- Consultation des anciens scores
- Revue des bonnes et mauvaises reponses
- Photo associee au quiz

**Phrase a dire a l'oral:**  
Cette partie de l'application aide l'etudiant a identifier ses erreurs et a mesurer son evolution dans le temps.

---

## Diapositive 13 - Carte et geolocalisation

### Carte des quiz

- Enregistrement de la position lors d'un quiz
- Affichage des quiz geolocalises sur une carte
- Visualisation des sessions d'apprentissage
- Utilisation de **OSMDroid**

**Phrase a dire a l'oral:**  
La carte ajoute une dimension originale au projet en permettant de visualiser geographiquement les sessions de quiz deja realisees.

---

## Diapositive 14 - Base de donnees et synchronisation

### Gestion des donnees

- **Room** pour le stockage local
- Sauvegarde du sujet, score, date, reponses, position et photo
- **Supabase** pour synchroniser une partie des resultats

**Phrase a dire a l'oral:**  
Nous avons combine un stockage local pour garantir le fonctionnement de base de l'application et une synchronisation distante pour ouvrir des possibilites d'evolution futures.

---

## Diapositive 15 - Demonstration

### Scenario de demonstration

- Ouverture de l'application
- Acces au chat IA
- Lancement d'un quiz
- Reponse aux questions
- Affichage du score
- Consultation de l'historique
- Affichage sur la carte

**Phrase a dire a l'oral:**  
Pendant la demonstration, nous allons suivre un scenario simple qui montre les principales fonctionnalites de SmartStudy du debut jusqu'au resultat final.

---

## Diapositive 16 - Points forts

### Points forts du projet

- Integration reelle de l'intelligence artificielle
- Application mobile complete et fonctionnelle
- Architecture logicielle claire
- Experience utilisateur enrichie par la voix et l'avatar
- Projet evolutif avec plusieurs perspectives

**Phrase a dire a l'oral:**  
L'un des principaux points forts de SmartStudy est d'avoir reuni dans une seule application plusieurs dimensions modernes de l'apprentissage numerique.

---

## Diapositive 17 - Limites

### Limites actuelles

- Absence d'authentification utilisateur
- Dependance a un serveur Ollama pour les quiz dynamiques
- Tests automatises encore limites
- Synchronisation cloud partielle

**Phrase a dire a l'oral:**  
Comme tout projet de fin d'annee, SmartStudy presente encore certaines limites, mais celles-ci constituent egalement des pistes d'amelioration concretes.

---

## Diapositive 18 - Perspectives

### Perspectives d'amelioration

- Systeme de connexion et profils utilisateurs
- Statistiques plus avancees
- Recommandations intelligentes de revision
- Quiz hors ligne plus riches
- OCR de documents pour generer des quiz
- Sauvegarde cloud complete

**Phrase a dire a l'oral:**  
Plusieurs extensions peuvent etre envisagees afin de transformer SmartStudy en une plateforme d'apprentissage encore plus complete et personnalisee.

---

## Diapositive 19 - Conclusion

### Conclusion

- SmartStudy repond au besoin d'un apprentissage mobile intelligent
- Le projet combine IA, quiz, suivi et interaction utilisateur
- Il constitue une base solide et evolutive pour une application educative moderne

**Phrase a dire a l'oral:**  
Pour conclure, SmartStudy represente une solution innovante et realiste qui montre comment l'intelligence artificielle peut enrichir l'apprentissage sur mobile.

---

## Diapositive 20 - Remerciements

### Merci pour votre attention

**Questions ?**

**Phrase a dire a l'oral:**  
Merci pour votre attention. Nous sommes maintenant disponibles pour repondre a vos questions.

---

## Conseils pour convertir ce document en slides

- Utiliser 1 idee principale par diapositive
- Ajouter des captures d'ecran de l'application
- Limiter le texte visible a l'essentiel
- Garder les phrases longues uniquement pour l'oral
- Utiliser un theme sobre avec couleurs coherentes

## Slides recommandees a illustrer avec captures

- Ecran d'accueil
- Ecran de chat IA
- Ecran de quiz
- Ecran de resultat
- Ecran de progression
- Ecran de carte
