package com.eci.sportlife.util.constants;

/**
 * Códigos de error estandarizados para la API
 */
public class ErrorCodes {
    
    // Códigos 4xx - Errores del cliente
    public static final String VALIDATION_ERROR = "ERR_001"; // Error de validación
    public static final String INVALID_EMAIL = "ERR_002"; // Email inválido
    public static final String DUPLICATE_PRODUCT_CODE = "ERR_003"; // Código de producto duplicado
    public static final String INSUFFICIENT_STOCK = "ERR_004"; // Stock insuficiente
    public static final String INVALID_QUANTITY = "ERR_005"; // Cantidad inválida
    public static final String PRODUCT_NOT_FOUND = "ERR_006"; // Producto no encontrado
    public static final String USER_NOT_FOUND = "ERR_007"; // Usuario no encontrado
    public static final String ORDER_NOT_FOUND = "ERR_008"; // Orden no encontrada
    public static final String SUPPLIER_NOT_FOUND = "ERR_009"; // Proveedor no encontrado
    public static final String DUPLICATE_EMAIL = "ERR_010"; // Email duplicado
    public static final String INVALID_CREDENTIALS = "ERR_011"; // Credenciales inválidas
    public static final String UNAUTHORIZED = "ERR_012"; // No autorizado
    public static final String FORBIDDEN = "ERR_013"; // Acceso prohibido
    public static final String INVALID_ORDER_STATUS = "ERR_014"; // Estado de orden inválido
    public static final String INVALID_PAYMENT_METHOD = "ERR_015"; // Método de pago inválido
    public static final String PAYMENT_FAILED = "ERR_016"; // Pago fallido
    public static final String INVALID_ADDRESS = "ERR_017"; // Dirección inválida
    public static final String DUPLICATE_SUPPLIER_CODE = "ERR_018"; // Código de proveedor duplicado
    
    // Códigos 5xx - Errores del servidor
    public static final String INTERNAL_SERVER_ERROR = "ERR_500"; // Error interno del servidor
    public static final String DATABASE_ERROR = "ERR_501"; // Error de base de datos
    public static final String EXTERNAL_SERVICE_ERROR = "ERR_502"; // Error de servicio externo
    public static final String EMAIL_SERVICE_ERROR = "ERR_503"; // Error del servicio de email
    
    // Mensajes de error
    public static final String VALIDATION_ERROR_MSG = "Error de validación en los datos de entrada";
    public static final String INVALID_EMAIL_MSG = "El email no tiene un formato válido";
    public static final String DUPLICATE_PRODUCT_CODE_MSG = "El código de producto ya existe";
    public static final String INSUFFICIENT_STOCK_MSG = "Stock insuficiente para completar la compra";
    public static final String INVALID_QUANTITY_MSG = "La cantidad debe ser mayor a 0";
    public static final String PRODUCT_NOT_FOUND_MSG = "El producto no existe";
    public static final String USER_NOT_FOUND_MSG = "El usuario no existe";
    public static final String ORDER_NOT_FOUND_MSG = "La orden no existe";
    public static final String SUPPLIER_NOT_FOUND_MSG = "El proveedor no existe";
    public static final String DUPLICATE_EMAIL_MSG = "El email ya está registrado";
    public static final String INVALID_CREDENTIALS_MSG = "Email o contraseña inválidos";
    public static final String UNAUTHORIZED_MSG = "Debe autenticarse para acceder a este recurso";
    public static final String FORBIDDEN_MSG = "No tiene permisos para acceder a este recurso";
    public static final String INTERNAL_SERVER_ERROR_MSG = "Error interno del servidor";
}
