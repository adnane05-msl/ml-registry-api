# ML Registry API

API REST Spring Boot 4.2.1 pour gérer des utilisateurs, des modèles ML, leurs tags et leurs évaluations. Le projet utilise Java 21, Maven Wrapper et MySQL 8.

## IntelliJ IDEA

Importer le `pom.xml`, sélectionner un JDK 21 et configurer `DB_PASSWORD` dans la configuration d'exécution. La configuration par défaut attend MySQL sur `localhost:3306`. Pour une autre instance, définir `SPRING_DATASOURCE_URL` et `SPRING_DATASOURCE_USERNAME`. Exécuter `MlRegistryApiApplication` ou `./mvnw spring-boot:run` (Windows : `./mvnw.cmd spring-boot:run`).

## Construction et validation Docker

Avec MySQL disponible et ces mêmes variables exportées, exécuter `./mvnw.cmd -B -ntp verify`. Copier `.env.example` vers `.env` et renseigner deux mots de passe forts distincts pour une **nouvelle** base Compose. Garder les mêmes secrets pour le volume existant. Une modification des secrets Compose seule ne change pas les comptes déjà initialisés.

```powershell
docker build --pull -t ml-registry-api:local .
docker compose up -d --wait --wait-timeout 180
docker compose ps
curl.exe -fsS http://127.0.0.1:8080/
curl.exe -fsS "http://127.0.0.1:8080/users?limit=1"
```

MySQL est joignable seulement sur le réseau Compose. L'API utilise un compte MySQL dédié. Le port de l'API est lié à la boucle locale. Le volume nommé préserve la base après recréation des conteneurs. Pour arrêter la pile en conservant les données, utiliser `docker compose stop`.

Pour vérifier les 19 routes et la persistance, utiliser PowerShell 7. Exporter les deux mots de passe dans la session, définir `API_IMAGE=ml-registry-api:local` et lancer `pwsh -File scripts/test-compose.ps1`. Le script utilise la pile distincte `ml-registry-validation`, sur le port 18081. Il recrée les deux conteneurs de validation, vérifie les enregistrements créés par le test, puis les supprime.

## GitHub Actions

Une pull request vers `main` exécute le build sur un runner GitHub. Chaque push sur `main` exécute les trois jobs.

| Job | Fonction |
| --- | --- |
| Build | Java 21, MySQL isolé, Maven verify, transfert du JAR vérifié |
| Packaging | Construction à partir du JAR vérifié, publication GHCR avec le SHA Git, transmission du digest |
| Deployment | Récupération de l'image par digest, démarrage Compose et vérifications HTTP, dont une lecture MySQL |

Le déploiement exige une VM Linux x64 dédiée et persistante avec Docker Engine, Docker Compose, curl et jq. Configurer le runner du dépôt avec le label `ml-registry-deploy`, dans un environnement isolé des machines personnelles et des autres services. Utiliser une machine sans identifiants personnels ni partages avec l'hôte. Sur ce dépôt public, limiter l'exécution des workflows soumis par des contributeurs externes aux révisions contrôlées par les mainteneurs. Protéger `main` et limiter les déploiements de l'environnement `production` à `main`.

Définir les secrets `DB_PASSWORD` et `MYSQL_ROOT_PASSWORD` dans `production` (ou secrets du dépôt si les secrets d'environnement sont indisponibles) et facultativement la variable `API_PORT`. Vérifier que le package GHCR autorise le dépôt à publier et à lire. L'API se vérifie sur la VM à `http://127.0.0.1:8080/`, ou au port configuré. Le runner conserve le projet Compose `ml-registry` et son volume entre les exécutions.

## Démonstration du déploiement continu

Après le premier déploiement réussi, conserver la réponse GET / et le digest affichés dans Actions. Modifier le message de `HomeController` dans une seconde pull request. Une fois intégrée à `main`, comparer le SHA, le digest et la nouvelle réponse consignés dans le job Deployment. Les résultats de Docker Desktop démontrent uniquement l'exécution locale.
