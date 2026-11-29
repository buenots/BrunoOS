# BrunoOS — Sempre com você.
Launcher Android nativo (Kotlin + Android Views, zero libs) para projetores/TVs.

## Gerar o APK de debug
- Android Studio: abrir a pasta > Build > Build APK(s)
- Linha de comando: `gradle assembleDebug` (Gradle 8.5, JDK 17) → `app/build/outputs/apk/debug/`
- Sem PC: suba no GitHub; a Action `Build APK` gera o artefato `BrunoOS-debug-apk`.

## Onde mexer
- `applications/AppCatalog.kt`: pacotes e cores de cada app de streaming
- `theme/Palette.kt`: cores de destaque
- `launcher/HomeActivity.kt`: tela inicial / `settings/SettingsActivity.kt`: configurações
