package ru.school.schedule.data

/**
 * Стартовые данные: при первом запуске база заполняется типовым расписанием звонков
 * и примерами уроков с понедельника по пятницу (суббота остаётся пустой).
 */
object SeedData {

    /** Типовые звонки: номер урока -> время начала и конца в минутах от полуночи. */
    val bellTimes = listOf(
        BellTimeEntity(lessonNumber = 1, startMinutes = 8 * 60 + 30, endMinutes = 9 * 60 + 15),
        BellTimeEntity(lessonNumber = 2, startMinutes = 9 * 60 + 25, endMinutes = 10 * 60 + 10),
        BellTimeEntity(lessonNumber = 3, startMinutes = 10 * 60 + 30, endMinutes = 11 * 60 + 15),
        BellTimeEntity(lessonNumber = 4, startMinutes = 11 * 60 + 35, endMinutes = 12 * 60 + 20),
        BellTimeEntity(lessonNumber = 5, startMinutes = 12 * 60 + 35, endMinutes = 13 * 60 + 20),
        BellTimeEntity(lessonNumber = 6, startMinutes = 13 * 60 + 35, endMinutes = 14 * 60 + 20),
        BellTimeEntity(lessonNumber = 7, startMinutes = 14 * 60 + 30, endMinutes = 15 * 60 + 15)
    )

    private fun lesson(
        day: Int,
        number: Int,
        subject: String,
        classroom: String,
        teacher: String? = null
    ) = LessonEntity(
        dayOfWeek = day,
        lessonNumber = number,
        subject = subject,
        classroom = classroom,
        teacher = teacher
    )

    /** Примеры уроков: понедельник — пятница, по 5–7 уроков в день. */
    val lessons = listOf(
        // Понедельник
        lesson(1, 1, "Математика", "204", "Иванова А. П."),
        lesson(1, 2, "Русский язык", "311", "Петрова С. И."),
        lesson(1, 3, "Литература", "311", "Петрова С. И."),
        lesson(1, 4, "Английский язык", "108", "Смирнов Д. О."),
        lesson(1, 5, "Физика", "405", "Козлов П. Н."),
        lesson(1, 6, "Информатика", "501", "Орлов Е. С."),

        // Вторник
        lesson(2, 1, "Алгебра", "204", "Иванова А. П."),
        lesson(2, 2, "Геометрия", "204", "Иванова А. П."),
        lesson(2, 3, "Физика", "405", "Козлов П. Н."),
        lesson(2, 4, "Химия", "402", "Сидорова М. В."),
        lesson(2, 5, "История", "210", "Волкова Н. К."),
        lesson(2, 6, "Английский язык", "108", "Смирнов Д. О."),

        // Среда
        lesson(3, 1, "Математика", "204", "Иванова А. П."),
        lesson(3, 2, "Литература", "311", "Петрова С. И."),
        lesson(3, 3, "Биология", "308", "Михайлова О. Р."),
        lesson(3, 4, "Обществознание", "210", "Волкова Н. К."),
        lesson(3, 5, "Физическая культура", "Спортзал", "Зайцев И. М."),
        lesson(3, 6, "Информатика", "501", "Орлов Е. С."),
        lesson(3, 7, "Черчение", "205", "Фёдоров Г. Л."),

        // Четверг
        lesson(4, 1, "Алгебра", "204", "Иванова А. П."),
        lesson(4, 2, "Русский язык", "311", "Петрова С. И."),
        lesson(4, 3, "Химия", "402", "Сидорова М. В."),
        lesson(4, 4, "География", "210", "Волкова Н. К."),
        lesson(4, 5, "Английский язык", "108", "Смирнов Д. О."),
        lesson(4, 6, "Биология", "308", "Михайлова О. Р."),

        // Пятница
        lesson(5, 1, "Геометрия", "204", "Иванова А. П."),
        lesson(5, 2, "Литература", "311", "Петрова С. И."),
        lesson(5, 3, "Физика", "405", "Козлов П. Н."),
        lesson(5, 4, "История", "210", "Волкова Н. К."),
        lesson(5, 5, "Физическая культура", "Спортзал", "Зайцев И. М.")
    )
}
