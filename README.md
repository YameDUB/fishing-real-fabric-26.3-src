# Fishing Real (Fabric 26.3)

## Как получить готовый .jar

### Способ 1: Через GitHub Actions (без установки Java и Gradle)
1. Создайте новый репозиторий на GitHub и загрузите туда файлы из этого архива.
2. Проверьте актуальные версии `yarn_mappings`, `loader_version` и `fabric_version` в `gradle.properties` на https://fabricmc.net/develop/
3. Откройте вкладку **Actions** -> выберите запуск **Build Fabric Mod** -> скачайте артефакт `fishing-real-mod` (внутри будет готовый `.jar`).

### Способ 2: Локально
1. Установите JDK 21 и Gradle.
2. В корневой папке проекта выполните `gradle build`.
3. Готовый файл появится в `build/libs/fishing-real-1.0.0.jar`.
