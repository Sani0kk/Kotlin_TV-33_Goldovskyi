package ua.kpi.hydro_practical_5.navigation

/**
 * Маршрути (адреси) екранів для NavHost.
 * Зберігаємо їх в одному місці, щоб не дублювати рядки по всьому коду.
 */
object Routes {
    const val MENU = "menu"
    const val MONITORING = "monitoring"
    const val GATES = "gates"
    const val MEASUREMENT = "measurement"
    const val SETTINGS = "settings"
    const val LOGIN = "login"
    const val HOME = "home"

    /** Екран деталей заміру з аргументом level у шляху: details/{level}. */
    const val DETAILS = "details/{level}"
    const val ARG_LEVEL = "level"

    /** Формує конкретний маршрут деталей для переданого рівня води. */
    fun details(level: String) = "details/$level"

    /** Ключ, під яким екран заміру повертає результат на попередній екран. */
    const val RESULT_LEVEL = "result_level"
}
