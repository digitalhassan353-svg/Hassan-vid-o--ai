# HASSAN VIDEO AI — prototype Android

Ce dépôt contient le squelette initial d'une application Android native en Kotlin et Jetpack Compose.

## Compiler l'APK
Le workflow GitHub Actions `.github/workflows/build-apk.yml` lance une compilation à chaque push sur `main` ou `master`, ou manuellement depuis l'onglet Actions.

Après compilation : ouvrir l'exécution du workflow puis télécharger l'artifact `hassan-video-ai-debug-apk`.

## État du prototype
Cette version fournit l'ossature de l'application, un écran d'accueil, des pages de démonstration et un sélecteur français/haoussa. Elle ne contient pas encore le moteur de montage, l'import de médias, l'authentification réelle, les services IA ou la sauvegarde en ligne.

Ne jamais placer de clé API secrète dans l'application Android.
