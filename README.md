# CheatMenu Tracker (Fabric, Minecraft 26.4)

Mod kliencki: tracker graczy z menu pod klawiszem **P**.

## Funkcje
- **Tracery** - linie od celownika do każdego gracza (widoczne przez ściany), ramka i podpis (nick + dystans), gdy gracz jest na ekranie. Gdy gracz jest poza ekranem lub za plecami, linia wskazuje jego kierunek przy krawędzi. Kolor zależy od dystansu: czerwony (<20), żółty (<50), zielony (dalej).
- **Lista na ekranie** - gracze w zasięgu, od najbliższego: nick, dystans, kierunek świata (N, NE, E...).
- **Koordynaty** na liście (opcjonalnie).
- **Zasięg** śledzenia 16-256 bloków.
- Klawisz **P** otwiera i zamyka menu (zmiana: Opcje > Sterowanie > CheatMenu).

## Budowanie
Wymagania: **Java 25** (Minecraft 26.x wymaga Javy 25).

```
./gradlew build        # Linux / macOS
gradlew.bat build      # Windows
```

Gotowy plik: `build/libs/cheatmenu-tracker-1.0.0.jar`. Wrzuć go do folderu `mods` razem z:
- Fabric Loader 0.20.1+ dla Minecrafta 26.4
- Fabric API dla 26.4

Do edycji w IDE: IntelliJ IDEA 2025.3 lub nowsza, otwórz folder jako projekt Gradle.

## Uwagi
- Wersje zależności są w `gradle.properties`. Jeśli Gradle zgłosi, że którejś nie ma, sprawdź aktualne na https://fabricmc.net/develop i podmień (zwłaszcza `loom_version` i `fabric_api_version`).
- Minecraft 26.x nie ma obfuskacji ani mappingów Yarn, kod używa oficjalnych nazw Mojanga.
- Tracery działają na podstawie pozycji i kąta patrzenia gracza, więc w trzeciej osobie lub przy zmianie FOV (np. sprint, efekty) linie mogą być lekko przesunięte.
- Na serwerach multiplayer używanie takich modów może być zabronione regulaminem.
