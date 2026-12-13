package ua.kpi.hydro_practical_6.logic

import kotlinx.coroutines.delay

/**
 * Імітація сервера підписників на сповіщення ГЕС.
 * Перевірка унікальності email виконується «на сервері», тому функції suspend із затримкою.
 */
class SubscriberRepository {
    private val emails = mutableSetOf("operator@hpp.ua", "dispatcher@hpp.ua")

    /** Чи зайнятий email (без урахування регістру). */
    suspend fun isEmailTaken(email: String): Boolean {
        delay(800)
        return email.trim().lowercase() in emails
    }

    /** Збереження нового підписника разом із заміром. */
    suspend fun save(email: String) {
        delay(700)
        emails += email.trim().lowercase()
    }
}
