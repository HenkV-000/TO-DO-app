# TO-DO-app

Een native Android to-do app waarin je acties per categorie groepeert en op prioriteit sorteert door ze te verslepen. Alle data staat lokaal op het toestel in een SQLite-database (via Room); er is geen server of account nodig.

## Kenmerken

- **Categorieën als tabjes**: maak zelf categorieën aan (plus-knop naast de tabs) en schakel ertussen. Een categorie verwijderen gooit ook de bijbehorende acties weg (na bevestiging).
- **Acties beheren**: toevoegen via het invoerveld onderin en afvinken met de checkbox. Via het menu **⋮** op een actieregel wijzig je de omschrijving of verwijder je de actie.
- **Details per actie**: tik op een actie om een meerregelig detailvenster te openen. Als een actie details heeft, verschijnt een klein blad-/documenticoon op de regel. Lege details verwijderen het icoon weer.
- **Prioritiseren door te verslepen**: sleep een actie met het handvat (≡) aan de rechterkant omhoog of omlaag. De volgorde wordt direct in de database opgeslagen.
- **Perkamentlook**: warme perkamentkleuren en een goed leesbaar serif-lettertype, met een aparte donkerachtergrondvariant voor systeemdonkermodus.
- **Backup en restore**: via het algemene menu (⋮) exporteer je alle categorieën, acties en details naar een JSON-bestand. Met "Backup terugzetten" lees je zo'n bestand weer in (dit vervangt de huidige data). Oude back-ups zonder details blijven bruikbaar.
- **Android Auto Backup**: `allowBackup` staat aan, dus Android kan de app-data ook automatisch meenemen in de systeem-backup van het toestel.

## Techniek

- Kotlin, Jetpack Compose (Material 3) voor de UI
- Room (SQLite) voor lokale opslag; de database staat in het privé-opslaggebied van de app (`todo.db`)
- Databaseversie 2 met een migratie die bestaande acties behoudt en het veld `details` toevoegt
- ViewModel + StateFlow; backup/export via `org.json` en de Storage Access Framework-bestandskiezer
- Minimaal Android 8.0 (API 26), compile/target SDK 35

## Bouwen en installeren

Vereist: JDK 17 en een Android SDK met platform 35 (of gebruik een recente Android Studio-versie, die dit zelf regelt).

```bash
# Debug-APK bouwen
./gradlew assembleDebug

# APK staat daarna hier:
# app/build/outputs/apk/debug/app-debug.apk

# Installeren op een verbonden telefoon (of emulator)
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

In Android Studio: open de projectmap, wacht tot de Gradle-sync klaar is en druk op Run.

De unit tests voor de backup-logica draai je met:

```bash
./gradlew testDebugUnitTest
```

## Projectstructuur

```
app/src/main/java/com/henkv/todo/
├── MainActivity.kt            # entry point
├── data/
│   ├── CategoryEntity.kt      # categorietabel
│   ├── TodoEntity.kt          # actietabel met omschrijving en details
│   ├── TodoDao.kt             # queries
│   ├── AppDatabase.kt         # Room-database, singleton en migraties
│   └── BackupCodec.kt         # JSON export/import
└── ui/
    ├── TodoViewModel.kt       # state en logica
    ├── TodoScreen.kt          # tabs, lijst, drag-and-drop, dialogs, backup-menu
    └── theme/                 # perkamentkleuren en serif-typografie
```

## Backup-formaat

Het JSON-bestand heeft deze vorm:

```json
{
  "version": 2,
  "categories": [{"id": 1, "name": "Algemeen", "sortOrder": 0}],
  "todos": [{
    "id": 1,
    "categoryId": 1,
    "title": "Boodschappen",
    "details": "Melk en brood\nMaar ook koffie",
    "isDone": false,
    "sortOrder": 0,
    "createdAt": 1730000000000
  }]
}
```

Hierdoor is een backup ook buiten de app om leesbaar en te bewerken. Bij het inlezen van versie 1 wordt een ontbrekend veld `details` als lege tekst behandeld.
