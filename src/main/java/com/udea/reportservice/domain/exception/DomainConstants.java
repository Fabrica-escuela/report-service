package com.udea.reportservice.domain.exception;

public final class DomainConstants {

    private DomainConstants() {}

    public static final int MIN_MONTH = 1;
    public static final int MAX_MONTH = 12;
    public static final int MIN_YEAR = 2025;

    public static final String INVALID_MONTH = "El mes debe estar entre 1 y 12";
    public static final String INVALID_YEAR = "El año debe ser mayor o igual a 2025 y no superior al año actual";
    public static final String FUTURE_PERIOD = "No se puede consultar un período futuro";
    public static final String SAME_PERIOD = "Los dos períodos a comparar no pueden ser iguales";
    public static final String NO_DATA_AVAILABLE = "No hay datos disponibles para el período seleccionado";
    public static final String SUGGESTION_REGISTER = "Registra transacciones en el módulo de gastos para generar reportes";
}
