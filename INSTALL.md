# Инструкция по установке и использованию AI Console Analyzer Plugin

## 📦 Установка плагина

### Шаг 1: Сборка плагина

```bash
cd E:\projects\jenkins-ai-plugin
mvn clean package -s settings.xml
```

После успешной сборки файл плагина будет находиться в:
```
target/ai-console-analyzer.hpi
```

### Шаг 2: Установка в Jenkins

1. Откройте Jenkins в браузере
2. Перейдите в **Manage Jenkins → Manage Plugins**
3. Откройте вкладку **Advanced**
4. В разделе **Upload Plugin** нажмите **Choose File**
5. Выберите файл `target/ai-console-analyzer.hpi`
6. Нажмите **Upload**
7. После загрузки перезапустите Jenkins

### Шаг 3: Настройка плагина

1. Перейдите в **Manage Jenkins → Configure System**
2. Прокрутите вниз до раздела **AI Console Analyzer**
3. Заполните настройки:
   - ✅ **Enable AI Analysis** - включите чекбокс
   - **Provider** - выберите провайдера LLM (OpenAI, Claude, Gemini)
   - **API Key** - введите ваш API ключ
     - OpenAI: https://platform.openai.com/api-keys
     - Claude: https://console.anthropic.com/
     - Gemini: https://makersuite.google.com/app/apikey
   - **Model** - укажите модель (или оставьте пустым для дефолтной)
4. Нажмите **Save**

## 🚀 Использование

### Автоматический анализ

После настройки плагин автоматически анализирует консольные логи всех завершенных билдов:

1. Запустите любой Jenkins job
2. Дождитесь завершения билда
3. Плагин автоматически запустит анализ (если включен)
4. Откройте страницу билда
5. Найдите вкладку **AI Analysis** в боковом меню
6. Просмотрите результаты анализа

### Ручной запуск анализа

Для ручного запуска анализа:

1. Откройте страницу билда (после завершения)
2. Откройте любую вкладку билда (например, **Console Output**)
3. В боковом меню найдите раздел **AI Console Analyzer**
4. Нажмите кнопку **"🤖 Analyze Console with AI"**
5. Дождитесь завершения анализа
6. Результаты будут доступны во вкладке **AI Analysis**

## 📋 Структура проекта

```
jenkins-ai-plugin/
├── pom.xml                                          # Maven конфигурация
├── settings.xml                                     # Локальные настройки Maven
├── build.bat / build.ps1                           # Скрипты сборки
├── README.md                                        # Документация
├── src/main/
│   ├── java/com/alexey/plugins/ai_console_analyzer/
│   │   ├── LLMClient.java                          # Клиент для LLM API
│   │   ├── AIConsoleAnalyzer.java                  # RunListener (автоматический анализ)
│   │   ├── AIConsoleAnalysisAction.java           # Action для ручного запуска
│   │   ├── AIAnalysisAction.java                   # Action для отображения результатов
│   │   ├── AIConsoleAnalyzerConfiguration.java    # Глобальная конфигурация
│   │   └── AIConsoleActionFactory.java             # Фабрика для добавления Action
│   └── resources/
│       └── com/alexey/plugins/ai_console_analyzer/
│           ├── AIAnalysisAction/
│           │   └── index.jelly                     # UI для результатов анализа
│           ├── AIConsoleAnalysisAction/
│           │   ├── index.jelly                     # UI для ручного запуска
│           │   └── sidebar.jelly                   # Боковое меню с кнопкой
│           └── AIConsoleAnalyzerConfiguration/
│               └── global.jelly                    # UI для настроек
```

## 🔧 Решение проблем

### Плагин не запускает анализ автоматически

- Проверьте, что плагин включен в **Manage Jenkins → Configure System**
- Убедитесь, что API ключ корректный
- Проверьте логи Jenkins на наличие ошибок

### Кнопка "Analyze Console with AI" не отображается

- Убедитесь, что билд завершился
- Проверьте, что плагин установлен и активен
- Обновите страницу билда

### Ошибка 401 при запросе к API

- Проверьте правильность API ключа
- Убедитесь, что у ключа есть достаточная квота
- Проверьте сетевое подключение Jenkins сервера

## 📝 Примечания

- Логи автоматически обрезаются до 6000 символов перед отправкой в LLM
- Результаты сохраняются в файл `ai_analysis.json` в директории билда
- Анализ можно запускать повторно для получения обновленных результатов


