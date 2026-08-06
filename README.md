# digital-hygiene-helper

[Czech Version Below](#cz-digital-hygiene-helper)

`digital-hygiene-helper` is an open-source Android application designed to help users track and improve their digital habits. It monitors screen time, notifications, and device unlock events, offering unobtrusive ways to block distracting apps based on customizable daily limits, time slots, and physical locations.

## Key Features
- **Minimalist Design:** Clean UI built entirely with Jetpack Compose, designed to respect user focus.
- **Unobtrusive Operation:** No spammy notification alerts; background logs are visual-only.
- **Usage Statistics:** Live charts of daily screen time, notification counts, and total phone unlocks.
- **Flexible Lock Methods:** Block applications via custom Time-Locks, Daily Limit timers, or Location boundaries.
- **Challenge Verification:** Locked applications can be secured using a numerical **PIN code** or **Email verification**, preventing accidental bypasses.
- **Smart suggestions:** Analyzes high usage trends and suggests relevant, customizable block rules automatically.
- **Fully Open-source:** Licensed under the MIT License.

---

## CZ: digital-hygiene-helper

`digital-hygiene-helper` je open-source aplikace pro systém Android, která uživatelům pomáhá sledovat a zlepšovat jejich digitální návyky. Monitoruje čas u obrazovky, počet obdržených notifikací a odemknutí telefonu. Umožňuje diskrétně blokovat vyrušující aplikace na základě denních limitů, časových oken a fyzického místa.

## Hlavní funkce
- **Čistý a minimalistický design:** Moderní rozhraní postavené na technologii Jetpack Compose, které zbytečně nerozptyluje uživatele.
- **Žádné bombardování upozorněními:** Aplikace neobtěžuje uživatele neustálými notifikacemi; veškeré logování probíhá tiše na pozadí.
- **Statistiky používání:** Přehledný dashboard s časem stráveným v aplikacích, počtem obdržených notifikací a celkovým počtem odemknutí telefonu za den.
- **Možnosti blokace:**
  - **Časový zámek** (např. zákaz sociálních sítí od 22:00 do 06:00)
  - **Denní časový limit** (po vypršení nastaveného času se aplikace do konce dne vypne)
  - **Místní zámek** (blokace aplikací na určeném místě, např. v práci či škole)
- **Ochrana a nouzové odemčení:** Blokování je možné zajistit čtyřmístným **PIN kódem** nebo **Emailovým schválením**, aby se zabránilo impulzivnímu vypínání pravidel.
- **Inteligentní doporučení:** Aplikace analyzuje používání telefonu a automaticky navrhuje užitečná blokování pro lepší digitální hygienu.
- **Plně open-source:** Šířeno pod licencí MIT.

---

## Architecture & Under the hood

The application is structured into standard Android modern architecture components:
- **Room Database:** Stores rules (`BlockRule`), daily usage timers (`AppUsageRecord`), notification metrics (`NotificationRecord`), and screen unlocks (`UnlockRecord`).
- **BroadcastReceiver (`UnlockReceiver`):** Intercepts `Intent.ACTION_USER_PRESENT` to log device unlock events securely.
- **NotificationListenerService (`NotificationMonitorService`):** Captures incoming notification triggers to analyze and suggest improvements.
- **AccessibilityService (`AppLockAccessibilityService`):** Fast, lightweight background tracking that securely intercepts foreground launches of blocked packages, overlaying the custom `LockScreenActivity` to request the user's PIN/email challenge when active.
- **UI Framework:** Powered by Material 3 Jetpack Compose.

## Permissions Required
For full functionality, the application needs the following system permissions:
1. **Usage Stats Access (`PACKAGE_USAGE_STATS`)**: To calculate exact foreground minutes of specified target apps.
2. **Accessibility Service (`BIND_ACCESSIBILITY_SERVICE`)**: To safely monitor when blocked apps are opened.
3. **Notification Access (`BIND_NOTIFICATION_LISTENER_SERVICE`)**: To log notification frequencies.
4. **Location Permissions (`ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`)**: For place-based app blocking.

---

## Build and Compilation Instructions / Návod k sestavení

The project uses Kotlin Gradle DSL and requires JDK 21.

To compile and assemble the debug APK:
```bash
./gradlew assembleDebug
```

To run local unit tests:
```bash
./gradlew test
```
