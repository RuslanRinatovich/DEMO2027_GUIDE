import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DataSanitizerUtilTest {

    // Тест 1 (позитивный для normalizePhone)
    @Test
    void testNormalizePhoneValid() {
        String result = DataSanitizerUtil.normalizePhone("8 999 123-45-67");
        assertEquals("+79991234567", result);
    }

    // Тест 2 (негативный для normalizePhone — неверная длина, 10 цифр вместо 11)
    @Test
    void testNormalizePhoneInvalid() {
        assertThrows(IllegalArgumentException.class, () -> {
            DataSanitizerUtil.normalizePhone("8999123456");
        });
    }

    // Тест 3 (позитивный для formatLogin — обрезка пробелов и нижний регистр)
    @Test
    void testFormatLoginValid() {
        String result = DataSanitizerUtil.formatLogin("  User_01  ");
        assertEquals("user_01", result);
    }

    // Тест 4 (негативный для formatLogin — длина меньше 3 символов после trim)
    @Test
    void testFormatLoginTooShort() {
        assertThrows(IllegalArgumentException.class, () -> {
            DataSanitizerUtil.formatLogin(" ab ");
        });
    }
}