package edu.upc.dsa.orm;

import edu.upc.dsa.domain.models.Jugador;
import edu.upc.dsa.orm.util.ObjectHelper;
import edu.upc.dsa.orm.util.QueryHelper;
import org.junit.Assert;
import org.junit.Test;

import java.util.LinkedHashMap;
import java.util.Map;

/** Tests del ORM que NO necesitan base de datos (solo generan SQL y usan reflexión). */
public class QueryHelperTest {

    @Test
    public void insert() {
        Assert.assertEquals("INSERT INTO Jugador (nombre, email, passwordHash, saldo) VALUES (?, ?, ?, ?)",
                QueryHelper.createQueryINSERT(new Jugador()));
    }

    @Test
    public void selectUpdateDelete() {
        Assert.assertEquals("SELECT * FROM Jugador WHERE id = ?", QueryHelper.createQuerySELECT(Jugador.class));
        Assert.assertEquals("UPDATE Jugador SET nombre = ?, email = ?, passwordHash = ?, saldo = ? WHERE id = ?",
                QueryHelper.createQueryUPDATE(new Jugador()));
        Assert.assertEquals("DELETE FROM Jugador WHERE id = ?", QueryHelper.createQueryDELETE(Jugador.class));
        Assert.assertEquals("DELETE FROM Jugador", QueryHelper.createQueryDELETEALL(Jugador.class));
    }

    @Test
    public void findAllConParametros() {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("email", "marc@upc.edu");
        Assert.assertEquals("SELECT * FROM Jugador WHERE 1=1 AND email = ?",
                QueryHelper.createSelectFindAll(Jugador.class, params));
        params.put("1=1; DROP TABLE Jugador; --", "x");
        Assert.assertThrows(IllegalArgumentException.class, () -> QueryHelper.createSelectFindAll(Jugador.class, params));
    }

    @Test
    public void objectHelper() {
        Assert.assertArrayEquals(new String[]{"id", "nombre", "email", "passwordHash", "saldo"},
                ObjectHelper.getFields(Jugador.class));   // SALDO_INICIAL es static y no sale
        Jugador j = new Jugador();
        ObjectHelper.setter(j, "nombre", "Toni");
        ObjectHelper.setter(j, "passwordhash", "abc");      // sin distinguir mayúsculas
        ObjectHelper.setter(j, "id", 7L);                   // Long de MariaDB -> int
        ObjectHelper.setter(j, "saldo", new java.math.BigDecimal("55.5"));
        Assert.assertEquals("Toni", ObjectHelper.getter(j, "nombre"));
        Assert.assertEquals("abc", j.getPasswordHash());
        Assert.assertEquals(7, j.getId());
        Assert.assertEquals(55.5, j.getSaldo(), 0.001);
    }
}
