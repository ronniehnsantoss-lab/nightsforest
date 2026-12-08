# 99 Nights in the Forest (nightsforest) — ETAPAS 1 + 2

Forge 1.20.1 (47.3.0) · Java 17 · Mojang mappings · pacote `com.seuusuario.nightsforest`

## Como usar
1. Baixe o MDK oficial do Forge 1.20.1-47.3.0 (ele traz `gradlew` + `gradle/wrapper`).
2. Copie para dentro dele: `src/`, `build.gradle`, `gradle.properties`, `settings.gradle` (substituindo os existentes).
3. Se renomear o pacote `com.seuusuario.nightsforest`, renomeie as pastas e faca find/replace em todos os .java.
4. `./gradlew genIntellijRuns` (ou `genEclipseRuns`) e depois `./gradlew runClient`.

## Teste rapido (cheat)
- `/nightsforest set 2` -> a proxima noite vira Noite 3 e dispara o ataque
- `/nightsforest raid`  -> spawna cultistas agora
- `/nightsforest get | reset`
- Craft da Fogueira da Floresta: 3 toras + 2 gravetos + 1 carvao. Clique direito com tora/tabua/carvao para abastecer.
- Ovos de spawn na aba criativa "99 Nights in the Forest".

## Placeholders
As texturas em `assets/nightsforest/textures` sao placeholders gerados por script (cores lisas).
Substitua pelos seus PNGs mantendo o layout UV (64x64) descrito nos modelos.

## Aliados (todos estendem AbstractForestAlly)
| Aliado | Doma com | Habilidade | Spawn |
|---|---|---|---|
| Cervo | maca, maca dourada, bagas, cenoura | patrulha a fogueira, defende o dono | florestas |
| Coruja | carnes | voa, avisa inimigos com som + Brilho, ataca cultistas a noite | florestas / neve |
| Carneiro | trigo, fardo de feno, maca dourada | investida (charge) com repulsao alta | montanhas / florestas |
| Morcego | bagas, bagas brilhantes | Visao Noturna ao dono, distrai inimigos no escuro | cavernas |
| Gato | peixes, frango, coelho | salto (pounce), repele creepers e cultistas | selvas |

Bandagem doma qualquer aliado e cura 8 de vida. Fogueira acesa regenera aliados proximos.

## Gerar o .jar
**Local:** com JDK 17 e Gradle 8.1.1 (ou o `gradlew` do MDK): `gradle build` -> `build/libs/nightsforest-0.1.0.jar`
(o jar ja sai reobfuscado; coloque em `.minecraft/mods` com Forge 1.20.1-47.x).

**GitHub Actions:** suba este projeto para um repositorio; o workflow `.github/workflows/build.yml`
compila sozinho e publica o jar em *Actions -> (execucao) -> Artifacts -> nightsforest-jar*.
