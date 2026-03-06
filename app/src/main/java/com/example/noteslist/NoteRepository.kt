package com.example.noteslist

object NoteRepository {

    fun getNotes(): List<Note> = listOf(
        Note(
            title = "Созвон с командой",
            text = "Обсудить статус спринта и распределить задачи на следующую неделю. Подготовить демо нового экрана.",
            isRead = false,
            createdTime = "5 марта 2026, 14:00",
            isImportant = true
        ),
        Note(
            title = "Идея для приложения",
            text = "Трекер привычек с геймификацией: очки за выполнение, уровни, ачивки. Минималистичный дизайн.",
            isRead = false,
            createdTime = "5 марта 2026, 22:45",
            isImportant = false
        ),
        Note(
            title = "Купить продукты",
            text = "Молоко, хлеб, яйца, сыр, помидоры, огурцы, куриное филе, рис, макароны.",
            isRead = false,
            createdTime = "4 марта 2026, 09:15",
            isImportant = true
        ),
        Note(
            title = "Рецепт пасты карбонара",
            text = "Спагетти, гуанчиале, яйца, пекорино романо, чёрный перец. Не добавлять сливки!",
            isRead = true,
            createdTime = "4 марта 2026, 19:30",
            isImportant = false
        ),
        Note(
            title = "Подготовка к собеседованию",
            text = "Повторить алгоритмы: графы, динамическое программирование, бинарный поиск. Разобрать паттерны проектирования.",
            isRead = false,
            createdTime = "4 марта 2026, 10:00",
            isImportant = true
        ),
        Note(
            title = "Записаться к врачу",
            text = "Плановый осмотр у терапевта. Позвонить в поликлинику и уточнить расписание на следующую неделю.",
            isRead = false,
            createdTime = "3 марта 2026, 08:20",
            isImportant = true
        ),
        Note(
            title = "Книга: Чистый код",
            text = "Дочитать главы про именование переменных и функции. Выписать ключевые тезисы.",
            isRead = true,
            createdTime = "3 марта 2026, 21:10",
            isImportant = false
        ),
        Note(
            title = "Обновить резюме",
            text = "Добавить последний проект, обновить стек технологий, исправить форматирование.",
            isRead = false,
            createdTime = "2 марта 2026, 16:45",
            isImportant = false
        ),
        Note(
            title = "Тренировка",
            text = "Понедельник — грудь и трицепс, среда — спина и бицепс, пятница — ноги и плечи. Кардио 20 минут после.",
            isRead = true,
            createdTime = "2 марта 2026, 07:00",
            isImportant = false
        ),
        Note(
            title = "Оплатить счета",
            text = "Интернет, электричество, мобильная связь. Срок до 10 марта.",
            isRead = false,
            createdTime = "1 марта 2026, 12:30",
            isImportant = true
        ),
        Note(
            title = "Фильмы на выходные",
            text = "Посмотреть: Интерстеллар, Начало, Прибытие. Или что-нибудь лёгкое — комедию.",
            isRead = true,
            createdTime = "1 марта 2026, 20:00",
            isImportant = false
        ),
        Note(
            title = "Баг в авторизации",
            text = "При повторном входе токен не обновляется. Проверить логику рефреша в AuthInterceptor. Логи на проде подтверждают 401 после истечения.",
            isRead = false,
            createdTime = "28 февраля 2026, 15:20",
            isImportant = true
        ),
        Note(
            title = "День рождения мамы",
            text = "18 марта. Заказать цветы и торт. Придумать подарок — может, сертификат в спа?",
            isRead = false,
            createdTime = "28 февраля 2026, 09:00",
            isImportant = true
        ),
        Note(
            title = "Настроить CI/CD",
            text = "Добавить GitHub Actions для автосборки APK на каждый пуш в main. Линтинг и юнит-тесты в пайплайне.",
            isRead = true,
            createdTime = "27 февраля 2026, 11:30",
            isImportant = false
        ),
        Note(
            title = "Изучить Compose",
            text = "Пройти codelab от Google. Разобраться с State, remember, LazyColumn. Попробовать переписать один экран.",
            isRead = false,
            createdTime = "27 февраля 2026, 18:00",
            isImportant = false
        ),
        Note(
            title = "Забрать посылку",
            text = "Пункт выдачи на Ленина 42. Код получения: 7291. Работает до 21:00.",
            isRead = true,
            createdTime = "26 февраля 2026, 13:10",
            isImportant = false
        ),
        Note(
            title = "Встреча с друзьями",
            text = "Суббота, 19:00, кафе на Арбате. Забронировать столик на 6 человек.",
            isRead = false,
            createdTime = "26 февраля 2026, 10:45",
            isImportant = false
        ),
        Note(
            title = "Замена масла в машине",
            text = "Пробег почти 15000. Записаться в сервис, заодно проверить тормозные колодки.",
            isRead = true,
            createdTime = "25 февраля 2026, 08:30",
            isImportant = false
        ),
        Note(
            title = "Миграция на Kotlin 2.0",
            text = "Обновить Gradle-плагин, проверить совместимость библиотек, прогнать тесты. Возможны проблемы с kapt → ksp.",
            isRead = false,
            createdTime = "25 февраля 2026, 14:50",
            isImportant = true
        ),
        Note(
            title = "Полить цветы",
            text = "",
            isRead = true,
            createdTime = "24 февраля 2026, 07:00",
            isImportant = false
        ),
    )
}
