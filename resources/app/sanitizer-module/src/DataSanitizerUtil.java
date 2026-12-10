public class DataSanitizerUtil {

    /**
     * Функция 1: Нормализация номера телефона.
     * Удаляет пробелы и дефисы, проверяет шаблон 8XXXXXXXXXX и заменяет 8 на +7.
     */
    public static String normalizePhone(String rawPhone) {
        // 1. Проверка на null (обязательно делать первой, иначе при вызове replace будет NullPointerException)
        if (rawPhone == null) {
            throw new IllegalArgumentException("Номер телефона не может быть null");
        }

        // 2. Удаляем все пробелы и символы дефиса '-'
        String cleaned = rawPhone.replace(" ", "").replace("-", "");

        // 3. Проверяем регулярным выражением: строка должна начинаться с '8' и содержать ещё ровно 10 цифр
        if (!cleaned.matches("8\\d{10}")) {
            throw new IllegalArgumentException("Неверный формат номера телефона: " + rawPhone);
        }

        // 4. Отрезаем первую цифру ('8') через substring(1) и подставляем спереди "+7"
        return "+7" + cleaned.substring(1);
    }

    /**
     * Функция 2: Форматирование логина пользователя.
     * Удаляет крайние пробелы, проверяет минимальную длину (от 3 символов) и переводит в нижний регистр.
     */
    public static String formatLogin(String rawLogin) {
        // 1. Проверяем, что строка не null и после обрезки крайних пробелов (trim) её длина не меньше 3
        if (rawLogin == null || rawLogin.trim().length() < 3) {
            throw new IllegalArgumentException("Логин должен содержать не менее 3 символов после очистки");
        }

        // 2. Возвращаем очищенную строку в нижнем регистре
        return rawLogin.trim().toLowerCase();
    }
}