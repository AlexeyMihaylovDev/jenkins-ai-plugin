# Проверка установки плагина AI Console Analyzer

## 📋 Анализ логов

Из предоставленных логов видно:

```
2025-11-14 00:41:26 Starting the installation of ai-console-analyzer on behalf of admin
2025-11-14 00:41:26 Downloading ai-console-analyzer
```

**Статус:** Установка началась, но логи обрываются. Нужно проверить, завершилась ли установка успешно.

## 🔍 Что нужно проверить

### 1. Проверьте логи после момента установки

Нужно увидеть логи **после** строки `Downloading ai-console-analyzer`. Ищите:
- `Installation successful: ai-console-analyzer` - установка успешна
- `Installation failed` - установка не удалась
- `ERROR` или `Exception` - ошибки при установке

### 2. Проверьте статус плагина в Jenkins UI

1. Откройте Jenkins
2. Перейдите в **Manage Jenkins → Manage Plugins → Installed**
3. Найдите "AI Console Analyzer"
4. Проверьте статус:
   - ✅ **Enabled** - плагин установлен и активен
   - ⚠️ **Disabled** - плагин установлен, но отключен
   - ❌ Плагин отсутствует - установка не завершилась

### 3. Проверьте логи на ошибки загрузки

После установки плагина Jenkins должен его загрузить. Ищите в логах:
- `Failed to load plugin ai-console-analyzer`
- `ClassNotFoundException`
- `NoClassDefFoundError`
- `Exception` связанные с `com.alexey.plugins.ai_console_analyzer`

## 🐛 Возможные проблемы

### Проблема 1: Установка не завершилась

**Симптомы:**
- В логах нет сообщения об успешной установке
- Плагин отсутствует в списке установленных

**Решение:**
1. Проверьте полные логи Jenkins (после момента установки)
2. Попробуйте установить плагин заново:
   - Удалите старую версию (если есть)
   - Загрузите `target/ai-console-analyzer.hpi` снова
   - Перезапустите Jenkins

### Проблема 2: Плагин установлен, но не загружается

**Симптомы:**
- Плагин виден в списке, но отключен
- Ошибки в логах при загрузке классов

**Решение:**
1. Проверьте логи на ошибки загрузки
2. Убедитесь, что версия Java >= 11
3. Убедитесь, что версия Jenkins >= 2.440.3
4. Попробуйте пересобрать плагин:
   ```bash
   mvn clean package -DskipTests
   ```

### Проблема 3: Ошибки зависимостей

**Симптомы:**
- `ClassNotFoundException` для классов из зависимостей
- `NoClassDefFoundError`

**Решение:**
- Проверьте, что все зависимости правильно указаны в pom.xml
- Убедитесь, что плагин собран с правильными зависимостями

## 📝 Инструкция по проверке

### Шаг 1: Получите полные логи

Покажите логи Jenkins **после** строки:
```
2025-11-14 00:41:26 Downloading ai-console-analyzer
```

Особенно важны строки с:
- `Installation successful` или `Installation failed`
- `ERROR`
- `Exception`
- `Failed to load`

### Шаг 2: Проверьте в Jenkins UI

1. **Manage Jenkins → Manage Plugins → Installed**
   - Есть ли "AI Console Analyzer"?
   - Какой статус (Enabled/Disabled)?

2. **Manage Jenkins → Configure System**
   - Есть ли раздел "AI Console Analyzer"?

3. **Manage Jenkins → System Log**
   - Есть ли ошибки, связанные с плагином?

### Шаг 3: Проверьте файл плагина

Убедитесь, что файл `target/ai-console-analyzer.hpi`:
- Существует
- Имеет размер > 100 KB
- Был создан недавно (после последней сборки)

## 🔧 Команды для диагностики

```bash
# Перейдите в директорию проекта
cd E:\projects\jenkins-ai-plugin

# Проверьте, что файл плагина существует
dir target\ai-console-analyzer.hpi

# Пересоберите плагин (если нужно)
mvn clean package -DskipTests

# Проверьте размер файла
(Get-Item target\ai-console-analyzer.hpi).Length
```

## ✅ Что должно быть в логах при успешной установке

```
INFO    h.model.UpdateCenter$DownloadJob#run: Starting the installation of ai-console-analyzer
INFO    h.m.UpdateCenter$UpdateCenterConfiguration#download: Downloading ai-console-analyzer
INFO    h.model.UpdateCenter$DownloadJob#run: Installation successful: ai-console-analyzer
```

После этого должны быть логи о загрузке плагина:
```
INFO    jenkins.InitReactorRunner$1#onAttained: Started initialization
INFO    jenkins.plugins.InstalledPlugins#loadPlugins: Loading plugin ai-console-analyzer
INFO    jenkins.plugins.InstalledPlugins#loadPlugins: Plugin ai-console-analyzer loaded successfully
```

## 🚨 Если плагин не загружается

Если после установки плагин не загружается, проверьте:

1. **Версия Java:**
   ```bash
   java -version
   ```
   Должна быть >= 11

2. **Версия Jenkins:**
   - Manage Jenkins → System Information
   - Должна быть >= 2.440.3

3. **Логи ошибок:**
   - Ищите `ClassNotFoundException`
   - Ищите `NoClassDefFoundError`
   - Ищите `Exception` в контексте плагина

4. **Пересоберите плагин:**
   ```bash
   mvn clean package -DskipTests
   ```

## 📞 Что нужно предоставить для дальнейшей диагностики

1. **Полные логи после установки** (после строки `Downloading ai-console-analyzer`)
2. **Статус плагина в Jenkins UI** (Enabled/Disabled/отсутствует)
3. **Ошибки из System Log** (если есть)
4. **Версию Java и Jenkins**

