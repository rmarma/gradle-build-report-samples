# Gradle - получение информации о сборке

Здесь показаны примеры того, как Gradle позволяет получать информацию о сборке. Актуально для Gradle 9.0.0.

## Tooling api

В проекте [gradle-tooling-api-sample](gradle-tooling-api-sample) показано, как можно получить информацию о сборке через [Tooling API](https://docs.gradle.org/9.0.0/userguide/tooling_api.html).

Запустить пример:
- Открыть [gradle-build-report-samples](.);
- Собрать `./gradlew :gradle-tooling-api-sample:installDist`;
- Запустить `./gradle-tooling-api-sample/build/install/gradle-tooling-api-sample/bin/gradle-tooling-api-sample ./`.

В окне терминала отобразятся события сборки с детальной информацией по задачам.

## Plugin public api

В проекте [gradle-plugin-public-api-sample](gradle-plugin-public-api-sample) показан пример плагина,
который использует публичный api для получения данных о сборке.

Запустить пример:
- Выполнить команду: `./gradlew :gradle-plugin-public-api-sample:sample-project:build`.

В окне терминала отобразятся события сборки с детальной информацией по задачам.

## Plugin internal api

В проекте [gradle-plugin-internal-api-sample](gradle-plugin-internal-api-sample) показан пример плагина,
который использует недокументированный api для получения данных о сборке.

Запустить пример:
- Выполнить команду: `./gradlew :gradle-plugin-internal-api-sample:sample-project:build`.

В окне терминала отобразятся события сборки с детальной информацией по задачам.
