[← Модули 1–3. Администрирование и защита БД (01_Moduli_1_3_Administrirovanie_BD.md)](01_Moduli_1_3_Administrirovanie_BD.md) | [На главную (README.md)](README.md) | [Перейти к Модулю 5. Хранимые функции →](03_Modul_5_Protsedury_i_Triggery.md)

---

# 🗂️ Модуль 4. Проектирование и реализация базы данных на основе ER-диаграммы (2026)

> **Назначение документа:** Полный пошаговый разбор выполнения **Модуля 4** (вариант 2026 года): анализ входных документов заказчика из архива [`Pri_OZ_KOD_M4.rar`](./resources/Pri_OZ_KOD_M4.rar), проектирование структуры БД в **3 нормальной форме (3НФ)**, построение ER-диаграммы (Mermaid и Microsoft Visio в формат `.pdf`), развёртывание БД в PostgreSQL через **DBeaver** и заполнение тестовыми данными.
>
> **Максимум баллов:** **13** (критерии 4.1–4.6) | **Рекомендуемое время:** **30 мин**

---

## 📑 Содержание

- [1. Условия задания и разбор файлов заказчика](#1-условия-задания-и-разбор-файлов-заказчика)
- [2. Проектирование структуры БД и ER-диаграмма (Mermaid)](#2-проектирование-структуры-бд-и-er-диаграмма-mermaid)
- [3. Оформление ER-диаграммы в Microsoft Visio (экспорт в PDF)](#3-оформление-er-диаграммы-в-microsoft-visio-экспорт-в-pdf)
- [4. Пошаговое создание БД и подключение через DBeaver](#4-пошаговое-создание-бд-и-подключение-через-dbeaver)
- [5. SQL-скрипт создания таблиц (DDL) и заполнения тестовыми данными (DML)](#5-sql-скрипт-создания-таблиц-ddl-и-заполнения-тестовыми-данными-dml)
- [6. Критерии оценивания и чек-лист самопроверки](#6-критерии-оценивания-и-чек-лист-самопроверки)

---

## 1. Условия задания и разбор файлов заказчика

### 🎯 Задача
На основании документов заказчика спроектировать ER-диаграмму для информационной системы производства и реализации продукции, реализовать структуру в выбранной СУБД (PostgreSQL) и заполнить таблицы тестовыми данными (**не менее 3 записей** в каждую таблицу).

> ⚠️ **Важно по условию 2026 года:** Данные из файлов ресурсов напрямую импортировать не нужно — на их основе проектируется схема БД и формируются тестовые записи (минимум 3 строки в каждую таблицу).

### 📂 Необходимые приложения и анализ исходных документов

- **Архив с документами заказчика:** [Приложения к Модулю 4 (`Pri_OZ_KOD_M4.rar`)](./resources/Pri_OZ_KOD_M4.rar)

В архиве [`Pri_OZ_KOD_M4.rar`](./resources/Pri_OZ_KOD_M4.rar) представлены 6 файлов с примерами документооборота хлебобулочного / молочного производства:

| Файл заказчика | Содержимое документа | Какие сущности и атрибуты выделяем |
|:---------------|:---------------------|:-----------------------------------|
| **Заказчик.json** | Справочник контрагентов (`id`, `name`, `inn`, `addres`, `phone`, `salesman`, `buyer`) | Таблица **`organizations`** (единый справочник организаций с флагами `is_salesman` — поставщик/исполнитель и `is_buyer` — покупатель) |
| **Заказ покупателя № 3.csv** | Шапка заказа (`№ 3 от 7 июня 2025 г.`, `Исполнитель`, `Заказчик`) и табличная часть (`Продукция`, `Кол-во`, `Ед. изм.`, `Цена`, `Сумма`) | Разделяем на две таблицы (3НФ):<br>• **`customer_orders`** (шапка заказа, дата, ссылки на заказчика и исполнителя)<br>• **`order_items`** (позиции заказа, количество, цена на момент продажи) |
| **Спецификация «Булочка с изюмом».csv** | Нормы расхода сырья на 1 шт. готовой продукции (`Изюм` — 0.02 кг, `Масло` — 0.02 кг, `Молоко` — 0.15 кг, `Яйца` — 0.25 шт, `Мука` — 0.1 кг, `Сода` — 0.005 шт) | Связь «многие-ко-многим» между продукцией и материалами → таблица **`product_materials`** (`product_id`, `material_id`, `quantity_per_product`) |
| **Производство № 1.csv** | Акт выпуска продукции по спецификации и списания материалов со склада | Подтверждает структуру связки **`products`** ↔ **`product_materials`** ↔ **`materials`** |
| **Расчёт себестоимости.csv** | Калькуляция себестоимости «Булочки с изюмом» исходя из норм расхода и цен материалов (`60.27 руб.`) | Обосновывает хранение актуальной цены сырья в **`materials`** (`price`) и расчёт себестоимости в Модуле 5 |
| **Цены.csv** | Прайс-лист на готовую продукцию и закупаемые материалы | Разделяем номенклатуру на два справочника:<br>• **`products`** (готовая продукция: наименование, ед. изм., цена)<br>• **`materials`** (сырьё и материалы: наименование, ед. изм., цена) |

---

## 2. Проектирование структуры БД и ER-диаграмма (Mermaid)

### 📐 Соблюдение требований нормализации (3НФ) и именования
- **Единый стиль именования:** `snake_case`, названия таблиц во множественном числе (`organizations`, `products`, `materials`, `product_materials`, `customer_orders`, `order_items`), столбцов — в единственном.
- **3 нормальная форма (3НФ):**
  - Контрагенты вынесены в отдельную таблицу `organizations` (исключено дублирование ИНН, адресов и телефонов в заказах).
  - Прайс-лист разделён на готовые изделия (`products`) и сырьё (`materials`).
  - Состав спецификаций (`product_materials`) и состав заказов (`order_items`) вынесены в отдельные таблицы-связки с внешними ключами (`FOREIGN KEY`).
  - Вычисляемые поля (`Сумма = Кол-во × Цена`) не хранятся в таблицах, а рассчитываются запросами/триггерами.

### 🗺️ ER-диаграмма базы данных

```mermaid
erDiagram
    organizations ||--o{ customer_orders : "заказчик (organization_customer_id)"
    organizations ||--o{ customer_orders : "исполнитель (organization_executor_id)"
    customer_orders ||--|{ order_items : "содержит позиции"
    products ||--o{ order_items : "входит в заказ"
    products ||--|{ product_materials : "состоит из (спецификация)"
    materials ||--o{ product_materials : "используется в"

    organizations {
        SERIAL id PK
        VARCHAR(255) name UK "Наименование организации"
        VARCHAR(20) inn "ИНН"
        TEXT address "Адрес"
        VARCHAR(20) phone "Телефон"
        BOOLEAN is_salesman "Флаг исполнителя/поставщика"
        BOOLEAN is_buyer "Флаг покупателя"
    }

    products {
        SERIAL id PK
        VARCHAR(255) name UK "Наименование продукции"
        VARCHAR(10) unit "Единица измерения"
        DECIMAL(10_2) price "Отпускная цена"
    }

    materials {
        SERIAL id PK
        VARCHAR(255) name UK "Наименование материала"
        VARCHAR(10) unit "Единица измерения"
        DECIMAL(10_2) price "Закупочная цена"
    }

    product_materials {
        INTEGER product_id PK, FK
        INTEGER material_id PK, FK
        DECIMAL(10_3) quantity_per_product "Норма расхода на 1 ед."
    }

    customer_orders {
        SERIAL id PK
        VARCHAR(50) order_number UK "Номер заказа"
        DATE order_date "Дата заказа"
        INTEGER organization_customer_id FK "ID заказчика"
        INTEGER organization_executor_id FK "ID исполнителя"
    }

    order_items {
        SERIAL id PK
        INTEGER customer_order_id FK "ID заказа"
        INTEGER product_id FK "ID продукции"
        DECIMAL(10_2) quantity "Количество"
        DECIMAL(10_2) price_at_sale "Цена на момент продажи"
    }
```

---

## 3. Оформление ER-диаграммы в Microsoft Visio (экспорт в PDF)

По критериям **4.1–4.3** эксперту необходимо сдать графический файл ER-диаграммы в формате **`.pdf`**.


### 📋 Пошаговая инструкция по созданию диаграммы в Visio:

1. **Создание документа:**
   - Запустите **Microsoft Visio**.
   - Выберите категорию шаблонов **Программное обеспечение и базы данных** → **Схема базы данных (нотация «воронья лапка» / Crow's Foot Database Notation)** → нажмите **Создать**.

![visio1.png](images/m4/visio1.png)

![visio2.png](images/m4/visio2.png)
2. **Добавление сущностей (таблиц):**
   - Перетащите с панели фигур на лист 6 блоков **Сущность (Entity)** и задайте имена таблиц:
     - `organizations`
     - `products`
     - `materials`
     - `product_materials`
     - `customer_orders`
     - `order_items`
3. **Заполнение атрибутов и ключей:**
   - В каждом блоке укажите все поля из схемы выше.
   - Отметьте первичные ключи значком **`PK`** (`id`, а в `product_materials` составной ключ `product_id`, `material_id`).
   - Отметьте внешние ключи значком **`FK`** (`organization_customer_id`, `organization_executor_id`, `customer_order_id`, `product_id`, `material_id`).
   - Включите отображение типов данных (через контекстное меню фигуры → *Показать типы данных* — опционально, по заданию можно пренебречь, но с типами выглядит аккуратнее).
4. **Настройка связей и мощности (кардинальности):**
   - Соедините таблицы инструментом **Связь (Relationship)** и задайте мощность на концах линий:
     - `organizations (1)` ──< `customer_orders (0..* / многие)` (две связи: по `organization_customer_id` и по `organization_executor_id`);
     - `customer_orders (1)` ──< `order_items (1..* / многие)`;
     - `products (1)` ──< `order_items (0..* / многие)`;
     - `products (1)` ──< `product_materials (1..* / многие)`;
     - `materials (1)` ──< `product_materials (0..* / многие)`.
5. **Экспорт в PDF:**
   - Выровняйте блоки так, чтобы линии связей не пересекались и текст не накладывался.
   - Перейдите в меню **Файл** → **Экспорт** → **Создать документ PDF/XPS** (или *Сохранить как* → тип файла **PDF**).
   - Сохраните файл (например, `ER_diagram_M4.pdf`) в папку сдачи.

> 📸 *[ER-диаграмма из Microsoft Visio]*

![m4_visio_er.png](images/m4/m4_visio_er.png)



---

## 4. Пошаговое создание БД и подключение через DBeaver

Для развёртывания базы данных в PostgreSQL и выполнения SQL-скриптов используем клиент **DBeaver**.

> 💡 **Важно: отличия при подключении дома и в колледже!**
> - **При подготовке дома (на своём ПК):** вы подключаетесь к локальному серверу PostgreSQL (`localhost`, порт `5432`) под своим пользователем и паролем по умолчанию (обычно `postgres`), после чего самостоятельно создаёте новую базу данных (Шаг 2).
> - **На занятиях в колледже:** используется общий сервер колледжа (`192.168.2.75:5432` или `192.168.2.202:5432` — уточняйте в таблице учётных данных вашей группы: [235 Группа](resources/235.md) / [237 группа](resources/237.md)). Для каждого студента уже выделена **своя готовая база данных и персональная учётная запись**, поэтому Шаг 2 (создание БД) пропускается — вы сразу подключаетесь к своей БД и запускаете скрипт.
>
> **Пример персональных данных для подключения в колледже:**
> ```text
> 🐘 POSTGRESQL:
> database: demo1
> url: 192.168.2.202:5432 (или 192.168.2.75:5432)
> username: user1
> password: FR3VMU
> ```

### Шаг 1. Подключение к серверу PostgreSQL в DBeaver
1. Запустите **DBeaver**.
2. Нажмите на значок **Новое соединение** (вилка с плюсом в левом верхнем углу) или выберите в меню **База данных → Новое соединение**.
3. В списке СУБД выберите **PostgreSQL** и нажмите **Далее**.
4. Укажите параметры подключения:
   - **Если работаете дома:**
     - **Хост:** `localhost`
     - **Порт:** `5432`
     - **База данных:** `postgres` (системная БД для первичного входа)
     - **Пользователь:** `postgres`
     - **Пароль:** ваш пароль суперпользователя PostgreSQL

    ![m4_dbeaver_connect_1.png](images/m4/m4_dbeaver_connect_1.png)

   - **Если работаете в колледже:**
     - **Хост:** `192.168.2.75` *(или `192.168.2.202` — согласно списку вашей группы)*
     - **Порт:** `5432`
     - **База данных:** ваша персональная БД (например, `demo1`)
     - **Пользователь:** ваш логин (например, `user1`)
     - **Пароль:** ваш персональный пароль (например, `FR3VMU`)
     
     ![m4_dbeaver_connect_2.png](images/m4/m4_dbeaver_connect_2.png)

5. Нажмите **Тест соединения...** (убедитесь, что появилось окно *«Подключено»*), затем нажмите **Готово**.

### Шаг 2. Создание новой базы данных *(только при подготовке дома)*

> ℹ️ *Если вы работаете в колледже, у вас уже создана персональная БД (`demo1`, `demo2` и т.д.) — сразу переходите к **Шагу 3**.*

1. В левой панели **Навигатор баз данных** раскройте созданное подключение `localhost`.
2. Нажмите правой кнопкой мыши на пункт **Базы данных** → **Создать → База данных**.

![m4_dbeaver_create_db.png](images/m4/m4_dbeaver_create_db.png)

3. Введите имя новой базы данных (например, `production_db` или `bakery_db`), выберите кодировку `UTF8` и нажмите **ОК**.

![m4_dbeaver_create_db1.png](images/m4/m4_dbeaver_create_db1.png)

### Шаг 3. Открытие SQL-редактора и выполнение скрипта
1. Выделите вашу базу данных (`production_db` дома или `demo1` в колледже) в навигаторе слева.
2. Нажмите правой кнопкой мыши по ней → **Редактор SQL → Новый редактор SQL** (или горячая клавиша `Ctrl + ]`).

![m4_dbeaver_run_sql1.png](images/m4/m4_dbeaver_run_sql1.png)

3. Вставьте в открывшееся окно полный SQL-скрипт из [Раздела 5](#5-sql-скрипт-создания-таблиц-ddl-и-заполнения-тестовыми-данными-dml).

![m4_dbeaver_run_sql2.png](images/m4/m4_dbeaver_run_sql2.png)

4. Выполните весь скрипт целиком нажатием кнопки **Выполнить SQL-скрипт** (значок документа с оранжевым треугольником или комбинация **`Alt + X`**).

![m4_dbeaver_run_sql3.png](images/m4/m4_dbeaver_run_sql3.png)


### Шаг 4. Проверка созданных таблиц, связей и данных
1. В левой панели нажмите правой кнопкой мыши по вашей базе данных → **Обновить** (`F5`).

![m4_dbeaver_check1.png](images/m4/m4_dbeaver_check1.png)

2. Раскройте ветку **Схемы → public → Таблицы** и убедитесь, что созданы все 6 таблиц:
   - `customer_orders`
   - `materials`
   - `order_items`
   - `organizations`
   - `product_materials`
   - `products`
3. Откройте любую таблицу. Нажмите правой кнопкой мыши по таблице **products** и в контектсном меню выберите **View Data**.

![m4_dbeaver_check2.png](images/m4/m4_dbeaver_check2.png)
![m4_dbeaver_check3.png](images/m4/m4_dbeaver_check3.png)

4. Откройте диаграмму БД.  Нажмите правой кнопкой мыши по схеме **public** и в контектсном меню выберите **View Diagram**.
![m4_dbeaver_check4.png](images/m4/m4_dbeaver_check4.png)
![m4_dbeaver_check5.png](images/m4/m4_dbeaver_check5.png)

---

## 5. SQL-скрипт создания таблиц (DDL) и заполнения тестовыми данными (DML)

Сохраните данный скрипт в отдельный файл (например, `module_4_create_and_insert.sql`) для сдачи экспертам и дальнейшего использования в Модулях 5–7.

```sql
-- ============================================================================
-- МОДУЛЬ 4. СОЗДАНИЕ СТРУКТУРЫ БАЗЫ ДАННЫХ (DDL)
-- ============================================================================

-- 1. Справочник организаций (заказчики и исполнители)
CREATE TABLE organizations (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    inn VARCHAR(20),
    address TEXT,
    phone VARCHAR(20),
    is_salesman BOOLEAN DEFAULT FALSE,
    is_buyer BOOLEAN DEFAULT FALSE
);

-- 2. Справочник готовой продукции
CREATE TABLE products (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    unit VARCHAR(10) NOT NULL,
    price DECIMAL(10, 2) NOT NULL
);

-- 3. Справочник сырья и материалов
CREATE TABLE materials (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    unit VARCHAR(10) NOT NULL,
    price DECIMAL(10, 2) NOT NULL
);

-- 4. Спецификации продукции (нормы расхода материалов на 1 ед. продукции)
CREATE TABLE product_materials (
    product_id INTEGER REFERENCES products(id) ON DELETE CASCADE,
    material_id INTEGER REFERENCES materials(id) ON DELETE RESTRICT,
    quantity_per_product DECIMAL(10, 3) NOT NULL,
    PRIMARY KEY (product_id, material_id)
);

-- 5. Заказы покупателей (шапка документа)
CREATE TABLE customer_orders (
    id SERIAL PRIMARY KEY,
    order_number VARCHAR(50) NOT NULL UNIQUE,
    order_date DATE NOT NULL DEFAULT CURRENT_DATE,
    organization_customer_id INTEGER REFERENCES organizations(id) ON DELETE RESTRICT,
    organization_executor_id INTEGER REFERENCES organizations(id) ON DELETE RESTRICT
);

-- 6. Состав заказов покупателей (табличная часть документа)
CREATE TABLE order_items (
    id SERIAL PRIMARY KEY,
    customer_order_id INTEGER REFERENCES customer_orders(id) ON DELETE CASCADE,
    product_id INTEGER REFERENCES products(id) ON DELETE RESTRICT,
    quantity DECIMAL(10, 2) NOT NULL,
    price_at_sale DECIMAL(10, 2) NOT NULL
);

-- ============================================================================
-- ЗАПОЛНЕНИЕ ТАБЛИЦ ТЕСТОВЫМИ ДАННЫМИ (DML — не менее 3 записей в каждую)
-- ============================================================================

-- organizations: 5 записей (>= 3)
INSERT INTO organizations (name, inn, address, phone, is_salesman, is_buyer) VALUES
('ООО Молочный комбинат "Полесье"', '123456789012', 'г. Полесье, ул. Молочная, 1', '+74951112233', TRUE, FALSE),
('ООО "Фрегат"', '987654321098', 'г. Москва, ул. Флотская, 10', '+74952223344', FALSE, TRUE),
('ООО "Поставка"', '111222333444', 'г. Пятигорск, ул. Торговая, 5', '+79198634592', TRUE, TRUE),
('ООО "Ромашка"', '4140784214', 'г. Омск, ул. Строителей, 294', '+79882584546', FALSE, TRUE),
('ООО "Кинотеатр Квант"', '26320045123', 'г. Железноводск, ул. Мира, 123', '+79884581555', TRUE, FALSE);

-- products: 4 записи (>= 3)
INSERT INTO products (name, unit, price) VALUES
('Хлеб белый 1 кг.', 'шт', 42.00),
('Хлеб ржаной 800г.', 'шт', 47.00),
('Булочка с изюмом', 'шт', 35.00),
('Батон нарезной', 'шт', 45.00);

-- materials: 7 записей (>= 3)
INSERT INTO materials (name, unit, price) VALUES
('Мука', 'кг', 220.00),
('Масло сливочное', 'кг', 124.00),
('Молоко нормализованное', 'кг', 34.00),
('Изюм', 'кг', 150.00),
('Яйца', 'шт', 80.00),
('Сода', 'шт', 60.00),
('Дрожжи', 'кг', 150.00);

-- product_materials: спецификации для 2 продуктов (8 записей >= 3)
INSERT INTO product_materials (product_id, material_id, quantity_per_product) VALUES
-- Булочка с изюмом (6 материалов)
((SELECT id FROM products WHERE name = 'Булочка с изюмом'), (SELECT id FROM materials WHERE name = 'Изюм'), 0.02),
((SELECT id FROM products WHERE name = 'Булочка с изюмом'), (SELECT id FROM materials WHERE name = 'Масло сливочное'), 0.02),
((SELECT id FROM products WHERE name = 'Булочка с изюмом'), (SELECT id FROM materials WHERE name = 'Молоко нормализованное'), 0.15),
((SELECT id FROM products WHERE name = 'Булочка с изюмом'), (SELECT id FROM materials WHERE name = 'Яйца'), 0.25),
((SELECT id FROM products WHERE name = 'Булочка с изюмом'), (SELECT id FROM materials WHERE name = 'Мука'), 0.10),
((SELECT id FROM products WHERE name = 'Булочка с изюмом'), (SELECT id FROM materials WHERE name = 'Сода'), 0.005),
-- Батон нарезной (2 материала)
((SELECT id FROM products WHERE name = 'Батон нарезной'), (SELECT id FROM materials WHERE name = 'Мука'), 0.30),
((SELECT id FROM products WHERE name = 'Батон нарезной'), (SELECT id FROM materials WHERE name = 'Дрожжи'), 0.01);

-- customer_orders: 3 заказа (>= 3)
INSERT INTO customer_orders (order_number, order_date, organization_customer_id, organization_executor_id) VALUES
('3', '2025-06-07',
    (SELECT id FROM organizations WHERE name = 'ООО "Фрегат"'),
    (SELECT id FROM organizations WHERE name = 'ООО Молочный комбинат "Полесье"')),
('4', '2025-06-10',
    (SELECT id FROM organizations WHERE name = 'ООО "Ромашка"'),
    (SELECT id FROM organizations WHERE name = 'ООО "Поставка"')),
('5', '2025-06-12',
    (SELECT id FROM organizations WHERE name = 'ООО "Кинотеатр Квант"'),
    (SELECT id FROM organizations WHERE name = 'ООО Молочный комбинат "Полесье"'));

-- order_items: 5 позиций заказов (>= 3)
INSERT INTO order_items (customer_order_id, product_id, quantity, price_at_sale) VALUES
-- Заказ №3
((SELECT id FROM customer_orders WHERE order_number = '3'), (SELECT id FROM products WHERE name = 'Хлеб белый 1 кг.'), 8, 42.00),
((SELECT id FROM customer_orders WHERE order_number = '3'), (SELECT id FROM products WHERE name = 'Хлеб ржаной 800г.'), 7, 47.00),
-- Заказ №4
((SELECT id FROM customer_orders WHERE order_number = '4'), (SELECT id FROM products WHERE name = 'Булочка с изюмом'), 10, 35.00),
-- Заказ №5
((SELECT id FROM customer_orders WHERE order_number = '5'), (SELECT id FROM products WHERE name = 'Хлеб белый 1 кг.'), 15, 42.00),
((SELECT id FROM customer_orders WHERE order_number = '5'), (SELECT id FROM products WHERE name = 'Батон нарезной'), 20, 45.00);
```

---

## 6. Критерии оценивания и чек-лист самопроверки

### 📊 Критерии оценивания Модуля 4

| Код | Критерий (оцениваемые действия) | Макс. балл |
|:---:|:--------------------------------|:----------:|
| **4.1** | Проектирование ER-диаграммы до 3 нормальной формы с использованием CASE-средства | 2 |
| **4.2** | Создание на ER-диаграмме необходимых таблиц, связей (с указанием мощности), атрибутов и ключей, отражающих характер описанной предметной области | 3 |
| **4.3** | Именование сущностей, атрибутов в едином стиле и числе | 2 |
| **4.4** | Заполнение созданных таблиц начальными тестовыми данными | 2 |
| **4.5** | Создание необходимых таблиц ER-диаграммы, атрибутов, отношений и необходимых ограничений в выбранной СУБД с указанием типов данных установленным требованиям | 2 |
| **4.6** | Создание схемы базы данных в выбранной СУБД, на основании спроектированной ER-диаграммы | 2 |
| **Итого** | **Максимум за Модуль 4** | **13** |

### ✅ Чек-лист перед переходом к Модулю 5
- [ ] ER-диаграмма построена в Microsoft Visio в 3НФ с указанием `PK`, `FK` и мощностей связей (`1` к `многим`).
- [ ] ER-диаграмма сохранена и экспортирована в формат **`.pdf`**.
- [ ] В PostgreSQL (через DBeaver) развёрнуты все **6 таблиц** с первичными и внешними ключами.
- [ ] В каждую из 6 таблиц добавлено **не менее 3 тестовых записей**.
- [ ] SQL-скрипт сохранён в файл `.sql` и выполняется без ошибок.

---

[← Модули 1–3. Администрирование и защита БД (01_Moduli_1_3_Administrirovanie_BD.md)](./01_Moduli_1_3_Administrirovanie_BD.md) | [На главную (README.md)](./README.md) | [Перейти к Модулю 5. Хранимые функции →](./04_Modul_5_Khranimye_Funktsii.md)
