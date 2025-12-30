# WomenShop - Système de Gestion de Stock JavaFX

WomenShop est une application de bureau robuste conçue pour la gestion d'inventaire d'une boutique de mode féminine. Développée en Java avec une interface JavaFX et une persistance de données MySQL, elle permet de piloter l'activité commerciale, de l'achat de marchandises à la vente finale, tout en suivant la santé financière en temps réel.

## 🚀 Fonctionnalités principales

### 1. Gestion des Produits (CRUD)
- Ajout, modification et suppression de produits par catégories : **Vêtements, Chaussures, Accessoires**.
- Gestion spécifique des attributs (ex: tailles de 34 à 54 pour les vêtements, 36 à 50 pour les chaussures).
- Protection contre la suppression de produits ayant encore du stock.

### 2. Logique Commerciale & Stock
- **Achats :** Augmente le stock et déduit le coût du capital disponible.
- **Ventes :** Diminue le stock et augmente le capital en fonction du prix (normal ou remisé).
- **Gestion des Remises :** Application automatique de remises par catégorie (30% Vêtements, 20% Chaussures, 50% Accessoires).

### 3. Monitoring Financier
- Affichage dynamique du **Capital actuel**, du **Total des Revenus** et du **Total des Coûts**.
- Capital initial fixé à 30 000 €.
- Blocage des achats si le budget est insuffisant.

### 4. Interface & UX
- Filtrage des produits par catégorie.
- Tri des produits par prix.
- Validation stricte des saisies (pas de prix négatifs, validation des formats de données).

## 🛠️ Environnement Technique
- **Langage :** Java (JDK 17+)
- **Interface Graphique :** JavaFX & Scene Builder
- **Base de données :** MySQL
- **Architecture :** Design Patterns **MVC** (Modèle-Vue-Contrôleur) et **DAO** (Data Access Object)
- **IDE recommandé :** IntelliJ IDEA

## ⚙️ Installation et Configuration

Pour cloner et exécuter ce projet localement, suivez ces étapes :

### 1. Clonage du dépôt
git clone [URL_DU_DEPOT]
### 2. Configuration de la Base de Données
* Assurez-vous d'avoir un serveur **MySQL** actif sur votre machine[cite: 142].
* Créez une base de données nommée `womenshop` (ou le nom spécifié dans votre script SQL)[cite: 166].
* Exécutez le script SQL fourni dans le dossier `/sql` pour générer la structure multi-tables nécessaire[cite: 166].

### 3. Connexion à la base de données (**IMPORTANT**)
Avant de lancer l'application, vous devez configurer vos accès personnels pour permettre la persistance des données via le pattern DAO[cite: 142, 165]:

* **Localisez le fichier** nommé `DATABASEconnexion` (ou votre classe de gestion de connexion JDBC) dans le code source.
* **Modifiez les variables de connexion** (URL, Utilisateur) avec vos identifiants locaux.
* **Précision cruciale :** Vous devez impérativement entrer **votre propre mot de passe MySQL** dans la configuration de la chaîne de connexion pour que l'application puisse communiquer avec la base de données.

### 4. Lancement
* Ouvrez le projet dans l'IDE **IntelliJ IDEA**.
* Importez les dépendances via **Maven** ou **Gradle** si nécessaire pour charger les bibliothèques JavaFX.
* Exécutez la classe principale (**Main**) pour lancer l'interface de gestion[cite: 173].