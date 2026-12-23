# TACZ x Portals (Forge 1.20.1)

## Compiler sur GitHub
1. Créer un dépôt vide, puis dans ce dossier :
   `git init -b main && git add . && git commit -m init && git remote add origin URL_DU_DEPOT && git push -u origin main`
2. Onglet **Actions** > run **build** > télécharger l'artefact **taczportals** (un zip contenant le jar).
3. Mettre le jar dans `mods/` du serveur. Les joueurs n’en ont pas besoin (en solo : dans le `mods/` du jeu). Sans lui côté client, la traînée des balles ne traverse pas les portails à l’écran.

## Compiler en local (JDK 17)
`./gradlew build` (Windows : `gradlew.bat build`), le jar est dans `build/libs/`.

Requis en jeu : TACZ, Immersive Portals for Forge. Portal Gun est facultatif (ses portails sont des portails Immersive Portals).

## À tester
- Deux portails de portal gun sur des murs : tirer sur l'un, la balle sort de l'autre sans impact derrière.
- Un mob devant le portail de sortie prend des dégâts.
- Portail du Nether : la balle touche un mob de l'autre côté.
- Portails face à face : pas de blocage du serveur.
- Portail de portal gun non lié : la balle tape le mur.
- Viser un portail au portal gun et tirer : aucun portail n’est posé de l’autre côté.
- Recharger en restant devant ou dans un portail : le rechargement se termine.
