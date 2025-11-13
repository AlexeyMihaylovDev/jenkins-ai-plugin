# Исправление проблемы: AI Console Analyzer не виден в Configure System

## 🔍 Проблема

Плагин установлен и включен, но раздел "AI Console Analyzer" не отображается в **Manage Jenkins → Configure System**.

## ✅ Что уже проверено

1. ✅ Плагин установлен и включен (Enabled)
2. ✅ Код `AIConsoleAnalyzerConfiguration` правильный
3. ✅ Файл `global.jelly` находится в правильном месте
4. ✅ Аннотация `@Extension` присутствует

## 🔧 Решение

### Шаг 1: Пересоберите плагин

```bash
cd E:\projects\jenkins-ai-plugin
mvn clean package -DskipTests
```

### Шаг 2: Переустановите плагин

1. **Удалите старую версию:**
   - Manage Jenkins → Manage Plugins → Installed
   - Найдите "AI Console Analyzer"
   - Нажмите "Uninstall" или "Disable" → "Uninstall"

2. **Установите новую версию:**
   - Manage Jenkins → Manage Plugins → Advanced
   - Upload Plugin → выберите `target/ai-console-analyzer.hpi`
   - Нажмите Upload

3. **ВАЖНО: Перезапустите Jenkins!**
   - После установки Jenkins должен быть перезапущен
   - Это критически важно для загрузки GlobalConfiguration

### Шаг 3: Проверьте логи Jenkins

После перезапуска проверьте логи на наличие ошибок:

1. **Через Jenkins UI:**
   - Manage Jenkins → System Log
   - Ищите ошибки, связанные с:
     - `ai-console-analyzer`
     - `AIConsoleAnalyzerConfiguration`
     - `ClassNotFoundException`
     - `Exception`

2. **Через файл логов:**
   - Windows: `%JENKINS_HOME%\logs\jenkins.log`
   - Ищите строки с `ERROR` или `Exception`

### Шаг 4: Проверьте, что плагин загрузился

В логах должны быть строки:
```
INFO    jenkins.plugins.InstalledPlugins#loadPlugins: Loading plugin ai-console-analyzer
INFO    jenkins.plugins.InstalledPlugins#loadPlugins: Plugin ai-console-analyzer loaded successfully
```

Если есть ошибки загрузки, они будут в этих строках.

## 🐛 Возможные причины и решения

### Причина 1: Jenkins не перезапущен

**Симптомы:**
- Плагин установлен, но изменения не применены

**Решение:**
- Обязательно перезапустите Jenkins после установки/обновления плагина

### Причина 2: Ошибка при загрузке класса

**Симптомы:**
- В логах есть `ClassNotFoundException` или `NoClassDefFoundError`

**Решение:**
- Проверьте версию Java (должна быть >= 11)
- Проверьте, что все зависимости доступны
- Пересоберите плагин

### Причина 3: Проблема с версией Jenkins

**Симптомы:**
- Плагин не загружается из-за несовместимости

**Решение:**
- Убедитесь, что версия Jenkins >= 2.440.3
- Проверьте в Manage Jenkins → System Information

### Причина 4: Файл global.jelly не найден

**Симптомы:**
- В логах может быть ошибка о том, что файл не найден

**Решение:**
- Убедитесь, что файл находится в:
  `src/main/resources/com/alexey/plugins/ai_console_analyzer/AIConsoleAnalyzerConfiguration/global.jelly`
- Пересоберите плагин

## 📋 Чек-лист проверки

- [ ] Плагин пересобран (`mvn clean package`)
- [ ] Старая версия плагина удалена
- [ ] Новая версия загружена
- [ ] Jenkins перезапущен
- [ ] Плагин виден в списке установленных (Enabled)
- [ ] Нет ошибок в логах Jenkins
- [ ] Раздел "AI Console Analyzer" виден в Configure System

## 🔍 Дополнительная диагностика

### Проверка через System Information

1. Manage Jenkins → System Information
2. Найдите раздел "Plugins"
3. Найдите "ai-console-analyzer"
4. Проверьте статус и версию

### Проверка через Script Console

1. Manage Jenkins → Script Console
2. Выполните:
```groovy
import com.alexey.plugins.ai_console_analyzer.AIConsoleAnalyzerConfiguration
def config = AIConsoleAnalyzerConfiguration.get()
println "Config: ${config}"
println "Display Name: ${config?.displayName}"
```

Если выводит `null`, значит класс не загружен.

### Проверка Extension'ов

1. Manage Jenkins → System Information
2. Найдите раздел "Loaded plugins"
3. Найдите "ai-console-analyzer"
4. Проверьте список Extension'ов

## 📞 Если проблема не решена

Если после всех шагов раздел все еще не виден:

1. **Пришлите логи Jenkins:**
   - Полные логи после перезапуска
   - Особенно строки с `ERROR` или `Exception`
   - Строки о загрузке плагина

2. **Проверьте версии:**
   - Версия Java: `java -version`
   - Версия Jenkins: Manage Jenkins → System Information
   - Версия плагина: Manage Plugins → Installed

3. **Попробуйте альтернативный способ:**
   - Используйте RootAction для настройки (если он работает)
   - URL: `http://localhost:8088/ai-console-analyzer-settings`

## ✅ После успешного исправления

Когда раздел "AI Console Analyzer" появится в Configure System:

1. Включите анализ (Enable AI Analysis)
2. Выберите провайдера (OpenAI, Claude, Gemini)
3. Введите API ключ
4. Укажите модель (или оставьте пустым для дефолтной)
5. Нажмите Save

После этого плагин должен работать!

