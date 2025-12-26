# 📋 Plan de Test Selenium - Alert Clinique


### 🔹 SC-01 : Test de la Page d'Accueil (Smoke Test)

**Fichier** : `HomeSmokeTest.java`

| Cas de Test | Description | Résultat Attendu |
|-------------|-------------|------------------|
| TC-01.1 | Charger la page d'accueil | La page se charge et affiche un titre mentionnant "patient", "médecin", "gestion" ou "alerte" |

**Étapes** :
1. Ouvrir le navigateur Chrome
2. Naviguer vers http://localhost:3000
3. Attendre que la page se charge (max 30 secondes)
4. Vérifier la présence d'un titre h1 ou h2

---

### 🔹 SC-02 : Test de Connexion Patient

**Fichier** : `LoginTest.java`

| Cas de Test | Description | Résultat Attendu |
|-------------|-------------|------------------|
| TC-02.1 | Connexion avec identifiants patient démo | Page "Portail Patient" affichée après connexion |

**Données de test** :
- Email : `patient@demo.com`
- Mot de passe : `demo123`

**Étapes** :
1. Naviguer vers la page de login
2. Saisir l'email patient
3. Saisir le mot de passe
4. Cliquer sur "Se connecter"
5. Vérifier que le portail patient s'affiche

---

### 🔹 SC-03 : Test de Connexion Administrateur

**Fichier** : `AdminLoginTest.java`

| Cas de Test | Description | Résultat Attendu |
|-------------|-------------|------------------|
| TC-03.1 | Charger la page de connexion | Formulaire avec "Connexion" visible |
| TC-03.2 | Connexion admin réussie | Interface admin avec "Administrateur" ou "Dashboard" visible |
| TC-03.3 | Champs pré-remplis | Email pré-rempli avec une adresse valide |
| TC-03.4 | Masquage mot de passe | Champ password de type "password" |

**Données de test** :
- Email : `admin@signature.com`
- Mot de passe : `password123`

**Étapes détaillées TC-03.2** :
1. Naviguer vers http://localhost:3000
2. Localiser le champ email (id: `email-admin`)
3. Effacer et saisir `admin@signature.com`
4. Localiser le champ mot de passe (id: `password-admin`)
5. Effacer et saisir `password123`
6. Cliquer sur le bouton de soumission
7. Attendre la redirection (max 20 secondes)
8. Vérifier la présence de "Administrateur", "Dashboard" ou "Déconnexion"

---

### 🔹 SC-04 : Test de Navigation Interface Admin

**Fichier** : `AdminNavigationTest.java`

| Cas de Test | Description | Résultat Attendu |
|-------------|-------------|------------------|
| TC-04.1 | Affichage Sidebar Admin | Sidebar avec liens de navigation visible |
| TC-04.2 | Navigation vers Médecins | Section Médecins affichée |
| TC-04.3 | Navigation vers Patients | Section Patients affichée |
| TC-04.4 | Navigation vers Alertes | Section Alertes affichée |
| TC-04.5 | Déconnexion | Retour à la page de connexion |

**Préconditions** :
- Connexion admin préalable automatique

**Étapes détaillées TC-04.2** :
1. Après connexion admin
2. Chercher le bouton ou lien contenant "Médecins"
3. Cliquer sur ce lien
4. Vérifier que le contenu affiché contient "Médecin" ou "Docteur"

---

### 🔹 SC-05 : Test des Statistiques Dashboard

**Fichier** : `DashboardStatsTest.java`

| Cas de Test | Description | Résultat Attendu |
|-------------|-------------|------------------|
| TC-05.1 | Affichage statistiques | Page contient des chiffres et mentions patient/médecin/alerte |
| TC-05.2 | Présence cartes stats | Au moins une carte de statistiques présente |
| TC-05.3 | Stats patients | Mention "patient" dans le contenu |
| TC-05.4 | Stats médecins | Mention "médecin" ou "docteur" dans le contenu |
| TC-05.5 | Stats alertes | Mention "alerte" dans le contenu |
| TC-05.6 | Valeurs numériques | Présence de chiffres (regex `[0-9]+`) |

**Préconditions** :
- Connexion admin automatique
- Dashboard admin chargé

---

### 🔹 SC-06 : Test Présence des Alertes

**Fichier** : `AlertesPresenceTest.java`

| Cas de Test | Description | Résultat Attendu |
|-------------|-------------|------------------|
| TC-06.1 | Vérifier présence texte alertes | Titre ou texte mentionnant "alerte" visible |

---

### 🔹 SC-07 : Test Liste des Médecins

**Fichier** : `MedecinsListTest.java`

| Cas de Test | Description | Résultat Attendu |
|-------------|-------------|------------------|
| TC-07.1 | Affichage liste médecins | Liste de médecins visible avec noms |

---

### 🔹 SC-08 : Test Recherche Patients

**Fichier** : `PatientsSearchTest.java`

| Cas de Test | Description | Résultat Attendu |
|-------------|-------------|------------------|
| TC-08.1 | Recherche de patients | Fonctionnalité de recherche opérationnelle |

---

## ⚙️ Configuration et Exécution

### Prérequis

| Prérequis | Version/Détail |
|-----------|----------------|
| Java | JDK 17+ |
| Maven | 3.8+ |
| Chrome | Version récente |
| Backend | Démarré sur port 8080 |
| Frontend | Démarré sur port 3000 |

### Commandes d'Exécution

```bash
# Se placer dans le répertoire backend
cd /Users/hasna/Desktop/Projet_PFA_Version_Finale/System_Alert_Clinique-main/System_Alert_Clinique-main/alert_clinique_back_end/alert-system

# Exécuter TOUS les tests Selenium
mvn test -Dtest="com.example.alertsystem.selenium.*"

# Exécuter un test spécifique
mvn test -Dtest=AdminLoginTest

# Exécuter avec navigateur visible pendant 60 secondes (debug)
mvn test -Dtest=AdminLoginTest -DholdSeconds=60

# Mode headless (sans interface graphique - pour CI/CD)
# Décommenter dans le code : options.addArguments("--headless=new", "--disable-gpu");
```

---

## 📈 Matrice de Traçabilité

| Fonctionnalité | Scénarios Couverts |
|----------------|-------------------|
| Authentification | SC-02, SC-03 |
| Navigation | SC-01, SC-04 |
| Dashboard | SC-05 |
| Gestion Alertes | SC-06 |
| Gestion Médecins | SC-07 |
| Gestion Patients | SC-08 |

---

## 📁 Structure des Fichiers de Test

```
alert-system/
└── src/
    └── test/
        └── java/
            └── com/
                └── example/
                    └── alertsystem/
                        └── selenium/
                            ├── AdminLoginTest.java      # 4 tests
                            ├── AdminNavigationTest.java # 5 tests
                            ├── AlertesPresenceTest.java # 1 test
                            ├── DashboardStatsTest.java  # 6 tests
                            ├── HomeSmokeTest.java       # 1 test
                            ├── LoginTest.java           # 1 test
                            ├── MedecinsListTest.java    # 1 test
                            └── PatientsSearchTest.java  # 1 test
```

---

## ✅ Critères d'Acceptation

- [ ] Tous les tests passent en local
- [ ] Les tests fonctionnent en mode headless
- [ ] Temps d'exécution < 2 minutes pour l'ensemble
- [ ] Aucun test flaky (intermittent)

---

## 📝 Notes

- Les tests utilisent **WebDriverWait** avec timeout de 20 secondes
- Le paramètre `-DholdSeconds=N` permet de garder le navigateur ouvert N secondes pour debug
- ChromeDriver est géré automatiquement par **WebDriverManager**
