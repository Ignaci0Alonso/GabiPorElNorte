-- liquibase formatted sql

-- changeset ialonsoi:0.0.1-0 endDelimiter:/ runOnChange:true
CREATE OR REPLACE FUNCTION generate_uuid_v7 
RETURN RAW
IS
v_timestamp RAW(6); --48 bits para el timestamp
v_random RAW(10); -- 80 bits para la parte aleatoria
v_uuid RAW(16); -- 128 bits par el UUID completo
v_millis NUMBER;
BEGIN
    -- Calcular milisegundos desde epoch y truncar microsegundos
    v_millis := FLOOR((CAST(
        SYSTIMESTAMP AT TIME ZONE 'UTC' AS DATE) - DATE '1970-01-01') * 86400000
    + TO_NUMBER(TO_CHAR(SYSTIMESTAMP, 'FF3')));

    -- Convertir a hexadecimal (6 bytes = 48 bits para timestamp)
    -- FM0: rellena con ceros a la izquierda (longitud par para HEXTORAW)
    v_timestamp := HEXTORAW(TO_CHAR(v_millis, 'FM0' || RPAD('X', 11, 'X')));

    v_random := HEXTORAW(TO_CHAR(
        FLOOR(DBMS_RANDOM.VALUE(0, POWER(16,20))), 'FM0' || RPAD('X', 19, 'X')));

    -- Combinar timestamp con bytes aleatorios: limpiar bits de version/variante (AND) y fijar version 7 y variante 2 (OR)
    v_uuid := UTL_RAW.BIT_OR(
        UTL_RAW.BIT_AND(UTL_RAW.CONCAT(v_timestamp, v_random), HEXTORAW('FFFFFFFFFFFF0FFF3FFFFFFFFFFFFFFF')),
        HEXTORAW('00000000000070008000000000000000'));

    RETURN v_uuid;
END;
/

CREATE OR REPLACE FUNCTION uuid_to_raw(uuid_text IN VARCHAR2) RETURN RAW IS
BEGIN
    RETURN HEXTORAW(REPLACE(uuid_text, '-', ''));
END;
/