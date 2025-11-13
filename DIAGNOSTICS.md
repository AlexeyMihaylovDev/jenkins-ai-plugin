# Диагностика проблем с Jenkins плагином AI Console Analyzer

## ✅ Проверенные компоненты

### 1. Структура проекта
- ✅ Все Java классы с правильными аннотациями `@Extension`
- ✅ Все Jelly файлы для UI присутствуют
- ✅ pom.xml исправлен (была проблема с тегом `<n>` → `<name>`)
- ✅ Сборка проходит успешно
- ✅ MANIFEST.MF генерируется корректно

### 2. Зарегистрированные Extension'ы
Все следующие Extension'ы правильно индексированы:
- ✅ `AIConsoleAnalyzer` (RunListener)
- ✅ `AIConsoleAnalyzerConfiguration` (GlobalConfiguration)
- ✅ `AIConsoleAnalyzerRootAction` (RootAction)
- ✅ `AIConsoleActionFactory` (TransientActionFactory)
- ✅ `AIConsoleAnnotatorFactory` (ConsoleAnnotatorFactory)

## 🔍 Возможные причины, почему плагин не виден в Jenkins

### Причина 1: Плагин не установлен или установлен неправильно

**Проверка:**
1. Убедитесь, что файл `target/ai-console-analyzer.hpi` существует
2. Проверьте размер файла (должен быть больше 0 байт)
3. Убедитесь, что вы загрузили правильный файл через **Manage Jenkins → Manage Plugins → Advanced → Upload Plugin**

**Решение:**
```bash
# Пересоберите плагин
cd E:\projects\jenkins-ai-plugin
mvn clean package -DskipTests

# Установите плагин:
# 1. Jenkins → Manage Jenkins → Manage Plugins → Advanced
# 2. Upload Plugin → выберите target/ai-console-analyzer.hpi
# 3. Перезапустите Jenkins
```

### Причина 2: Плагин не загружается из-за ошибок при старте

**Проверка:**
1. Проверьте логи Jenkins:
   - Windows: `%JENKINS_HOME%\logs\jenkins.log`
   - Или через Jenkins UI: **Manage Jenkins → System Log**
2. Ищите ошибки, связанные с:
   - `ai-console-analyzer`
   - `com.alexey.plugins.ai_console_analyzer`
   - ClassNotFoundException
   - NoClassDefFoundError

**Типичные ошибки:**
- `ClassNotFoundException` - отсутствует зависимость
- `NoClassDefFoundError` - проблема с версией Java
- `IllegalAccessError` - проблема с доступом к классам

**Решение:**
- Проверьте версию Java (должна быть Java 11 или выше)
- Убедитесь, что все зависимости доступны
- Проверьте совместимость версии Jenkins

### Причина 3: Плагин установлен, но не активен

**Проверка:**
1. Перейдите в **Manage Jenkins → Manage Plugins → Installed**
2. Найдите "AI Console Analyzer"
3. Проверьте статус:
   - ✅ Enabled (включен) - плагин активен
   - ❌ Disabled (отключен) - плагин установлен, но не активен

**Решение:**
- Если плагин отключен, включите его и перезапустите Jenkins

### Причина 4: Проблемы с версией Jenkins

**Проверка:**
- Текущая версия Jenkins в pom.xml: `2.440.3`
- Убедитесь, что ваша версия Jenkins совместима

**Решение:**
Если у вас более старая версия Jenkins, обновите pom.xml:
```xml
<jenkins.version>2.440.3</jenkins.version>
```
Или обновите Jenkins до версии 2.440.3 или выше.

### Причина 5: Плагин виден, но не работает

**Проверка:**
1. Перейдите в **Manage Jenkins → Configure System**
2. Прокрутите вниз - должен быть раздел **"AI Console Analyzer"**
3. Если раздела нет, проверьте логи на ошибки загрузки `AIConsoleAnalyzerConfiguration`

