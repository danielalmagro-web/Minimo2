package edu.upc.dsa.orm.util;

import java.util.Arrays;
import java.util.Map;

/**
 * Genera las sentencias SQL a partir de la clase.
 * Los valores siempre van con "?" (PreparedStatement), nunca concatenados, para evitar inyección SQL.
 */
public class QueryHelper {

    /** Nombre del atributo clave primaria (AUTO_INCREMENT en la tabla). */
    public static final String ID = "id";

    private QueryHelper() {
    }

    // INSERT INTO Jugador (nombre, email, passwordHash, saldo) VALUES (?, ?, ?, ?)
    public static String createQueryINSERT(Object entity) {
        StringBuilder columnas = new StringBuilder();
        StringBuilder valores = new StringBuilder();
        for (String field : ObjectHelper.getFields(entity.getClass())) {
            if (ID.equals(field)) continue;   // el id lo pone la base de datos
            if (columnas.length() > 0) {
                columnas.append(", ");
                valores.append(", ");
            }
            columnas.append(field);
            valores.append("?");
        }
        return "INSERT INTO " + entity.getClass().getSimpleName() + " (" + columnas + ") VALUES (" + valores + ")";
    }

    // SELECT * FROM Jugador WHERE id = ?
    public static String createQuerySELECT(Class<?> theClass) {
        return "SELECT * FROM " + theClass.getSimpleName() + " WHERE " + ID + " = ?";
    }

    // UPDATE Jugador SET nombre = ?, email = ?, passwordHash = ?, saldo = ? WHERE id = ?
    public static String createQueryUPDATE(Object entity) {
        StringBuilder sb = new StringBuilder("UPDATE " + entity.getClass().getSimpleName() + " SET ");
        boolean primero = true;
        for (String field : ObjectHelper.getFields(entity.getClass())) {
            if (ID.equals(field)) continue;
            if (!primero) sb.append(", ");
            sb.append(field).append(" = ?");
            primero = false;
        }
        return sb.append(" WHERE ").append(ID).append(" = ?").toString();
    }

    // DELETE FROM Jugador WHERE id = ?
    public static String createQueryDELETE(Class<?> theClass) {
        return "DELETE FROM " + theClass.getSimpleName() + " WHERE " + ID + " = ?";
    }

    // DELETE FROM Jugador
    public static String createQueryDELETEALL(Class<?> theClass) {
        return "DELETE FROM " + theClass.getSimpleName();
    }

    // SELECT * FROM Jugador WHERE 1=1 AND email = ?
    public static String createSelectFindAll(Class<?> theClass, Map<String, ?> params) {
        StringBuilder sb = new StringBuilder("SELECT * FROM " + theClass.getSimpleName() + " WHERE 1=1");
        for (String key : params.keySet()) {
            // El nombre de la columna no puede ir con "?", así que solo se aceptan atributos reales de la clase
            if (!Arrays.asList(ObjectHelper.getFields(theClass)).contains(key))
                throw new IllegalArgumentException("La clase " + theClass.getSimpleName() + " no tiene el campo " + key);
            sb.append(" AND ").append(key).append(" = ?");
        }
        return sb.toString();
    }
}
