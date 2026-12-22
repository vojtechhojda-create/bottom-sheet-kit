# dropr-sheet-kit

Vlastní lehký modul spodního panelu pro **Dropr** (`minSdk = 33`, Android 13+).

## Vlastnosti
- Žádné tlačítko `X` – zavření jen stažením za horní madlo, scrimem, gestem zpět nebo automaticky po dokončení (`DroprSheetFocus.Completed`).
- Dynamické barvy systému (`dynamicDarkColorScheme` / `dynamicLightColorScheme`) bez fallbacků na starší Android.
- Pravidlo jedné hlavní věci (`Single-Focus`): `Searching`, `Devices`, `QrOnly`, `Completed`.
- Plynulé přechody přes `AnimatedContent` a pulzující radar v `SearchingRadarAnimation`.
