package edu.upc.dsa.orm;

import java.util.List;
import java.util.Map;

/**
 * Operaciones CRUD genéricas del ORM.
 * Funciona con cualquier clase del modelo: la tabla se llama como la clase y las columnas
 * como sus atributos. El atributo "id" es la clave primaria AUTO_INCREMENT.
 */
public interface Session extends AutoCloseable {
    void save(Object entity);                                       // Crud  -> INSERT
    <T> T get(Class<T> theClass, int id);                           // cRud  -> SELECT ... WHERE id = ?
    void update(Object entity);                                     // crUd  -> UPDATE
    void delete(Object entity);                                     // cruD  -> DELETE
    <T> List<T> findAll(Class<T> theClass);                         // SELECT * FROM tabla
    <T> List<T> findAll(Class<T> theClass, Map<String, Object> params);   // ... WHERE campo = ? AND ...
    <T> List<T> query(String sql, Class<T> theClass, Object... params);  // consulta a medida
    void deleteAll(Class<?> theClass);                              // DELETE FROM tabla (lo usa clear())

    // Transacciones: varias operaciones que se guardan todas juntas o ninguna (compras, partidas...)
    void beginTransaction();
    void commit();
    void rollback();

    void close();
}