**Решение:**
- Проверьте логи Jenkins
- Убедитесь, что `AIConsoleAnalyzerConfiguration` правильно загружается
- Перезапустите Jenkins

## 🔧 Пошаговая диагностика

### Шаг 1: Проверка сборки
```bash
cd E:\projects\jenkins-ai-plugin
mvn clean package -DskipTests
```
**Ожидаемый результат:** `BUILD SUCCESS`

### Шаг 2: Проверка файла плагина
```bash
# Проверьте, что файл существует и имеет размер > 0
dir target\ai-console-analyzer.hpi
```
**Ожидаемый результат:** Файл существует, размер > 100 KB

### Шаг 3: Установка плагина
1. Jenkins → **Manage Jenkins → Manage Plugins → Advanced**
2. **Upload Plugin** → выберите `target/ai-console-analyzer.hpi`
3. Нажмите **Upload**
4. **Перезапустите Jenkins** (важно!)

### Шаг 4: Проверка установки
1. Jenkins → **Manage Jenkins → Manage Plugins → Installed**
2. Найдите "AI Console Analyzer"
3. Статус должен быть **Enabled**

### Шаг 5: Проверка конфигурации
1. Jenkins → **Manage Jenkins → Configure System**
2. Прокрутите вниз
3. Должен быть раздел **"AI Console Analyzer"**

### Шаг 6: Проверка в меню
1. На главной странице Jenkins
2. В меню слева должен быть пункт **"AI Console Analyzer Settings"** (если настроен RootAction)

## 📋 Чек-лист диагностики

- [ ] Плагин успешно собран (`mvn clean package`)
- [ ] Файл `target/ai-console-analyzer.hpi` существует
- [ ] Плагин загружен через Jenkins UI
- [ ] Jenkins перезапущен после установки
- [ ] Плагин виден в списке установленных плагинов
- [ ] Плагин включен (Enabled)
- [ ] Раздел "AI Console Analyzer" виден в Configure System
- [ ] Нет ошибок в логах Jenkins
- [ ] Версия Java >= 11
- [ ] Версия Jenkins >= 2.440.3

## 🐛 Типичные ошибки и решения

### Ошибка: "Plugin failed to load"
**Причина:** Ошибка при загрузке класса или зависимости
**Решение:** 
- Проверьте логи Jenkins
- Убедитесь, что все зависимости доступны
- Проверьте версию Java

### Ошибка: "Plugin is not enabled"
**Причина:** Плагин установлен, но не включен
**Решение:**
- Manage Jenkins → Manage Plugins → Installed
- Найдите плагин и включите его
- Перезапустите Jenkins

### Ошибка: "Configuration section not visible"
**Причина:** `AIConsoleAnalyzerConfiguration` не загружается
**Решение:**
- Проверьте логи на ошибки загрузки Extension'ов
- Убедитесь, что класс правильно аннотирован `@Extension`
- Перезапустите Jenkins

## 📞 Дополнительная информация

### Логи Jenkins
- **Windows:** `%JENKINS_HOME%\logs\jenkins.log`
- **Linux/Mac:** `$JENKINS_HOME/logs/jenkins.log`
- **Через UI:** Manage Jenkins → System Log

### Проверка версий
```bash
# Версия Java
java -version

# Версия Maven
mvn -version

# Версия Jenkins
# См. в Jenkins UI: Manage Jenkins → System Information
```

### Пересборка с очисткой
```bash
cd E:\projects\jenkins-ai-plugin
mvn clean
mvn package -DskipTests
```

## ✅ После исправления

После того, как плагин будет виден и работать:

1. **Настройте плагин:**
   - Manage Jenkins → Configure System → AI Console Analyzer
   - Включите анализ
   - Укажите провайдера и API ключ

2. **Протестируйте:**
   - Запустите любой Jenkins job
   - Дождитесь завершения билда
   - Проверьте наличие вкладки "AI Analysis"

3. **Проверьте функциональность:**
   - Автоматический анализ после завершения билда
   - Ручной запуск через боковое меню
   - Отображение результатов

