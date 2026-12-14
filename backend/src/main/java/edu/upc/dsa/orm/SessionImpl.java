package edu.upc.dsa.orm;

import edu.upc.dsa.orm.util.ObjectHelper;
import edu.upc.dsa.orm.util.QueryHelper;
import org.apache.log4j.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SessionImpl implements Session {
    final static Logger logger = Logger.getLogger(SessionImpl.class);

    private final Connection conn;

    public SessionImpl(Connection conn) {
        this.conn = conn;
    }

    @Override
    public void save(Object entity) {
        // INSERT INTO Jugador (nombre, email, passwordHash, saldo) VALUES (?, ?, ?, ?)
        String sql = QueryHelper.createQueryINSERT(entity);
        logger.info(sql);
        try (PreparedStatement pstm = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            int i = 1;
            for (String field : ObjectHelper.getFields(entity.getClass())) {
                if (!QueryHelper.ID.equals(field)) pstm.setObject(i++, ObjectHelper.getter(entity, field));
            }
            pstm.executeUpdate();
            // El id lo genera MariaDB (AUTO_INCREMENT): lo recuperamos y lo guardamos en el objeto
            try (ResultSet keys = pstm.getGeneratedKeys()) {
                if (keys.next()) ObjectHelper.setter(entity, QueryHelper.ID, keys.getInt(1));
            }
        } catch (SQLException e) {
            throw new OrmException("Error al guardar " + entity, e);
        }
    }

    @Override
    public <T> T get(Class<T> theClass, int id) {
        List<T> lista = this.query(QueryHelper.createQuerySELECT(theClass), theClass, id);
        return lista.isEmpty() ? null : lista.get(0);
    }

    @Override
    public void update(Object entity) {
        // UPDATE Jugador SET nombre = ?, email = ?, ... WHERE id = ?
        String sql = QueryHelper.createQueryUPDATE(entity);
        logger.info(sql);
        try (PreparedStatement pstm = conn.prepareStatement(sql)) {
            int i = 1;
            for (String field : ObjectHelper.getFields(entity.getClass())) {
                if (!QueryHelper.ID.equals(field)) pstm.setObject(i++, ObjectHelper.getter(entity, field));
            }
            pstm.setObject(i, ObjectHelper.getter(entity, QueryHelper.ID));
            pstm.executeUpdate();
        } catch (SQLException e) {
            throw new OrmException("Error al actualizar " + entity, e);
        }
    }

    @Override
    public void delete(Object entity) {
        String sql = QueryHelper.createQueryDELETE(entity.getClass());
        logger.info(sql);
        try (PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setObject(1, ObjectHelper.getter(entity, QueryHelper.ID));
            pstm.executeUpdate();
        } catch (SQLException e) {
            throw new OrmException("Error al borrar " + entity, e);
        }
    }

    @Override
    public <T> List<T> findAll(Class<T> theClass) {
        return this.query("SELECT * FROM " + theClass.getSimpleName(), theClass);
    }

    @Override
    public <T> List<T> findAll(Class<T> theClass, Map<String, Object> params) {
        // SELECT * FROM Jugador WHERE 1=1 AND email = ?
        String sql = QueryHelper.createSelectFindAll(theClass, params);
        return this.query(sql, theClass, params.values().toArray());
    }

    @Override
    public <T> List<T> query(String sql, Class<T> theClass, Object... params) {
        logger.info(sql);
        List<T> resultado = new ArrayList<>();
        try (PreparedStatement pstm = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) pstm.setObject(i + 1, params[i]);
            try (ResultSet rs = pstm.executeQuery()) {
                ResultSetMetaData meta = rs.getMetaData();
                while (rs.next()) {
                    // Por cada fila se crea un objeto y se rellenan sus atributos con los setters
                    T objeto = theClass.getDeclaredConstructor().newInstance();
                    for (int col = 1; col <= meta.getColumnCount(); col++) {
                        ObjectHelper.setter(objeto, meta.getColumnLabel(col), rs.getObject(col));
                    }
                    resultado.add(objeto);
                }
            }
        } catch (SQLException e) {
            throw new OrmException("Error en la consulta " + sql, e);
        } catch (ReflectiveOperationException e) {
            throw new OrmException("La clase " + theClass.getSimpleName() + " necesita un constructor vacío", e);
        }
        return resultado;
    }

    @Override
    public void deleteAll(Class<?> theClass) {
        String sql = QueryHelper.createQueryDELETEALL(theClass);
        logger.info(sql);
        try (Statement st = conn.createStatement()) {
            st.executeUpdate(sql);
            // Tabla vacía: el siguiente id vuelve a empezar por 1
            st.executeUpdate("ALTER TABLE " + theClass.getSimpleName() + " AUTO_INCREMENT = 1");
        } catch (SQLException e) {
            throw new OrmException("Error al vaciar la tabla " + theClass.getSimpleName(), e);
        }
    }

    // ---------------------------------------------------------------- Transacciones

    @Override
    public void beginTransaction() {
        logger.info("BEGIN");
        try {
            conn.setAutoCommit(false);
        } catch (SQLException e) {
            throw new OrmException("No se ha podido empezar la transacción", e);
        }
    }

    @Override
    public void commit() {
        logger.info("COMMIT");
        try {
            conn.commit();
            conn.setAutoCommit(true);
        } catch (SQLException e) {
            throw new OrmException("Error al confirmar la transacción", e);
        }
    }

    @Override
    public void rollback() {
        logger.warn("ROLLBACK");
        try {
            if (!conn.getAutoCommit()) {
                conn.rollback();
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            logger.error("Error al deshacer la transacción", e);
        }
    }

    @Override
    public void close() {
        try {
            if (conn != null) conn.close();
        } catch (SQLException e) {
            logger.warn("Error al cerrar la conexión", e);
        }
    }
}
