
-- ЛАБОРАТОРНАЯ РАБОТА 2

-- Статический запрос
SELECT
    k.Фамилия,
    k.Имя,
    k.НомерТелефона,
    COUNT(z.НомерЗаказа) AS КоличествоЗаказов
FROM Кассир k
JOIN Заказ z
    ON z.КодКассира = k.КодКассира
GROUP BY
    k.КодКассира,
    k.Фамилия,
    k.Имя,
    k.НомерТелефона
ORDER BY КоличествоЗаказов DESC
LIMIT 5;


-- Параметрический запрос
SELECT
    r.НомерРесторана,
    r.Адрес,
    i.Название,
    i.Описание,
    i.ТекущаяСтоимость
FROM МенюРесторана mr
JOIN Ресторан r
    ON r.НомерРесторана = mr.НомерРесторана
JOIN Изделие i
    ON i.КодИзделия = mr.КодИзделия
WHERE r.НомерРесторана = ?;



-- ЛАБОРАТОРНАЯ РАБОТА 3

-- Хранимая функция с возвращаемым типом record
CREATE FUNCTION get_product_by_id(
    p_product_id BIGINT
)
RETURNS RECORD
LANGUAGE plpgsql
AS $$
DECLARE
    result RECORD;
BEGIN
    SELECT
        КодИзделия,
        Название,
        Описание,
        ТекущаяСтоимость
    INTO result
    FROM Изделие
    WHERE КодИзделия = p_product_id;

    RETURN result;
END;
$$;


-- Хранимая процедура изменения данных
CREATE PROCEDURE update_product_description(
    IN p_product_id INT,
    IN p_new_description VARCHAR(200)
)
LANGUAGE plpgsql
AS $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM Изделие
        WHERE КодИзделия = p_product_id
    ) THEN
        RAISE EXCEPTION 'Изделие не найдено';
    END IF;

    UPDATE Изделие
    SET Описание = p_new_description
    WHERE КодИзделия = p_product_id;
END;
$$;


-- Хранимая функция с возращаемым типом setof
CREATE FUNCTION get_all_products()
RETURNS SETOF Изделие
LANGUAGE sql
AS $$
    SELECT *
    FROM Изделие;
$$;


-- Хранимая функция с возращаемым типом table
CREATE FUNCTION get_restaurants_income(
    p_start_date TIMESTAMP,
    p_end_date TIMESTAMP
)
RETURNS TABLE (
    restaurant_id INT,
    address VARCHAR,
    income NUMERIC
)
LANGUAGE plpgsql
AS $$
BEGIN
    RETURN QUERY
    SELECT
        r.НомерРесторана,
        r.Адрес,
        SUM(z.Стоимость) AS income
    FROM Ресторан r
    JOIN Заказ z
        ON z.НомерРесторана = r.НомерРесторана
    WHERE z.ВремяОформления
        BETWEEN p_start_date AND p_end_date
    GROUP BY
        r.НомерРесторана,
        r.Адрес;
END;
$$;
 

-- Хранимая функция с возращаемым скалярным типом int
CREATE FUNCTION get_restaurant_income_percent_by_period(
    p_restaurant_id BIGINT,
    p_start_date TIMESTAMP,
    p_end_date TIMESTAMP
)
RETURNS INT
LANGUAGE plpgsql
AS $$
DECLARE
    total_income NUMERIC;
    restaurant_income NUMERIC;
BEGIN

    -- общая выручка за период
    SELECT SUM(Стоимость)
    INTO total_income
    FROM Заказ
    WHERE ВремяОформления BETWEEN p_start_date AND p_end_date;

    -- выручка конкретного ресторана за период
    SELECT SUM(Стоимость)
    INTO restaurant_income
    FROM Заказ
    WHERE НомерРесторана = p_restaurant_id
      AND ВремяОформления BETWEEN p_start_date AND p_end_date;

    -- защита от деления на 0
    IF total_income IS NULL OR total_income = 0 THEN
        RETURN 0;
    END IF;

    RETURN ROUND(
        (COALESCE(restaurant_income, 0) / total_income) * 100
    );
END;
$$;


-- Хранимая процедура проверки целостности
CREATE PROCEDURE check_orders_cost_integrity()
LANGUAGE plpgsql
AS $$
DECLARE
    invalid_count INT;
BEGIN
    SELECT COUNT(*)
    INTO invalid_count
    FROM Заказ
    WHERE Стоимость <= 0;

    IF invalid_count > 0 THEN
        RAISE EXCEPTION
            'Обнаружены заказы с некорректной стоимостью';
    END IF;
END;
$$;



-- ЛАБОРАТОРНАЯ РАБОТА 5

-- Запрос для отчета о выручке ресторанов
SELECT
    r.НомерРесторана,
    r.Адрес,
    z.НомерЗаказа,
    z.ВремяОформления,
    z.Стоимость,
    SUM(z.Стоимость) OVER (
        PARTITION BY r.НомерРесторана
    ) AS СуммарнаяВыручкаРесторана
FROM Ресторан r
JOIN Заказ z
    ON z.НомерРесторана = r.НомерРесторана
WHERE z.ВремяОформления BETWEEN ? AND ?
ORDER BY
    r.НомерРесторана,
    z.ВремяОформления;


-- Запросы для отчета о чеке по заказу
SELECT
    z.НомерЗаказа,
    z.ВремяОформления,
    z.Стоимость,
    k.Фамилия AS cashier_surname,
    k.Имя AS cashier_name,
    r.Адрес AS restaurant_address,
    c.НомерТелефона AS client_phone
FROM Заказ z
JOIN Кассир k ON k.КодКассира = z.КодКассира
JOIN Ресторан r ON r.НомерРесторана = z.НомерРесторана
JOIN Клиент c ON c.КодКлиента = z.КодКлиента
WHERE z.НомерЗаказа = ?

SELECT
    i.Название,
    sz.Количество,
    i.ТекущаяСтоимость
FROM СоставЗаказа sz
JOIN Изделие i ON i.КодИзделия = sz.КодИзделия
WHERE sz.НомерЗаказа = ?
