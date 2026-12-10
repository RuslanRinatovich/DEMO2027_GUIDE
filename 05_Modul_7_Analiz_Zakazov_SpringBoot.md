[← Модуль 6. Написание запросов к БД (04_Modul_6_Analiticheskie_Zaprosy.md)](./06_Modul_6_Analiticheskie_Zaprosy.md) | [На главную (README.md)](./README.md) | [Перейти к Модулю 8. Разработка руководства пользователя →](./06_Modul_8_Rukovodstvo_Polzovatelya.md)

---

# 💻 Модуль 7. Разработка модулей программного обеспечения (`order-manager`)

> **Назначение документа:** Подробное пошаговое руководство по выполнению **Модуля 7** демонстрационного экзамена (09.02.07): разработка веб-модуля анализа заказов **`order-manager`** на стеке **Java 17 + Spring Boot 3.2.5 + Spring Data JPA + Thymeleaf + PostgreSQL**, настройка подключения к БД, реализация сортировки, фильтрации, поиска с подсветкой, расчёта статистики, отладка в IntelliJ IDEA и обработка исключений.
>
> **Максимум баллов:** **21** (критерии 7.1–7.11) | **Рекомендуемое время:** **60 мин**

---

## 📑 Содержание

- [1. Условия задания и требования ТЗ](#1-условия-задания-и-требования-тз)
- [2. Архитектура приложения (MVC)](#2-архитектура-приложения-mvc)
- [3. Шаг 1. Создание проекта и структура файлов](#3-шаг-1-создание-проекта-и-структура-файлов)
- [4. Шаг 2. Конфигурация Maven (`pom.xml`)](#4-шаг-2-конфигурация-maven-pomxml)
- [5. Шаг 3. Подключение к PostgreSQL (`application.properties`)](#5-шаг-3-подключение-к-postgresql-applicationproperties)
- [6. Шаг 4. Создание модели данных (`Order.java`)](#6-шаг-4-создание-модели-данных-orderjava)
- [7. Шаг 5. Слой доступа к данным (`OrderRepository.java`)](#7-шаг-5-слой-доступа-к-данным-orderrepositoryjava)
- [8. Шаг 6. Контроллер и обработка ошибок (`OrderController.java`)](#8-шаг-6-контроллер-и-обработка-ошибок-ordercontrollerjava)
- [9. Шаг 7. Веб-интерфейс и подсветка поиска (`index.html`)](#9-шаг-7-веб-интерфейс-и-подсветка-поиска-indexhtml)
- [10. Шаг 8. Точка входа и запуск (`OrderApplication.java`)](#10-шаг-8-точка-входа-и-запуск-orderapplicationjava)
- [11. Пошаговая отладка и проверка в IntelliJ IDEA](#11-пошаговая-отладка-и-проверка-в-intellij-idea)
- [12. Критерии оценивания и чек-лист самопроверки](#12-критерии-оценивания-и-чек-лист-самопроверки)

---

## 1. Условия задания и требования ТЗ

### 🎯 Задача
Создайте программный веб-модуль **`order-manager`** для анализа информации о заказах клиентов из созданной базы данных PostgreSQL.

**Необходимые приложения:**
- [Приложения к Модулю 7 (`Pri_OZ_KOD_M7.rar`)](./resources/Pri_OZ_KOD_M7.rar)
- [Готовое приложение можно найти в папке [demo2026-app](resources/app/demo2026-app)]

**Макет окна приложения представлен на рисунке:**

![Макет окна приложения](images/m7/2.png)

### 📌 Требуемый функционал и характеристики

| Функция / Требование | Требуемое поведение системы |
|:---------------------|:----------------------------|
| **Сортировка** | Пользователь выбирает поле сортировки (*Заказчик*, *Город*, *Сумма*) и направление (*По возрастанию*, *По убыванию*). После переключения радиокнопки таблица мгновенно перестраивается |
| **Фильтрация** | Выбор клиента из выпадающего списка → нажатие кнопки **«Фильтровать»** → отображаются заказы только выбранного клиента. Кнопка **«Показать все»** сбрасывает фильтр |
| **Поиск** | Ввод строки поиска → нажатие кнопки **«Найти»** → фильтрация строк и **выделение цветом** ячеек, содержащих совпадение |
| **Статистика** | Для любой текущей выборки под таблицей отображается **общее количество заказов** и **общая сумма заказов** |
| **Надёжность и отладка** | Использованы отладка и обработка исключительных ситуаций (`try-catch`), приложение не завершается аварийно при сбоях БД или пустых данных |
| **Оформление проекта** | Соблюдены название приложения (`order-manager`), файловая структура, структура пакетов, обратная связь с пользователем и комментарии в коде |

---

## 2. Архитектура приложения (MVC)

Приложение построено по классическому архитектурному паттерну **MVC (Model – View – Controller)** с чётким разделением ответственности между слоями:

```text
[ Браузер (index.html) ] 
        │  1. HTTP-запрос (фильтр, поиск, сортировка)
        ▼
[ OrderController ]      ◄── Принимает параметры, ловит ошибки (try-catch), считает статистику
        │  2. Вызов метода репозитория
        ▼
[ OrderRepository ]      ◄── Выполняет нативный SQL-запрос с JOIN, WHERE, GROUP BY и ORDER BY
        │  3. Запрос к СУБД
        ▼
[ База данных PostgreSQL ] (таблицы: customer_orders, organizations, order_items)
```

| Слой / Файл | Назначение |
|:------------|:-----------|
| **Entity (`Order.java`)** | Связывает Java-приложение с таблицей БД `customer_orders` |
| **Repository (`OrderRepository.java`)** | Отвечает за получение, объединение, фильтрацию и сортировку данных на стороне СУБД |
| **Controller (`OrderController.java`)** | Обрабатывает нажатия кнопок, подсчитывает итоговые показатели и защищает программу от аварийного завершения |
| **View (`index.html`)** | HTML-страница с шаблонизатором **Thymeleaf**, отрисовывающая интерфейс по макету и подсвечивающая найденные ячейки |

---

## 3. Шаг 1. Создание проекта и структура файлов

1. Запустите **IntelliJ IDEA**.
2. Нажмите **File → New → Project** (или **New Project** на стартовом экране).
3. Выберите генератор **Spring Initializr** (или пустой **Maven**-проект), укажите:
   - **Name:** `demo2026-app` (или `order-manager`)
   - **Language:** `Java`
   - **Type:** `Maven`
   - **Group:** `com.orderapp`
   - **Artifact:** `order-manager`
   - **JDK:** `17`
4. Нажмите **Create** и приведите структуру каталогов и пакетов строго к следующему виду:

```text
demo2026-app/
├── pom.xml                                        # Зависимости и настройки сборки Maven
└── src/
    └── main/
        ├── java/com/orderapp/
        │   ├── OrderApplication.java              # Главный класс запуска приложения
        │   ├── controller/
        │   │   └── OrderController.java           # Обработка маршрутов и бизнес-логика
        │   ├── entity/
        │   │   └── Order.java                     # JPA-сущность таблицы customer_orders
        │   └── repository/
        │       └── OrderRepository.java           # Интерфейс с SQL-запросами
        └── resources/
            ├── application.properties             # Настройки порта и подключения к PostgreSQL
            └── templates/
                └── index.html                     # HTML-шаблон интерфейса пользователя
```

> 📸 *[Место для скриншота дерева проекта в панели Project в IntelliJ IDEA]*  
> `![Структура проекта в IntelliJ IDEA](./images/m7_step_01_project_tree.png)`

---

## 4. Шаг 2. Конфигурация Maven (`pom.xml`)

Файл `pom.xml` управляет библиотеками проекта. Подключаем 4 ключевых стартера:
1. **`spring-boot-starter-web`** — запускает встроенный веб-сервер Tomcat и веб-контроллеры.
2. **`spring-boot-starter-thymeleaf`** — HTML-шаблонизатор для подстановки данных из Java в страницу.
3. **`spring-boot-starter-data-jpa`** — работа с базой данных и выполнение SQL-запросов.
4. **`postgresql`** — JDBC-драйвер для соединения Java с СУБД PostgreSQL.

Откройте `pom.xml` в корне проекта и замените его содержимое:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.orderapp</groupId>
    <artifactId>order-manager</artifactId>
    <version>1.0.0</version>
    <name>order-manager</name>
    <description>Управление заказами</description>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.5</version>
        <relativePath/>
    </parent>

    <properties>
        <java.version>17</java.version>
    </properties>

    <dependencies>
        <!-- Веб-сервер и MVC -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <!-- HTML-шаблонизатор Thymeleaf -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-thymeleaf</artifactId>
        </dependency>
        <!-- Работа с БД через JPA -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <!-- Драйвер PostgreSQL -->
        <dependency>
            <groupId>org.postgresql</groupId>
            <artifactId>postgresql</artifactId>
            <scope>runtime</scope>
        </dependency>
        <!-- Автоперезапуск при разработке -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-devtools</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

> 💡 **Подсказка:** После сохранения `pom.xml` нажмите в правом верхнем углу редактора IntelliJ IDEA иконку **Load Maven Changes** (синяя буква **`m`** со стрелками или сочетание **`Ctrl + Shift + O`**), чтобы загрузить все зависимости.

---

## 5. Шаг 3. Подключение к PostgreSQL (`application.properties`)

В папке `src/main/resources/` откройте файл `application.properties` и укажите параметры подключения к вашей базе данных.

> 💡 **Напоминание про параметры подключения:**
> - **В колледже:** укажите IP сервера (`192.168.2.75:5432` или `192.168.2.202:5432`), вашу базу (`demo1`) и учётные данные из списка группы ([235 группа](./docs/215.md) / [237 группа](./docs/277.md)).
> - **Дома:** замените адрес на `jdbc:postgresql://localhost:5432/имя_вашей_бд` и укажите свой локальный логин и пароль.

```properties
# Имя приложения и порт веб-сервера
spring.application.name=order-manager
server.port=8080

# Параметры подключения к PostgreSQL (замените IP, порт, имя БД, логин и пароль на свои)
spring.datasource.url=jdbc:postgresql://192.168.2.75:5432/demo1
spring.datasource.username=user1
spring.datasource.password=FR3VMU
spring.datasource.driver-class-name=org.postgresql.Driver

# Настройки JPA: none запрещает изменять структуру существующей БД экзамена
spring.jpa.hibernate.ddl-auto=none
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect

# Отключение кэша Thymeleaf, чтобы правки в index.html применялись сразу после обновления страницы
spring.thymeleaf.cache=false
```

---

## 6. Шаг 4. Создание модели данных (`Order.java`)

1. В папке `src/main/java/com/orderapp/` создайте пакет **`entity`** (правый клик по `com.orderapp` → **New → Package** → `entity`).
2. Внутри пакета `entity` создайте Java-класс **`Order`** (**New → Java Class** → `Order`).

> **Зачем это нужно:** Spring Data JPA требует наличия хотя бы одной `@Entity`-сущности, привязанной к таблице базы данных, чтобы инициализировать интерфейс `JpaRepository`.

```java
package com.orderapp.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * Сущность, отображающая таблицу заказов customer_orders из базы данных.
 */
@Entity
@Table(name = "customer_orders")
public class Order {

    @Id
    private Long id;

    @Column(name = "order_number")
    private String orderNumber;

    @Column(name = "order_date")
    private LocalDate orderDate;

    @Column(name = "organization_customer_id")
    private Integer customerId;

    @Column(name = "organization_executor_id")
    private Integer executorId;

    // Пустой конструктор обязателен для корректной работы JPA/Hibernate
    public Order() {}

    // Геттеры
    public Long getId() { return id; }
    public String getOrderNumber() { return orderNumber; }
    public LocalDate getOrderDate() { return orderDate; }
    public Integer getCustomerId() { return customerId; }
    public Integer getExecutorId() { return executorId; }

    // Сеттеры
    public void setId(Long id) { this.id = id; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
    public void setOrderDate(LocalDate orderDate) { this.orderDate = orderDate; }
    public void setCustomerId(Integer customerId) { this.customerId = customerId; }
    public void setExecutorId(Integer executorId) { this.executorId = executorId; }
}
```

---

## 7. Шаг 5. Слой доступа к данным (`OrderRepository.java`)

1. В пакете `com.orderapp` создайте пакет **`repository`**.
2. Внутри него создайте интерфейс **`OrderRepository`** (**New → Java Class** → выберите **Interface** → `OrderRepository`).

### Разбор SQL-запроса (важно для защиты работы)

| Элемент запроса | Назначение и как работает |
|:----------------|:--------------------------|
| **Индексы массива `Object[]`** | Запрос возвращает 7 столбцов в массив `row`:<br>• `row[0]` — `id` заказа<br>• `row[1]` — `order_number` (номер заказа)<br>• `row[2]` — `order_date` (дата заказа)<br>• `row[3]` — `customer_name` (название организации-заказчика)<br>• `row[4]` — `city` (адрес/город из таблицы `organizations`)<br>• `row[5]` — `phone` (телефон заказчика)<br>• `row[6]` — `order_sum` (итоговая сумма заказа) |
| **`LEFT JOIN order_items` + `COALESCE(..., 0)`** | Гарантирует, что даже если в заказе пока нет товарных позиций, он не пропадёт из списка, а его сумма будет равна `0` |
| **Универсальный поиск (`LOWER` + `LIKE`)** | Приводит и данные из БД, и строку поиска к нижнему регистру, поэтому поиск работает независимо от регистра букв |
| **Динамическая сортировка (`ORDER BY CASE...`)** | Позволяет безопасно менять поле и направление сортировки внутри одного параметризованного SQL-запроса (защита от SQL-инъекций) |

```java
package com.orderapp.repository;

import com.orderapp.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

/**
 * Репозиторий для выполнения запросов к таблицам заказов, организаций и позиций заказа.
 */
public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query(value = """
        SELECT 
            o.id,
            o.order_number,
            o.order_date,
            c.name as customer_name,
            c.address as city,
            c.phone,
            COALESCE(SUM(oi.quantity * oi.price_at_sale), 0) as order_sum
        FROM customer_orders o
        JOIN organizations c ON o.organization_customer_id = c.id
        LEFT JOIN order_items oi ON o.id = oi.customer_order_id
        WHERE (:customer IS NULL OR :customer = '' OR c.name = :customer)
        AND (:search IS NULL OR :search = '' OR 
             LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%')) OR
             LOWER(c.address) LIKE LOWER(CONCAT('%', :search, '%')) OR
             LOWER(c.phone) LIKE LOWER(CONCAT('%', :search, '%')) OR
             CAST(o.order_date AS TEXT) LIKE CONCAT('%', :search, '%'))
        GROUP BY o.id, o.order_number, o.order_date, c.name, c.address, c.phone
        ORDER BY 
            CASE WHEN :sortField = 'customer_name' AND :sortDir = 'asc' THEN c.name END ASC,
            CASE WHEN :sortField = 'customer_name' AND :sortDir = 'desc' THEN c.name END DESC,
            CASE WHEN :sortField = 'city' AND :sortDir = 'asc' THEN c.address END ASC,
            CASE WHEN :sortField = 'city' AND :sortDir = 'desc' THEN c.address END DESC,
            CASE WHEN :sortField = 'order_sum' AND :sortDir = 'asc' THEN COALESCE(SUM(oi.quantity * oi.price_at_sale), 0) END ASC,
            CASE WHEN :sortField = 'order_sum' AND :sortDir = 'desc' THEN COALESCE(SUM(oi.quantity * oi.price_at_sale), 0) END DESC,
            o.order_date DESC
        """, nativeQuery = true)
    List<Object[]> findOrders(
            @Param("customer") String customer,
            @Param("search") String search,
            @Param("sortField") String sortField,
            @Param("sortDir") String sortDir
    );

    /**
     * Получает уникальный отсортированный список клиентов-покупателей для выпадающего списка.
     */
    @Query(value = "SELECT DISTINCT name FROM organizations WHERE is_buyer = true ORDER BY name", nativeQuery = true)
    List<String> findAllCustomers();
}
```

---

## 8. Шаг 6. Контроллер и обработка ошибок (`OrderController.java`)

1. В пакете `com.orderapp` создайте пакет **`controller`**.
2. Внутри него создайте класс **`OrderController`**.

### Ключевые особенности реализации:
1. **Сохранение состояния фильтров:** когда пользователь переключает радиокнопку сортировки, выбранный клиент (`customer`) и строка поиска (`search`) не сбрасываются, потому что передаются вместе с формой.
2. **Кодирование кириллицы (`URLEncoder`):** при редиректе в URL русские буквы и пробелы корректно кодируются в UTF-8, чтобы сервер не выдал ошибку `400 Bad Request`.
3. **Безопасный подсчёт суммы:** использование `new BigDecimal(row[6].toString())` защищает от ошибки `ClassCastException`, если драйвер БД вернёт число в формате `Double`, `Long` или `BigDecimal`.
4. **Блок `try-catch`:** перехватывает исключения при работе с базой данных, выводит информацию в консоль для разработчика и передаёт понятное уведомление `errorMessage` пользователю на экран.

```java
package com.orderapp.controller;

import com.orderapp.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

/**
 * Контроллер веб-интерфейса для управления отображением, фильтрацией,
 * поиском и сортировкой заказов.
 */
@Controller
public class OrderController {

    @Autowired
    private OrderRepository orderRepository;

    /**
     * Главная страница приложения. Принимает параметры фильтрации, поиска и сортировки.
     */
    @GetMapping("/")
    public String index(
            @RequestParam(required = false) String customer,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String sortField,
            @RequestParam(required = false) String sortDir,
            Model model
    ) {
        // Устанавливаем параметры сортировки по умолчанию при первом открытии
        if (sortField == null || sortField.isEmpty()) sortField = "customer_name";
        if (sortDir == null || sortDir.isEmpty()) sortDir = "asc";

        List<Object[]> rows = Collections.emptyList();
        List<String> customers = Collections.emptyList();

        // Обработка исключений: приложение не завершится аварийно при сбое подключения к БД
        try {
            rows = orderRepository.findOrders(customer, search, sortField, sortDir);
            customers = orderRepository.findAllCustomers();
        } catch (Exception e) {
            System.err.println("Ошибка при обращении к базе данных: " + e.getMessage());
            model.addAttribute("errorMessage",
                    "Не удалось загрузить данные из базы данных. Проверьте подключение к серверу PostgreSQL.");
        }

        // Расчёт статистики по текущей выборке
        int totalOrders = rows.size();
        BigDecimal totalSum = BigDecimal.ZERO;
        for (Object[] row : rows) {
            if (row[6] != null) {
                BigDecimal sum = new BigDecimal(row[6].toString());
                totalSum = totalSum.add(sum);
            }
        }

        // Передаём все данные и текущие состояния элементов управления в шаблон index.html
        model.addAttribute("orders", rows);
        model.addAttribute("customers", customers);
        model.addAttribute("selectedCustomer", customer);
        model.addAttribute("searchText", search);
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("totalOrders", totalOrders);
        model.addAttribute("totalSum", totalSum);

        return "index";
    }

    /**
     * Обработка нажатия кнопки «Фильтровать».
     */
    @PostMapping("/filter")
    public String filter(@RequestParam(required = false) String customer) {
        if (customer == null || customer.isEmpty()) {
            return "redirect:/";
        }
        String encoded = URLEncoder.encode(customer, StandardCharsets.UTF_8);
        return "redirect:/?customer=" + encoded;
    }

    /**
     * Обработка нажатия кнопки «Показать все» (сброс фильтров и поиска).
     */
    @PostMapping("/reset")
    public String reset() {
        return "redirect:/";
    }

    /**
     * Обработка нажатия кнопки «Найти».
     */
    @PostMapping("/search")
    public String search(@RequestParam(required = false) String searchText) {
        if (searchText == null || searchText.isEmpty()) {
            return "redirect:/";
        }
        String encoded = URLEncoder.encode(searchText, StandardCharsets.UTF_8);
        return "redirect:/?search=" + encoded;
    }
}
```

---

## 9. Шаг 7. Веб-интерфейс и подсветка поиска (`index.html`)

В папке `src/main/resources/templates/` создайте файл **`index.html`** (правый клик по папке `templates` → **New → HTML File** → `index.html`).

### Как реализованы требования ТЗ в шаблоне:
1. **Автоматическая сортировка при клике:** на каждую радиокнопку добавлено событие `onchange="this.form.submit()"`. Как только пользователь переключает поле или направление сортировки, форма сразу отправляется на сервер.
2. **Сохранение контекста:** скрытые поля `<input type="hidden" name="customer" ...>` и `<input type="hidden" name="search" ...>` внутри формы сортировки позволяют сортировать уже отфильтрованный список заказов.
3. **Подсветка ячеек цветом при поиске:** используется встроенная утилита Thymeleaf `#strings.containsIgnoreCase(значение, searchText)`. Если ячейка содержит искомый текст, ей автоматически присваивается CSS-класс `.highlight` (ярко-жёлтый фон).
4. **Обратная связь с пользователем:** если возникла ошибка БД (`errorMessage`), сверху выводится красный предупреждающий блок; если по фильтру ничего не найдено — в таблице отображается строка *«Нет данных»*.

```html
<!DOCTYPE html>
<html lang="ru" xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Заказы — Управление заказами</title>
    <style>
        * {
            box-sizing: border-box;
            font-family: "Segoe UI", Tahoma, Geneva, Verdana, sans-serif;
        }
        body {
            background-color: #f4f6f9;
            margin: 0;
            padding: 24px;
            color: #222;
        }
        .container {
            max-width: 1150px;
            margin: 0 auto;
            background: #ffffff;
            padding: 24px 30px;
            border-radius: 8px;
            box-shadow: 0 2px 10px rgba(0, 0, 0, 0.08);
        }
        h2 {
            margin-top: 0;
            margin-bottom: 20px;
            color: #1f2d3d;
            border-bottom: 2px solid #e9ecef;
            padding-bottom: 10px;
        }
        .error-banner {
            background-color: #f8d7da;
            color: #842029;
            border: 1px solid #f5c2c7;
            padding: 12px 16px;
            border-radius: 6px;
            margin-bottom: 18px;
            font-weight: 500;
        }
        .controls-panel {
            display: flex;
            flex-wrap: wrap;
            gap: 20px;
            background-color: #f8f9fa;
            padding: 16px;
            border-radius: 6px;
            border: 1px solid #dee2e6;
            margin-bottom: 20px;
            align-items: center;
        }
        .control-group {
            display: flex;
            flex-wrap: wrap;
            align-items: center;
            gap: 10px;
        }
        .control-group strong {
            margin-right: 4px;
            color: #333;
        }
        .radio-label {
            display: inline-flex;
            align-items: center;
            gap: 4px;
            cursor: pointer;
            background: #fff;
            padding: 5px 10px;
            border: 1px solid #ced4da;
            border-radius: 4px;
            font-size: 14px;
        }
        .radio-label:hover {
            background-color: #eef2f7;
        }
        .divider {
            width: 1px;
            height: 28px;
            background-color: #ced4da;
        }
        select, input[type="text"] {
            padding: 7px 12px;
            border: 1px solid #ced4da;
            border-radius: 4px;
            font-size: 14px;
            min-width: 220px;
        }
        button {
            padding: 7px 15px;
            border: none;
            border-radius: 4px;
            font-size: 14px;
            cursor: pointer;
            font-weight: 500;
            transition: background-color 0.2s;
        }
        .btn-primary {
            background-color: #0d6efd;
            color: #fff;
        }
        .btn-primary:hover {
            background-color: #0b5ed7;
        }
        .btn-secondary {
            background-color: #6c757d;
            color: #fff;
        }
        .btn-secondary:hover {
            background-color: #5c636a;
        }
        .btn-success {
            background-color: #198754;
            color: #fff;
        }
        .btn-success:hover {
            background-color: #157347;
        }
        table {
            width: 100%;
            border-collapse: collapse;
            margin-bottom: 18px;
            font-size: 14px;
        }
        th, td {
            border: 1px solid #dee2e6;
            padding: 10px 12px;
            text-align: left;
        }
        th {
            background-color: #e9ecef;
            font-weight: 600;
            color: #212529;
        }
        tr:nth-child(even) {
            background-color: #fcfcfd;
        }
        tr:hover {
            background-color: #f1f5f9;
        }
        .empty-row {
            text-align: center;
            color: #6c757d;
            font-style: italic;
            padding: 20px;
        }
        .highlight {
            background-color: #fff3cd !important;
            font-weight: 600;
            color: #664d03;
        }
        .stats-bar {
            display: flex;
            gap: 30px;
            background-color: #eef4ff;
            border: 1px solid #cfe2ff;
            padding: 12px 18px;
            border-radius: 6px;
            font-size: 15px;
            color: #084298;
        }
    </style>
</head>
<body>

<div class="container">
    <h2>Работа с заказами</h2>

    <!-- Вывод сообщения об ошибке, если БД недоступна -->
    <div th:if="${errorMessage != null}" class="error-banner" th:text="${errorMessage}"></div>

    <!-- Блок 1: Сортировка (срабатывает автоматически при переключении радиокнопок) -->
    <div class="controls-panel">
        <form th:action="@{/}" method="get" class="control-group">
            <!-- Сохраняем текущие фильтр и поиск при переключении сортировки -->
            <input type="hidden" name="customer" th:if="${selectedCustomer != null}" th:value="${selectedCustomer}">
            <input type="hidden" name="search" th:if="${searchText != null}" th:value="${searchText}">

            <strong>Сортировать по:</strong>
            <label class="radio-label">
                <input type="radio" name="sortField" value="customer_name"
                       th:checked="${sortField == 'customer_name'}"
                       onchange="this.form.submit()"> Заказчик
            </label>
            <label class="radio-label">
                <input type="radio" name="sortField" value="city"
                       th:checked="${sortField == 'city'}"
                       onchange="this.form.submit()"> Город
            </label>
            <label class="radio-label">
                <input type="radio" name="sortField" value="order_sum"
                       th:checked="${sortField == 'order_sum'}"
                       onchange="this.form.submit()"> Сумма
            </label>

            <div class="divider"></div>

            <label class="radio-label">
                <input type="radio" name="sortDir" value="asc"
                       th:checked="${sortDir == 'asc'}"
                       onchange="this.form.submit()"> По возрастанию
            </label>
            <label class="radio-label">
                <input type="radio" name="sortDir" value="desc"
                       th:checked="${sortDir == 'desc'}"
                       onchange="this.form.submit()"> По убыванию
            </label>
        </form>
    </div>

    <!-- Блок 2: Фильтрация по клиенту и Поиск -->
    <div class="controls-panel" style="justify-content: space-between;">
        <!-- Фильтр по клиенту -->
        <div class="control-group">
            <form th:action="@{/filter}" method="post" class="control-group">
                <select name="customer">
                    <option value="">Все заказчики</option>
                    <option th:each="cust : ${customers}"
                            th:value="${cust}"
                            th:text="${cust}"
                            th:selected="${cust == selectedCustomer}">
                    </option>
                </select>
                <button type="submit" class="btn-primary">Фильтровать</button>
            </form>

            <form th:action="@{/reset}" method="post">
                <button type="submit" class="btn-secondary">Показать все</button>
            </form>
        </div>

        <!-- Поиск с подсветкой ячеек -->
        <form th:action="@{/search}" method="post" class="control-group">
            <input type="text" name="searchText" placeholder="Введите текст для поиска..."
                   th:value="${searchText}">
            <button type="submit" class="btn-success">Найти</button>
        </form>
    </div>

    <!-- Блок 3: Таблица заказов -->
    <table>
        <thead>
        <tr>
            <th>Заказчик</th>
            <th>Город</th>
            <th>Телефон</th>
            <th>Дата</th>
            <th>Сумма</th>
        </tr>
        </thead>
        <tbody>
        <!-- Если список пуст -->
        <tr th:if="${#lists.isEmpty(orders)}">
            <td colspan="5" class="empty-row">Нет данных</td>
        </tr>

        <!-- Перебор строк результата SQL-запроса:
             row[2] = order_date, row[3] = customer_name, row[4] = city, row[5] = phone, row[6] = order_sum -->
        <tr th:each="row : ${orders}">
            <!-- Заказчик -->
            <td th:text="${row[3]}"
                th:classappend="${searchText != null and !searchText.isEmpty() and row[3] != null and #strings.containsIgnoreCase(row[3].toString(), searchText)} ? 'highlight' : ''">
            </td>

            <!-- Город -->
            <td th:text="${row[4]}"
                th:classappend="${searchText != null and !searchText.isEmpty() and row[4] != null and #strings.containsIgnoreCase(row[4].toString(), searchText)} ? 'highlight' : ''">
            </td>

            <!-- Телефон -->
            <td th:text="${row[5]}"
                th:classappend="${searchText != null and !searchText.isEmpty() and row[5] != null and #strings.containsIgnoreCase(row[5].toString(), searchText)} ? 'highlight' : ''">
            </td>

            <!-- Дата -->
            <td th:text="${row[2]}"
                th:classappend="${searchText != null and !searchText.isEmpty() and row[2] != null and #strings.containsIgnoreCase(row[2].toString(), searchText)} ? 'highlight' : ''">
            </td>

            <!-- Сумма -->
            <td th:text="${row[6]}"></td>
        </tr>
        </tbody>
    </table>

    <!-- Блок 4: Статистика по текущей выборке -->
    <div class="stats-bar">
        <div><strong>Всего заказов: <span th:text="${totalOrders}">0</span></strong></div>
        <div><strong>Общая сумма: <span th:text="${totalSum}">0</span></strong></div>
    </div>
</div>

</body>
</html>
```

---

## 10. Шаг 8. Точка входа и запуск (`OrderApplication.java`)

В корневом пакете `com.orderapp` создайте главный класс приложения **`OrderApplication`**, который запускает встроенный веб-сервер и контекст Spring Boot:

```java
package com.orderapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Главный класс запуска Spring Boot приложения «Управление заказами».
 */
@SpringBootApplication
public class OrderApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrderApplication.class, args);
        System.out.println("""
        Программа запущена!
        Доступно по адресу: http://localhost:8080""");
    }
}
```

### Пошаговый запуск приложения:
1. Откройте файл `OrderApplication.java` и нажмите зелёную треугольную кнопку **Run** напротив метода `main` (или комбинацию клавиш **`Shift + F10`**).
2. Дождитесь появления в нижней панели **Run** сообщения: `Программа запущена! Доступно по адресу: http://localhost:8080`.
3. Откройте браузер и перейдите по адресу **`http://localhost:8080`**.

> 📸 *[Место для скриншота работающего веб-приложения в браузере с открытой таблицей и статистикой]*  
> ![Работающее приложение в браузере](./images/m7/m7_step_02_browser_ui.png)

---

## 11. Пошаговая отладка и проверка в IntelliJ IDEA

Для подтверждения выполнения критерия **7.11** (*«Использование отладки и обработки исключительных ситуаций»*) выполните следующие действия:

| Шаг | Что нажать и сделать в IntelliJ IDEA |                                     Скриншот                                     |
|:---:|:-------------------------------------|:--------------------------------------------------------------------------------:|
| **1** | Откройте файл `OrderController.java` и кликните мышью по левому полю (рядом с номером строки) на строке `int totalOrders = rows.size();` — появится красный кружок **точки останова (Breakpoint)** | ![Установка Breakpoint в OrderController](./images/m7/m7_step_03_breakpoint.png) |
| **2** | Остановите обычный запуск (`Ctrl + F2`) и запустите проект в режиме отладки: нажмите на иконку **зелёного жука (Debug)** в верхней панели (или клавишу **`Shift + F9`**) |                                        —                                         |
| **3** | Откройте или обновите страницу `http://localhost:8080` в браузере (`F5`). Выполнение программы остановится на строке с точкой останова, а внизу откроется панель **Debugger → Variables** |                                        —                                         |
| **4** | Раскройте в панели **Variables** список `rows` и переменные `sortField`, `customer`, `search` — убедитесь, что данные из БД корректно загружены в память |    ![Панель Variables в режиме Debug](./images/m7/m7_step_04_debug_vars.png)     |
| **5** | Нажмите **Resume Program (`F9`)** для продолжения работы и снимите точку останова кликом по красному кружку |                                        —                                         |

### Проверка обработки исключений (`try-catch`)
1. Временно укажите в `application.properties` неверный пароль БД (например, `spring.datasource.password=wrong_pass`) и перезапустите приложение (`Shift + F10`).
2. Обновите `http://localhost:8080`: приложение не завершится аварийно с системной ошибкой `Whitelabel Error Page`, а выведет красное предупреждение *«Не удалось загрузить данные из базы данных...»* и отобразит `Всего заказов: 0`.
3. Верните правильный пароль в `application.properties` и снова запустите приложение.

> 📸 *[Место для скриншота корректного сообщения об ошибке при недоступности БД]*  
> ![Обработка исключения при сбое БД](./images/m7/m7_step_05_error_handling.png)

---

## 12. Критерии оценивания и чек-лист самопроверки

### 📊 Критерии оценивания Модуля 7

| Код | Критерий (оцениваемые действия) | Макс. балл |
|:---:|:--------------------------------|:----------:|
| **7.1** | Создание окна приложения (на основании макета), которое позволяет просматривать данные из базы данных | 2 |
| **7.2** | Отображение данных из базы данных | 4 |
| **7.3** | Разработка необходимого функционала (сортировка) | 2 |
| **7.4** | Разработка необходимого функционала (фильтрация) | 2 |
| **7.5** | Разработка необходимого функционала (поиск данных) | 2 |
| **7.6** | Разработка необходимого функционала (отображение итоговых значений) | 2 |
| **7.7** | Соблюдение требований к разработке приложения (оформление кода, комментарии) | 1 |
| **7.8** | Соблюдение требований к разработке приложения (название приложения, файловая структура и структура проекта) | 1 |
| **7.9** | Соблюдение требований к разработке приложения (макет и технические характеристики) | 1 |
| **7.10** | Соблюдение требований к разработке приложения (обратная связь с пользователем) | 1 |
| **7.11** | Использование отладки и обработки исключительных ситуаций, что позволяет исключить фатальные ошибки при работе приложения, а также приложение аварийно не завершает работу | 3 |
| **Итого** | **Максимум за Модуль 7** | **21** |

### ✅ Чек-лист перед переходом к Модулю 8
- [ ] Радиокнопки сортировки перестраивают таблицу сразу после переключения (`onchange="this.form.submit()"`).
- [ ] Кнопка **«Фильтровать»** оставляет заказы выбранного клиента, а **«Показать все»** возвращает полный список.
- [ ] Кнопка **«Найти»** отбирает подходящие строки и подсвечивает жёлтым цветом ячейки с совпадениями.
- [ ] Поля **«Всего заказов»** и **«Общая сумма»** корректно пересчитываются при любом фильтре или поиске.
- [ ] Проведена отладка (`Debug`) с точкой останова и проверена обработка ошибок (`try-catch`) при недоступности БД.
- [ ] Код оформлен с комментариями на русском языке, структура пакетов и имя приложения (`order-manager`) соответствуют заданию.

---

[← Модуль 6. Написание запросов к БД (06_Modul_6_Analiticheskie_Zaprosy.md)](./06_Modul_6_Analiticheskie_Zaprosy.md) | [На главную (README.md)](./README.md) | [Перейти к Модулю 8. Разработка руководства пользователя →](./08_Modul_8_Rukovodstvo_Polzovatelya.md)
