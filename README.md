# AI Console Analyzer - Jenkins Plugin

Jenkins плагин для автоматического анализа консольных логов билдов с использованием LLM API (OpenAI, Claude, Gemini).

## 🎯 Возможности

- ✅ Автоматический анализ консольного вывода после завершения билда
- ✅ Поддержка нескольких LLM провайдеров: OpenAI, Claude (Anthropic), Gemini (Google)
- ✅ Отображение результатов анализа в отдельной вкладке "AI Analysis"
- ✅ Настройка API ключей и модели через Jenkins UI
- ✅ Автоматическое ограничение длины логов (6000 символов)
- ✅ Сохранение результатов в JSON формате

## 🏗️ Архитектура

```
Jenkins Build Job
    ↓ (Console Log)
AIConsoleAnalyzer (RunListener)
    ↓ (HTTPS API call)
LLM API (OpenAI / Claude / Gemini)
    ↓ (JSON Response)
AIAnalysisAction (UI Tab)
```

## 📦 Установка

### Сборка плагина

```bash
cd jenkins-ai-plugin
mvn clean package
```

Собранный плагин будет находиться в `target/ai-console-analyzer.hpi`

### Установка в Jenkins

1. Перейдите в **Manage Jenkins → Manage Plugins → Advanced**
2. Загрузите файл `ai-console-analyzer.hpi` в раздел **Upload Plugin**
3. Перезапустите Jenkins

### Локальная разработка

```bash
mvn hpi:run
```

Jenkins будет доступен по адресу `http://localhost:8080/jenkins`

## ⚙️ Конфигурация

1. Перейдите в **Manage Jenkins → Configure System**
2. Найдите раздел **AI Console Analyzer**
3. Настройте параметры:
   - **Enable AI Analysis**: включите анализ
   - **Provider**: выберите провайдера (openai, claude, gemini)
   - **API Key**: введите ваш API ключ
   - **Model**: укажите модель (или оставьте пустым для дефолтной)

### Дефолтные модели

- **OpenAI**: `gpt-4o-mini`
- **Claude**: `claude-3-sonnet-20240229`
- **Gemini**: `gemini-pro`

## 🚀 Использование

### Автоматический анализ

После настройки плагин автоматически анализирует консольные логи всех билдов:

1. Запустите любой Jenkins job
2. После завершения билда плагин автоматически запустит анализ (если включен в настройках)
3. Найдите вкладку **AI Analysis** в меню слева на странице билда
4. Просмотрите результаты анализа

### Ручной запуск анализа

Вы также можете запустить анализ вручную:

1. Откройте страницу билда (после завершения)
2. Откройте вкладку **Console Output**
3. В боковом меню найдите раздел **AI Console Analyzer**
4. Нажмите кнопку **"🤖 Analyze Console with AI"**
5. Дождитесь завершения анализа и просмотрите результаты

## 📊 Формат результатов

Плагин ожидает JSON ответ от LLM в следующем формате:

```json
{
  "summary": "Краткое резюме проблемы",
  "errors": ["Ошибка 1", "Ошибка 2"],
  "causes": ["Причина 1", "Причина 2"],
  "suggestions": ["Решение 1", "Решение 2"]
}
```

Результаты сохраняются в файл `ai_analysis.json` в директории билда.

## 🔧 Разработка

### Структура проекта

```
ai-console-analyzer/
├── src/main/java/com/alexey/plugins/ai_console_analyzer/
│   ├── AIConsoleAnalyzer.java          # RunListener для перехвата билдов
│   ├── AIAnalysisAction.java           # Action для UI вкладки
│   ├── AIConsoleAnalyzerConfiguration.java  # Глобальная конфигурация
│   └── LLMClient.java                  # Клиент для работы с LLM API
├── src/main/resources/
│   ├── com/alexey/plugins/ai_console_analyzer/
│   │   ├── AIAnalysisAction/
│   │   │   └── index.jelly             # UI для отображения анализа
│   │   └── AIConsoleAnalyzerConfiguration/
│   │       └── global.jelly            # UI для настроек
├── pom.xml
└── README.md
```

### Основные компоненты

- **LLMClient**: Универсальный клиент для работы с различными LLM API
- **AIConsoleAnalyzer**: RunListener, который перехватывает завершение билда
- **AIAnalysisAction**: Добавляет вкладку "AI Analysis" на страницу билда
- **AIConsoleAnalyzerConfiguration**: Глобальные настройки плагина

## 🔐 Безопасность

- API ключи хранятся в зашифрованном виде Jenkins
- Логи автоматически обрезаются до 6000 символов перед отправкой
- Рекомендуется настроить фильтрацию чувствительных данных из логов

## 📝 Примеры использования

### Тестовая Job

Создайте свободный проект (Freestyle project) с одним шагом:

```bash
echo "Compiling project..."
echo "Error: module 'com.example' not found"
echo "Failed to resolve dependencies"
exit 1
```

После выполнения билда откройте вкладку **AI Analysis** для просмотра результатов.

## 🐛 Troubleshooting

### Анализ не выполняется

1. Проверьте, что плагин включен в настройках
2. Убедитесь, что API ключ корректный
3. Проверьте логи Jenkins на наличие ошибок

### Ошибка API запроса

- Проверьте квоту API ключа
- Убедитесь, что модель доступна для выбранного провайдера
- Проверьте сетевое подключение Jenkins сервера

### Результаты не отображаются

- Убедитесь, что билд завершился полностью
- Проверьте файл `ai_analysis.json` в директории билда
- Проверьте логи Jenkins на наличие ошибок

## 📄 Лицензия

MIT License

## 👤 Автор

Alexey Plugins

## 🔄 Версия

1.0-SNAPSHOT

