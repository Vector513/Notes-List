package com.example.noteslist.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import com.example.noteslist.data.db.NoteDao
import com.example.noteslist.data.db.toEntity
import com.example.noteslist.domain.Note
import java.time.OffsetDateTime
import java.time.ZoneOffset
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first

@Singleton
class DemoNotesSeeder @Inject constructor(
    private val dao: NoteDao,
    private val dataStore: DataStore<Preferences>
) {

    suspend fun seedIfNeeded() {
        val seeded = dataStore.data.first()[KEY_DEMO_SEEDED] ?: false
        if (!seeded) {
            if (dao.count() == 0) {
                dao.insertAll(getDemoNotes().map { it.toEntity() })
            }
            dataStore.edit { it[KEY_DEMO_SEEDED] = true }
        }
    }

    private fun getDemoNotes(): List<Note> {
        val msk = ZoneOffset.ofHours(3)
        val today = OffsetDateTime.now(msk)
        val yesterday = today.minusDays(1)
        return listOf(
            Note(
                title = "Стендап в 10:00",
                text = "Рассказать что делал вчера, что планирую сегодня, есть ли блокеры.",
                isRead = false,
                createdTime = today.withHour(9).withMinute(30),
                isImportant = true
            ),
            Note(
                title = "Ревью PR #247",
                text = "Посмотреть изменения в модуле авторизации. Обратить внимание на обработку ошибок.",
                isRead = false,
                createdTime = today.withHour(11).withMinute(15),
                isImportant = true
            ),
            Note(
                title = "Купить кофе",
                text = "Закончился эфиопский. Взять что-нибудь с фруктовыми нотами.",
                isRead = false,
                createdTime = today.withHour(8).withMinute(0),
                isImportant = false
            ),
            Note(
                title = "Позвонить другу",
                text = "Давно не общались. Уточнить планы на выходные.",
                isRead = true,
                createdTime = today.withHour(12).withMinute(40),
                isImportant = false
            ),
            Note(
                title = "Обновить зависимости",
                text = "Несколько библиотек устарели. Проверить changelog перед апгрейдом.",
                isRead = false,
                createdTime = today.withHour(14).withMinute(0),
                isImportant = false
            ),
            Note(
                title = "Деплой на staging",
                text = "Собрать релизный APK, загрузить в Firebase App Distribution, уведомить QA.",
                isRead = false,
                createdTime = yesterday.withHour(17).withMinute(0),
                isImportant = true
            ),
            Note(
                title = "Написать unit-тесты",
                text = "Покрыть UseCase слой. Особенно важно проверить граничные случаи в логике корзины.",
                isRead = true,
                createdTime = yesterday.withHour(10).withMinute(30),
                isImportant = false
            ),
            Note(
                title = "Заказать пиццу",
                text = "Пепперони + грибы. Доставка к 19:30.",
                isRead = true,
                createdTime = yesterday.withHour(18).withMinute(50),
                isImportant = false
            ),
            Note(
                title = "Прочитать статью про Flow",
                text = "Medium: «Mastering Kotlin Flow in Android». Сохранил в закладки.",
                isRead = false,
                createdTime = yesterday.withHour(22).withMinute(10),
                isImportant = false
            ),
            Note(
                title = "Сдать отчёт",
                text = "Таблица с задачами за квартал. Дедлайн был вчера в 18:00.",
                isRead = false,
                createdTime = yesterday.withHour(9).withMinute(0),
                isImportant = true
            ),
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
            Note(
                title = "Разобраться с Dagger Hilt",
                text = "Посмотреть примеры внедрения зависимостей в ViewModel и Repository слоях.",
                isRead = false,
                createdTime = OffsetDateTime.of(2026, 2, 23, 15, 0, 0, 0, msk),
                isImportant = false
            ),
            Note(
                title = "Сделать ретроспективу спринта",
                text = "Что прошло хорошо, что нужно улучшить, что попробовать в следующем спринте.",
                isRead = false,
                createdTime = OffsetDateTime.of(2026, 2, 23, 10, 0, 0, 0, msk),
                isImportant = true
            ),
            Note(
                title = "Почитать про WorkManager",
                text = "Нужно фоновую синхронизацию делать правильно. Разобрать ограничения и цепочки задач.",
                isRead = true,
                createdTime = OffsetDateTime.of(2026, 2, 22, 20, 30, 0, 0, msk),
                isImportant = false
            ),
            Note(
                title = "Обсудить архитектуру модуля",
                text = "MVI или MVVM? Нужно договориться с командой до начала следующего спринта.",
                isRead = false,
                createdTime = OffsetDateTime.of(2026, 2, 22, 11, 0, 0, 0, msk),
                isImportant = true
            ),
            Note(
                title = "Зарядить ноутбук",
                text = "",
                isRead = true,
                createdTime = OffsetDateTime.of(2026, 2, 22, 8, 45, 0, 0, msk),
                isImportant = false
            ),
            Note(
                title = "Перейти на Kotlin Coroutines",
                text = "Убрать RxJava из проекта. Начать с сетевого слоя, затем база данных.",
                isRead = false,
                createdTime = OffsetDateTime.of(2026, 2, 21, 16, 20, 0, 0, msk),
                isImportant = false
            ),
            Note(
                title = "Дедлайн по задаче PROJ-512",
                text = "Реализовать экран профиля. Дизайн согласован, осталось подключить API.",
                isRead = false,
                createdTime = OffsetDateTime.of(2026, 2, 21, 9, 0, 0, 0, msk),
                isImportant = true
            ),
            Note(
                title = "Посмотреть KotlinConf 2024",
                text = "Доклады про context receivers и новый компилятор K2.",
                isRead = true,
                createdTime = OffsetDateTime.of(2026, 2, 20, 21, 0, 0, 0, msk),
                isImportant = false
            ),
            Note(
                title = "Проверить логи на проде",
                text = "После последнего деплоя появились странные NPE в логах. Нужно разобраться.",
                isRead = false,
                createdTime = OffsetDateTime.of(2026, 2, 20, 14, 30, 0, 0, msk),
                isImportant = true
            ),
            Note(
                title = "Поменять пароль",
                text = "В корпоративном аккаунте истекает через 3 дня.",
                isRead = false,
                createdTime = OffsetDateTime.of(2026, 2, 20, 10, 0, 0, 0, msk),
                isImportant = false
            ),
            Note(
                title = "Написать документацию",
                text = "README для модуля авторизации: описание flow, пример использования, конфигурация.",
                isRead = true,
                createdTime = OffsetDateTime.of(2026, 2, 19, 17, 0, 0, 0, msk),
                isImportant = false
            ),
            Note(
                title = "Встреча с дизайнером",
                text = "Обсудить новый экран онбординга. Уточнить анимации и переходы.",
                isRead = false,
                createdTime = OffsetDateTime.of(2026, 2, 19, 11, 30, 0, 0, msk),
                isImportant = true
            ),
            Note(
                title = "Разобрать почту",
                text = "Накопилось около 50 непрочитанных. Обработать важное, остальное — архив.",
                isRead = false,
                createdTime = OffsetDateTime.of(2026, 2, 18, 9, 0, 0, 0, msk),
                isImportant = false
            ),
            Note(
                title = "Профилирование приложения",
                text = "Использовать Android Profiler. Найти утечки памяти на экране списка.",
                isRead = false,
                createdTime = OffsetDateTime.of(2026, 2, 18, 14, 0, 0, 0, msk),
                isImportant = true
            ),
            Note(
                title = "Подготовить презентацию",
                text = "Итоги квартала для стейкхолдеров. Метрики, достижения, план на следующий квартал.",
                isRead = true,
                createdTime = OffsetDateTime.of(2026, 2, 17, 18, 0, 0, 0, msk),
                isImportant = false
            ),
            Note(
                title = "Настроить ProGuard",
                text = "Релизная сборка падает после минификации. Добавить keep-правила для моделей.",
                isRead = false,
                createdTime = OffsetDateTime.of(2026, 2, 17, 10, 45, 0, 0, msk),
                isImportant = true
            ),
            Note(
                title = "Сходить на пробежку",
                text = "5 км по парку. Взять наушники.",
                isRead = true,
                createdTime = OffsetDateTime.of(2026, 2, 16, 7, 30, 0, 0, msk),
                isImportant = false
            ),
            Note(
                title = "Ревью архитектуры базы данных",
                text = "Проверить индексы, убедиться что нет N+1 запросов в Room.",
                isRead = false,
                createdTime = OffsetDateTime.of(2026, 2, 16, 13, 0, 0, 0, msk),
                isImportant = false
            ),
            Note(
                title = "Обновить Firebase SDK",
                text = "Вышла версия с улучшенным Crashlytics. Проверить migration guide.",
                isRead = true,
                createdTime = OffsetDateTime.of(2026, 2, 15, 16, 0, 0, 0, msk),
                isImportant = false
            ),
            Note(
                title = "Договориться об отпуске",
                text = "Согласовать даты с тимлидом. Планирую первую неделю мая.",
                isRead = false,
                createdTime = OffsetDateTime.of(2026, 2, 15, 10, 0, 0, 0, msk),
                isImportant = true
            ),
            Note(
                title = "Изучить Paging 3",
                text = "Нужна пагинация для экрана истории транзакций. Посмотреть официальный codelab.",
                isRead = false,
                createdTime = OffsetDateTime.of(2026, 2, 14, 20, 0, 0, 0, msk),
                isImportant = false
            ),
            Note(
                title = "Купить подарок на 14 февраля",
                text = "Цветы + ужин в ресторане. Забронировать столик заранее.",
                isRead = true,
                createdTime = OffsetDateTime.of(2026, 2, 13, 12, 0, 0, 0, msk),
                isImportant = false
            ),
            Note(
                title = "Настроить lint правила",
                text = "Запретить использование android.util.Log в релизных сборках. Добавить кастомные проверки.",
                isRead = false,
                createdTime = OffsetDateTime.of(2026, 2, 13, 9, 30, 0, 0, msk),
                isImportant = false
            ),
            Note(
                title = "Согласовать технический долг",
                text = "Накопилось много legacy кода. Нужно выделить время в спринте на рефакторинг.",
                isRead = false,
                createdTime = OffsetDateTime.of(2026, 2, 12, 11, 0, 0, 0, msk),
                isImportant = true
            ),
            Note(
                title = "Посмотреть туториал по Ktor",
                text = "Для нового бэкенд сервиса рассматриваем Ktor. Оценить насколько сложно поднять.",
                isRead = true,
                createdTime = OffsetDateTime.of(2026, 2, 12, 19, 0, 0, 0, msk),
                isImportant = false
            ),
            Note(
                title = "Заказать технику",
                text = "Новый монитор 27' 4K. Посмотреть отзывы на LG и Dell.",
                isRead = false,
                createdTime = OffsetDateTime.of(2026, 2, 11, 15, 30, 0, 0, msk),
                isImportant = false
            ),
            Note(
                title = "Провести 1-on-1",
                text = "С новым разработчиком в команде. Обсудить цели на квартал и зоны роста.",
                isRead = false,
                createdTime = OffsetDateTime.of(2026, 2, 11, 10, 0, 0, 0, msk),
                isImportant = true
            ),
            Note(
                title = "Разобрать Gradle conventions",
                text = "Вынести общие настройки сборки в convention plugins. Уменьшить дублирование.",
                isRead = true,
                createdTime = OffsetDateTime.of(2026, 2, 10, 17, 0, 0, 0, msk),
                isImportant = false
            ),
            Note(
                title = "Прочитать про sealed interfaces",
                text = "В Kotlin 1.9 появились новые возможности. Как использовать в domain слое.",
                isRead = false,
                createdTime = OffsetDateTime.of(2026, 2, 10, 21, 0, 0, 0, msk),
                isImportant = false
            ),
            Note(
                title = "Починить глюк с клавиатурой",
                text = "При открытии BottomSheet клавиатура перекрывает поле ввода. Нужно windowSoftInputMode.",
                isRead = false,
                createdTime = OffsetDateTime.of(2026, 2, 9, 14, 0, 0, 0, msk),
                isImportant = true
            ),

            Note(title = "Заметка 3-1", text = "Текст заметки", isRead = false, createdTime = OffsetDateTime.of(2026, 2, 8, 9, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 3-2", text = "Текст заметки", isRead = false, createdTime = OffsetDateTime.of(2026, 2, 8, 11, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 3-3", text = "Текст заметки", isRead = true,  createdTime = OffsetDateTime.of(2026, 2, 8, 15, 0, 0, 0, msk), isImportant = false),

            Note(title = "Заметка 4-1", text = "Текст заметки", isRead = false, createdTime = OffsetDateTime.of(2026, 2, 7, 9, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 4-2", text = "Текст заметки", isRead = false, createdTime = OffsetDateTime.of(2026, 2, 7, 11, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 4-3", text = "Текст заметки", isRead = true,  createdTime = OffsetDateTime.of(2026, 2, 7, 14, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 4-4", text = "Текст заметки", isRead = false, createdTime = OffsetDateTime.of(2026, 2, 7, 17, 0, 0, 0, msk), isImportant = false),

            Note(title = "Заметка 5-1", text = "Текст заметки", isRead = false, createdTime = OffsetDateTime.of(2026, 2, 6, 8, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 5-2", text = "Текст заметки", isRead = false, createdTime = OffsetDateTime.of(2026, 2, 6, 10, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 5-3", text = "Текст заметки", isRead = true,  createdTime = OffsetDateTime.of(2026, 2, 6, 12, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 5-4", text = "Текст заметки", isRead = false, createdTime = OffsetDateTime.of(2026, 2, 6, 15, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 5-5", text = "Текст заметки", isRead = true,  createdTime = OffsetDateTime.of(2026, 2, 6, 19, 0, 0, 0, msk), isImportant = false),

            Note(title = "Заметка 6-1", text = "Текст заметки", isRead = false, createdTime = OffsetDateTime.of(2026, 2, 5, 8, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 6-2", text = "Текст заметки", isRead = false, createdTime = OffsetDateTime.of(2026, 2, 5, 10, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 6-3", text = "Текст заметки", isRead = true,  createdTime = OffsetDateTime.of(2026, 2, 5, 12, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 6-4", text = "Текст заметки", isRead = false, createdTime = OffsetDateTime.of(2026, 2, 5, 14, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 6-5", text = "Текст заметки", isRead = true,  createdTime = OffsetDateTime.of(2026, 2, 5, 17, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 6-6", text = "Текст заметки", isRead = false, createdTime = OffsetDateTime.of(2026, 2, 5, 20, 0, 0, 0, msk), isImportant = false),

            Note(title = "Заметка 7-1", text = "Текст заметки", isRead = false, createdTime = OffsetDateTime.of(2026, 2, 4, 8, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 7-2", text = "Текст заметки", isRead = false, createdTime = OffsetDateTime.of(2026, 2, 4, 9, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 7-3", text = "Текст заметки", isRead = true,  createdTime = OffsetDateTime.of(2026, 2, 4, 11, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 7-4", text = "Текст заметки", isRead = false, createdTime = OffsetDateTime.of(2026, 2, 4, 13, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 7-5", text = "Текст заметки", isRead = true,  createdTime = OffsetDateTime.of(2026, 2, 4, 15, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 7-6", text = "Текст заметки", isRead = false, createdTime = OffsetDateTime.of(2026, 2, 4, 18, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 7-7", text = "Текст заметки", isRead = false, createdTime = OffsetDateTime.of(2026, 2, 4, 21, 0, 0, 0, msk), isImportant = false),

            Note(title = "Заметка 10-1",  text = "Текст заметки", isRead = false, createdTime = OffsetDateTime.of(2026, 2, 3, 7, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 10-2",  text = "Текст заметки", isRead = false, createdTime = OffsetDateTime.of(2026, 2, 3, 8, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 10-3",  text = "Текст заметки", isRead = true,  createdTime = OffsetDateTime.of(2026, 2, 3, 9, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 10-4",  text = "Текст заметки", isRead = false, createdTime = OffsetDateTime.of(2026, 2, 3, 10, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 10-5",  text = "Текст заметки", isRead = true,  createdTime = OffsetDateTime.of(2026, 2, 3, 11, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 10-6",  text = "Текст заметки", isRead = false, createdTime = OffsetDateTime.of(2026, 2, 3, 13, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 10-7",  text = "Текст заметки", isRead = false, createdTime = OffsetDateTime.of(2026, 2, 3, 15, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 10-8",  text = "Текст заметки", isRead = true,  createdTime = OffsetDateTime.of(2026, 2, 3, 17, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 10-9",  text = "Текст заметки", isRead = false, createdTime = OffsetDateTime.of(2026, 2, 3, 19, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 10-10", text = "Текст заметки", isRead = false, createdTime = OffsetDateTime.of(2026, 2, 3, 21, 0, 0, 0, msk), isImportant = false),

            Note(title = "Заметка 15-1",  text = "Текст заметки", isRead = false, createdTime = OffsetDateTime.of(2026, 2, 2, 7, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 15-2",  text = "Текст заметки", isRead = false, createdTime = OffsetDateTime.of(2026, 2, 2, 8, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 15-3",  text = "Текст заметки", isRead = true,  createdTime = OffsetDateTime.of(2026, 2, 2, 9, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 15-4",  text = "Текст заметки", isRead = false, createdTime = OffsetDateTime.of(2026, 2, 2, 10, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 15-5",  text = "Текст заметки", isRead = true,  createdTime = OffsetDateTime.of(2026, 2, 2, 11, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 15-6",  text = "Текст заметки", isRead = false, createdTime = OffsetDateTime.of(2026, 2, 2, 12, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 15-7",  text = "Текст заметки", isRead = false, createdTime = OffsetDateTime.of(2026, 2, 2, 13, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 15-8",  text = "Текст заметки", isRead = true,  createdTime = OffsetDateTime.of(2026, 2, 2, 14, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 15-9",  text = "Текст заметки", isRead = false, createdTime = OffsetDateTime.of(2026, 2, 2, 15, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 15-10", text = "Текст заметки", isRead = false, createdTime = OffsetDateTime.of(2026, 2, 2, 16, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 15-11", text = "Текст заметки", isRead = true,  createdTime = OffsetDateTime.of(2026, 2, 2, 17, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 15-12", text = "Текст заметки", isRead = false, createdTime = OffsetDateTime.of(2026, 2, 2, 18, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 15-13", text = "Текст заметки", isRead = false, createdTime = OffsetDateTime.of(2026, 2, 2, 19, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 15-14", text = "Текст заметки", isRead = true,  createdTime = OffsetDateTime.of(2026, 2, 2, 20, 0, 0, 0, msk), isImportant = false),
            Note(title = "Заметка 15-15", text = "Текст заметки", isRead = false, createdTime = OffsetDateTime.of(2026, 2, 2, 21, 0, 0, 0, msk), isImportant = false),
        )
    }

    companion object {
        private val KEY_DEMO_SEEDED = booleanPreferencesKey("demo_seeded")
    }
}
