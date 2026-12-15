![KupuProxy — Telegram MTProto для Android, Windows, Linux и macOS](docs/kupu.png)

<div align="center">

[![Android CI](https://github.com/Kirillka645/KupuProxy/actions/workflows/android.yml/badge.svg)](https://github.com/Kirillka645/KupuProxy/actions/workflows/android.yml)
[![Desktop CI](https://github.com/Kirillka645/KupuProxy/actions/workflows/desktop.yml/badge.svg)](https://github.com/Kirillka645/KupuProxy/actions/workflows/desktop.yml)
[![Загрузки](https://img.shields.io/github/downloads/Kirillka645/KupuProxy/total?color=137d72&label=downloads)](https://github.com/Kirillka645/KupuProxy/releases)
[![MIT](https://img.shields.io/badge/license-MIT-137d72)](LICENSE)

**[Скачать](#скачать)　·　[Как пользоваться](#как-пользоваться)　·　[Telegram](https://t.me/KupuProxy)　·　[Сборка](#сборка)　·　[English](#english)**

</div>

# KupuProxy

Найдите прокси для Telegram в своей сети. KupuProxy проверяет соединение, показывает задержку и передаёт выбранный адрес в Telegram. Можно сохранить несколько вариантов для Wi-Fi и мобильного интернета.

## Скачать

| Платформа | Версия | Как запустить |
| :--- | :--- | :--- |
| **Android 7+** | [Скачать APK • 1.5.0.0 Preview](https://github.com/Kirillka645/KupuProxy/releases/download/v1.5.0.0/KupuProxy-Preview-v1.5.0.0.apk) | Устанавливается рядом со стабильной версией |
| **Android 7+** | [Стабильный APK • 1.4.0.4](https://github.com/Kirillka645/KupuProxy/releases/download/v1.4.0.4/KupuProxy-v1.4.0.4.apk) | Откройте APK на телефоне |
| **Windows x64** | [Desktop • 1.5.0.0](https://github.com/Kirillka645/KupuProxy/releases/tag/v1.5.0.0) | Распакуйте ZIP и откройте `KupuProxy.exe`. Для JAR нужна Java 17 |
| **Linux и macOS** | [Все выпуски](https://github.com/Kirillka645/KupuProxy/releases) | Выберите DEB или архив для Linux, DMG для macOS |

> [!NOTE]
> Preview подписана отдельным отладочным сертификатом. У неё собственные настройки и избранное. Для обновления поверх 1.4.0.4 необходим прежний ключ подписи. Не удаляйте стабильную версию.

## Что изменилось в 1.5

- **Обзор сети.** На одном экране собраны результаты проверки, задержка и статистика трафика.
- **Источники.** [0xRadikal](https://github.com/0xRadikal/Free-Telegram-Proxy) и [tgmtproxy](https://github.com/tgmtproxy/telegram-mtproto-proxy-list) добавлены в сводный список. Зеркало обновляется через [GitHub Actions](https://github.com/Kirillka645/KupuProxy/actions/workflows/mirror-proxy-feeds.yml).
- **Оформление.** Светлая и тёмная темы, более заметная активная вкладка и новая панель запуска проверки.

[Подробнее о выпуске →](RELEASE_NOTES_1.5.0.0.md)

## Как пользоваться

1. Установите APK из раздела [Releases](https://github.com/Kirillka645/KupuProxy/releases).
2. Выберите профиль сети: Auto, Wi-Fi или LTE.
3. Выберите глубину сканирования.
4. Нажмите кнопку запуска сканирования.
5. Подключите найденный прокси или добавьте его в избранное.

Быстрый режим подходит для ежедневного использования. Полный режим проверяет весь собранный список и поэтому занимает больше времени.

## Обновления

**Android.** Проверка доступна в настройках и при запуске. При включённой фоновой проверке Android планирует её каждые шесть часов при наличии сети. Время зависит от энергосбережения. Перед установкой приложение сверяет APK с данными релиза и сертификатом установленной версии.

**Desktop.** Откройте настройки и запустите проверку вручную или включите её при старте. Приложение сверяет версию с манифестом и предлагает открыть страницу загрузки. Установка выполняется вручную.

## Безопасность и приватность

- нет рекламных SDK, аналитики и трекеров;
- подключение выполняется через установленный Telegram-клиент;
- KupuProxy независимо перепроверяет полученные MTProto-прокси;
- пользовательские источники принимаются только по HTTPS и проходят проверку URL;
- APK обновления сверяется по версии, имени пакета, сертификату и SHA-256.

Публичные прокси принадлежат сторонним операторам. Не используйте их для передачи чувствительной информации и не считайте прокси заменой сквозного шифрования.

## Источники

В агрегатор входят публичные фиды SoliSpirit, shablin, Dubblebyte, SurfboardV2ray, Argh94 и другие источники из `sources_manifest.json`. Данные источников дедуплицируются, после чего приложение выполняет собственную проверку доступности.

## exteraGram plugin

Плагин находится в [`exteragram/kupu_proxy.plugin`](exteragram/kupu_proxy.plugin). Инструкция: [`exteragram/README.md`](exteragram/README.md).

Команды: `.kupu scan`, `.kupu chat`, `.kupu auto`, `.kupu update`.

## Сборка

Требования: **JDK 17** и Android SDK 35. Gradle 8.9 и AGP 8.7 не принимают JDK 21+ —
сборка падает на разборе, поэтому версия JVM задаётся явно:

```bash
export JAVA_HOME=/path/to/jdk-17
```

### Android (APK)

```bash
# Проверки + debug APK
./gradlew testDebugUnitTest lintDebug assembleDebug

# Release APK (нужен подписанный ключ в ~/.android/debug.keystore или в secrets CI)
./gradlew assembleRelease

# Готовый файл
# app/build/outputs/apk/release/app-release.apk
```

### Desktop (Windows / Linux / macOS)

Сборка идёт через Compose Multiplatform и `jpackage` из JDK 17.

```bash
# Запускаемый uber-jar для текущей ОС
./gradlew :desktop:packageUberJarForCurrentOS
# desktop/build/compose/jars/KupuProxy-<os>-<version>.jar
java -jar desktop/build/compose/jars/KupuProxy-windows-x64-1.5.0.jar

# Windows: установщик .msi
./gradlew :desktop:packageMsi
# desktop/build/compose/binaries/main/msi/KupuProxy-1.5.0.msi

# Windows: portable-версия без установщика
./gradlew :desktop:createDistributable
# desktop/build/compose/binaries/main/app/KupuProxy/KupuProxy.exe

# Linux: .deb
./gradlew :desktop:packageDeb
# desktop/build/compose/binaries/main/deb/kupuproxy_1.5.0-1_amd64.deb

# Linux: portable .tar.gz (из portable-образа)
./gradlew :desktop:createDistributable
tar -czf KupuProxy-Desktop-linux-x64.tar.gz -C desktop/build/compose/binaries/main/app KupuProxy

# macOS: .dmg
./gradlew :desktop:packageDmg
# desktop/build/compose/binaries/main/dmg/KupuProxy-1.5.0.dmg
```

> `jpackage` требует версию в формате `MAJOR.MINOR.BUILD`, поэтому «маркетинговая» версия
> `1.5.0.0` упаковывается как `1.5.0` (последняя цифра становится BUILD, чтобы номер рос
> от релиза к релизу). Полная версия показывается в заголовке окна и в трее.

> Сборка `.msi` дополнительно требует **WiX Toolset 3.x** — он нужен `jpackage` на Windows.
> Остальные форматы (`.deb`, `.dmg`, portable, `.tar.gz`) собираются без него.
> Portable-сборка и на Windows, и на Linux — `createDistributable`
> (`packageDistributionForCurrentOS` на Linux собирает тот же `.deb`).

Запуск сразу на нужном разделе:

```bash
java -jar KupuProxy-Desktop-1.5.0.0.jar --tab=proxies
java -jar KupuProxy-Desktop-1.5.0.0.jar --tray      # стартовать свёрнутым в трей
```

### Обновление манифеста автообновления

Манифест содержит размер и SHA-256 **реально выпущенного** APK, поэтому заполняется после
сборки, а не вручную:

```bash
./gradlew assembleRelease
pwsh tools/release/update-manifest.ps1 \
  -ApkPath app/build/outputs/apk/release/app-release.apk \
  -Version 1.5.0.0 \
  -Changelog "Краткое описание релиза."
```

### Основные каталоги

```text
app/         Android-приложение (Kotlin, Jetpack Compose, Material 3)
shared/      общий код для Android и десктопа:
             модель прокси, парсер, проверка MTProto/SOCKS5/HTTP/WEB, токены оформления
desktop/     десктоп-клиент (Compose Multiplatform, трей, автозапуск, статистика)
proxy-feeds/ зеркала публичных списков прокси
tools/       служебные скрипты релиза
```

Внутри `app`:

```text
core/       константы и общие утилиты
domain/     источники и агрегатор
data/       сеть, Room, DataStore и экспорт
ui/         Jetpack Compose и Material 3
work/       фоновые проверки и обновления
```

## English

KupuProxy checks Telegram proxies on your network, compares latency and opens the selected proxy in Telegram. [Download Desktop](https://github.com/Kirillka645/KupuProxy/releases/latest) or get the [stable Android build](https://github.com/Kirillka645/KupuProxy/releases/tag/v1.4.0.4). Public proxies are run by third parties.

## License

[MIT](LICENSE)
