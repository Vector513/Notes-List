package com.example.noteslist

import java.time.OffsetDateTime
import java.time.ZoneOffset

object NoteRepository {

    private val msk = ZoneOffset.ofHours(3)

    fun getNotes(): List<Note> = listOf(
        Note(
            title = "Созвон с командой",
            text = "Обсудить статус спринта и распределить задачи на следующую неделю. Подготовить демо нового экрана.",
            isRead = false,
            createdTime = OffsetDateTime.of(2026, 3, 5, 14, 0, 0, 0, msk),
            isImportant = true
        ),
        Note(
            title = "Идея для приложения",
            text = "Трекер привычек с геймификацией: очки за выполнение, уровни, ачивки. Минималистичный дизайн.",
            isRead = false,
            createdTime = OffsetDateTime.of(2026, 3, 5, 22, 45, 0, 0, msk),
            isImportant = false
        ),
        Note(
            title = "Купить продукты",
            text = "Молоко, хлеб, яйца, сыр, помидоры, огурцы, куриное филе, рис, макароны.",
            isRead = false,
            createdTime = OffsetDateTime.of(2026, 3, 4, 9, 15, 0, 0, msk),
            isImportant = true
        ),
        Note(
            title = "Рецепт пасты карбонара",
            text = "Спагетти, гуанчиале, яйца, пекорино романо, чёрный перец. Не добавлять сливки!",
            isRead = true,
            createdTime = OffsetDateTime.of(2026, 3, 4, 19, 30, 0, 0, msk),
            isImportant = false
        ),
        Note(
            title = "Подготовка к собеседованию",
            text = "Повторить алгоритмы: графы, динамическое программирование, бинарный поиск. Разобрать паттерны проектирования.",
            isRead = false,
            createdTime = OffsetDateTime.of(2026, 3, 4, 10, 0, 0, 0, msk),
            isImportant = true
        ),
        Note(
            title = "Записаться к врачу",
            text = "Плановый осмотр у терапевта. Позвонить в поликлинику и уточнить расписание на следующую неделю.",
            isRead = false,
            createdTime = OffsetDateTime.of(2026, 3, 3, 8, 20, 0, 0, msk),
            isImportant = true
        ),
        Note(
            title = "Книга: Чистый код",
            text = "Дочитать главы про именование переменных и функции. Выписать ключевые тезисы.",
            isRead = true,
            createdTime = OffsetDateTime.of(2026, 3, 3, 21, 10, 0, 0, msk),
            isImportant = false
        ),
        Note(
            title = "Обновить резюме",
            text = "Добавить последний проект, обновить стек технологий, исправить форматирование.",
            isRead = false,
            createdTime = OffsetDateTime.of(2026, 3, 2, 16, 45, 0, 0, msk),
            isImportant = false
        ),
        Note(
            title = "Тренировка",
            text = "Понедельник — грудь и трицепс, среда — спина и бицепс, пятница — ноги и плечи. Кардио 20 минут после.",
            isRead = true,
            createdTime = OffsetDateTime.of(2026, 3, 2, 7, 0, 0, 0, msk),
            isImportant = false
        ),
        Note(
            title = "Оплатить счета",
            text = "Интернет, электричество, мобильная связь. Срок до 10 марта.",
            isRead = false,
            createdTime = OffsetDateTime.of(2026, 3, 1, 12, 30, 0, 0, msk),
            isImportant = true
        ),
        Note(
            title = "Фильмы на выходные",
            text = "Посмотреть: Интерстеллар, Начало, Прибытие. Или что-нибудь лёгкое — комедию.",
            isRead = true,
            createdTime = OffsetDateTime.of(2026, 3, 1, 20, 0, 0, 0, msk),
            isImportant = false
        ),
        Note(
            title = "Баг в авторизации",
            text = "При повторном входе токен не обновляется. Проверить логику рефреша в AuthInterceptor. Логи на проде подтверждают 401 после истечения.",
            isRead = false,
            createdTime = OffsetDateTime.of(2026, 2, 28, 15, 20, 0, 0, msk),
            isImportant = true
        ),
        Note(
            title = "День рождения мамы",
            text = "18 марта. Заказать цветы и торт. Придумать подарок — может, сертификат в спа?",
            isRead = false,
            createdTime = OffsetDateTime.of(2026, 2, 28, 9, 0, 0, 0, msk),
            isImportant = true
        ),
        Note(
            title = "Настроить CI/CD",
            text = "Добавить GitHub Actions для автосборки APK на каждый пуш в main. Линтинг и юнит-тесты в пайплайне.",
            isRead = true,
            createdTime = OffsetDateTime.of(2026, 2, 27, 11, 30, 0, 0, msk),
            isImportant = false
        ),
        Note(
            title = "Изучить Compose",
            text = "Пройти codelab от Google. Разобраться с State, remember, LazyColumn. Попробовать переписать один экран.",
            isRead = false,
            createdTime = OffsetDateTime.of(2026, 2, 27, 18, 0, 0, 0, msk),
            isImportant = false
        ),
        Note(
            title = "Забрать посылку",
            text = "Пункт выдачи на Ленина 42. Код получения: 7291. Работает до 21:00.",
            isRead = true,
            createdTime = OffsetDateTime.of(2026, 2, 26, 13, 10, 0, 0, msk),
            isImportant = false
        ),
        Note(
            title = "Встреча с друзьями",
            text = "Суббота, 19:00, кафе на Арбате. Забронировать столик на 6 человек.",
            isRead = false,
            createdTime = OffsetDateTime.of(2026, 2, 26, 10, 45, 0, 0, msk),
            isImportant = false
        ),
        Note(
            title = "Замена масла в машине",
            text = "Пробег почти 15000. Записаться в сервис, заодно проверить тормозные колодки.",
            isRead = true,
            createdTime = OffsetDateTime.of(2026, 2, 25, 8, 30, 0, 0, msk),
            isImportant = false
        ),
        Note(
            title = "Миграция на Kotlin 2.0",
            text = "Обновить Gradle-плагин, проверить совместимость библиотек, прогнать тесты. Возможны проблемы с kapt → ksp.",
            isRead = false,
            createdTime = OffsetDateTime.of(2026, 2, 25, 14, 50, 0, 0, msk),
            isImportant = true
        ),
        Note(
            title = "Полить цветы",
            text = "",
            isRead = true,
            createdTime = OffsetDateTime.of(2026, 2, 24, 7, 0, 0, 0, msk),
            isImportant = false
        ),
    )
}
