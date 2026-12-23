# TACZ x Portals (Forge et Fabric 1.20.1)

## Compiler sur GitHub
Chaque push lance le workflow **build** (onglet **Actions**). Il produit deux artefacts : **taczportals-forge** et **taczportals-fabric**, à mettre dans `mods/`, serveur et client.

## Compiler en local
- Forge (JDK 17) : `./gradlew build`, jar dans `build/libs/`.
- Fabric (Gradle 8.14, JDK 21) : `gradle -p fabric build`, jar dans `fabric/build/libs/`.

## Requis en jeu
- Forge : TACZ, Immersive Portals for Forge.
- Fabric : Fabric API, TaCZ: Refabricated, Immersive Portals.
- Portal Gun est facultatif (sur Fabric : celui d'iPortalTeam).

## À tester
- Deux portails de portal gun sur des murs : tirer sur l'un, la balle sort de l'autre sans impact derrière.
- Un mob devant le portail de sortie prend des dégâts.
- Portail du Nether : la balle touche un mob de l'autre côté.
- Portails face à face : pas de blocage du serveur.
- Portail de portal gun non lié : la balle tape le mur.
- Viser un portail au portal gun et tirer : aucun portail n’est posé de l’autre côté.
- Recharger en restant devant ou dans un portail : le rechargement se termine.
