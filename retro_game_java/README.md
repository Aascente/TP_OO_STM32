# Retro Game Java

Trois jeux rétro en Java (Swing) : Pong, Space Invaders et Snake.

## Lancer les jeux

Il faut un JDK et `make`. Depuis ce dossier :

```bash
make          # compile si besoin, puis ouvre le menu des jeux
make build    # compile seulement
make rebuild  # recompile tout
make clean    # supprime build/
make docs     # génère la Javadoc dans docs/
```

## Commandes

| Touche | Action |
| :--- | :--- |
| Flèches gauche / droite | Déplacer la raquette, le vaisseau ou le serpent |
| Flèches haut / bas | Diriger le serpent (Snake) |
| Espace | Tirer (Space Invaders), pause / reprise (Pong et Snake) |
| P | Pause / reprise |
| R | Recommencer après une partie gagnée ou perdue |

## Organisation

- `src/Main.java` : point d'entrée
- `src/common/` : classes communes (`Game`, `Entity`, `View`, `Controller`, `Observer`, `GameFactory`)
- `src/pong/`, `src/spaceinvaders/`, `src/snake/` : les trois jeux
- `assets/` : images des jeux
- `tools/` : programmes qui génèrent les images orientées du serpent, à lancer depuis ce dossier, par exemple `java tools/GenerateSnakeImages.java`
