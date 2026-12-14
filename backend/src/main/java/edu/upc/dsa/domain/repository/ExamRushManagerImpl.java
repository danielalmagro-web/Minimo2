package edu.upc.dsa.domain.repository;

import edu.upc.dsa.domain.models.Inventario;
import edu.upc.dsa.domain.models.Jugador;
import edu.upc.dsa.domain.models.Nivel;
import edu.upc.dsa.domain.models.Objeto;
import edu.upc.dsa.domain.models.Partida;
import edu.upc.dsa.domain.models.Progreso;
import edu.upc.dsa.domain.to.NivelProgresoTO;
import edu.upc.dsa.domain.to.ProgresoTO;
import edu.upc.dsa.domain.to.RankingTO;
import edu.upc.dsa.exceptions.*;
import edu.upc.dsa.orm.FactorySession;
import edu.upc.dsa.orm.Session;
import edu.upc.dsa.orm.dao.IInventarioDAO;
import edu.upc.dsa.orm.dao.IJugadorDAO;
import edu.upc.dsa.orm.dao.IObjetoDAO;
import edu.upc.dsa.orm.dao.IPartidaDAO;
import edu.upc.dsa.orm.dao.IProgresoDAO;
import edu.upc.dsa.orm.dao.InventarioDAOImpl;
import edu.upc.dsa.orm.dao.JugadorDAOImpl;
import edu.upc.dsa.orm.dao.ObjetoDAOImpl;
import edu.upc.dsa.orm.dao.PartidaDAOImpl;
import edu.upc.dsa.orm.dao.ProgresoDAOImpl;
import edu.upc.dsa.util.PasswordUtils;
import edu.upc.dsa.util.Validaciones;
import org.apache.log4j.Logger;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Lógica del juego con los datos guardados en MariaDB (a través de los DAO del ORM).
 * Es un Singleton: toda la aplicación comparte la misma instancia.
 *
 * Las operaciones que cambian varias tablas a la vez (comprar, devolver, guardar una partida) se hacen en una
 * transacción: o se guarda todo o, si algo falla, rollback y no se guarda nada.
 */
public class ExamRushManagerImpl implements ExamRushManager {
    private static ExamRushManager instance;
    final static Logger logger = Logger.getLogger(ExamRushManagerImpl.class);

    private final IJugadorDAO jugadorDAO;
    private final IObjetoDAO objetoDAO;
    private final IInventarioDAO inventarioDAO;
    private final IPartidaDAO partidaDAO;
    private final IProgresoDAO progresoDAO;

    private ExamRushManagerImpl() {
        this.jugadorDAO = new JugadorDAOImpl();
        this.objetoDAO = new ObjetoDAOImpl();
        this.inventarioDAO = new InventarioDAOImpl();
        this.partidaDAO = new PartidaDAOImpl();
        this.progresoDAO = new ProgresoDAOImpl();
    }

    public static synchronized ExamRushManager getInstance() {
        if (instance == null) instance = new ExamRushManagerImpl();
        return instance;
    }

    // ---------------------------------------------------------------- Jugadores

    @Override
    public synchronized Jugador registrar(String nombre, String email, String password, String password2)
            throws DatosIncorrectosException, EmailYaRegistradoException {
        logger.info("registrar(" + nombre + ", " + email + ")");
        // Validaciones de servidor (mismas reglas que la web)
        Validaciones.validarNombre(nombre);
        Validaciones.validarEmail(email);
        Validaciones.validarPassword(password);
        Validaciones.validarPasswordsIguales(password, password2);

        String emailNormalizado = email.trim().toLowerCase();
        if (this.jugadorDAO.getJugadorByEmail(emailNormalizado) != null) {
            logger.warn("email ya registrado " + emailNormalizado);
            throw new EmailYaRegistradoException("Ya existe una cuenta con ese email.");
        }

        int id = this.jugadorDAO.addJugador(nombre.trim(), emailNormalizado, PasswordUtils.hash(password));
        Jugador j = this.jugadorDAO.getJugador(id);
        logger.info("nuevo jugador " + j);
        return j;
    }

    @Override
    public Jugador login(String email, String password) throws CredencialesIncorrectasException {
        logger.info("login(" + email + ")");
        if (email == null || password == null)
            throw new CredencialesIncorrectasException("Email o contraseña incorrectos.");
        Jugador j = this.jugadorDAO.getJugadorByEmail(email.trim().toLowerCase());
        if (j == null || !j.getPasswordHash().equals(PasswordUtils.hash(password))) {
            logger.warn("login incorrecto " + email);
            throw new CredencialesIncorrectasException("Email o contraseña incorrectos.");
        }
        return j;
    }

    @Override
    public Jugador getJugador(int id) throws JugadorNotFoundException {
        Jugador j = this.jugadorDAO.getJugador(id);
        if (j == null) {
            logger.warn("jugador no encontrado " + id);
            throw new JugadorNotFoundException("El jugador " + id + " no existe.");
        }
        return j;
    }

    // ---------------------------------------------------------------- Tienda

    @Override
    public Objeto addObjeto(String nombre, String descripcion, double precio, int existencias) {
        return this.addObjeto(nombre, descripcion, precio, existencias, null);
    }

    @Override
    public synchronized Objeto addObjeto(String nombre, String descripcion, double precio, int existencias, String ventaja) {
        Objeto o = this.objetoDAO.addObjeto(new Objeto(0, nombre, descripcion, precio, existencias, ventaja));
        logger.info("nuevo objeto " + o);
        return o;
    }

    @Override
    public List<Objeto> getObjetos() {
        return this.objetoDAO.getObjetos();
    }

    @Override
    public Objeto getObjeto(int id) throws ObjetoNotFoundException {
        Objeto o = this.objetoDAO.getObjeto(id);
        if (o == null) {
            logger.warn("objeto no encontrado " + id);
            throw new ObjetoNotFoundException("El objeto " + id + " no existe.");
        }
        return o;
    }

    @Override
    public synchronized Inventario comprar(int jugadorId, int objetoId, int cantidad)
            throws DatosIncorrectosException, JugadorNotFoundException, ObjetoNotFoundException, OperacionNoPermitidaException {
        logger.info("comprar(jugador=" + jugadorId + ", objeto=" + objetoId + ", cantidad=" + cantidad + ")");
        Validaciones.validarId(jugadorId, "jugadorId");
        Validaciones.validarId(objetoId, "objetoId");
        Validaciones.validarCantidad(cantidad);
        this.getJugador(jugadorId);
        this.getObjeto(objetoId);

        Session session = null;
        try {
            session = FactorySession.openSession();
            session.beginTransaction();
            Jugador j = this.jugadorDAO.getJugador(session, jugadorId);
            Objeto o = this.objetoDAO.getObjeto(session, objetoId);

            if (o.getExistencias() < cantidad)
                throw new OperacionNoPermitidaException("No hay existencias suficientes.");
            double total = o.getPrecio() * cantidad;
            if (j.getSaldo() < total)
                throw new OperacionNoPermitidaException("No tienes saldo suficiente.");

            j.setSaldo(j.getSaldo() - total);
            this.jugadorDAO.updateJugador(session, j);
            o.setExistencias(o.getExistencias() - cantidad);
            this.objetoDAO.updateObjeto(session, o);

            Inventario inv = this.inventarioDAO.getInventario(session, jugadorId, objetoId);
            if (inv == null) {
                inv = new Inventario(jugadorId, objetoId, o.getNombre(), cantidad);
                this.inventarioDAO.addInventario(session, inv);
            } else {
                inv.setCantidad(inv.getCantidad() + cantidad);
                this.inventarioDAO.updateInventario(session, inv);
            }
            session.commit();
            return inv;
        } catch (OperacionNoPermitidaException | RuntimeException e) {
            if (session != null) session.rollback();
            throw e;
        } finally {
            if (session != null) session.close();
        }
    }

    @Override
    public synchronized Inventario devolver(int jugadorId, int objetoId, int cantidad)
            throws DatosIncorrectosException, JugadorNotFoundException, ObjetoNotFoundException, OperacionNoPermitidaException {
        logger.info("devolver(jugador=" + jugadorId + ", objeto=" + objetoId + ", cantidad=" + cantidad + ")");
        Validaciones.validarId(jugadorId, "jugadorId");
        Validaciones.validarId(objetoId, "objetoId");
        Validaciones.validarCantidad(cantidad);
        this.getJugador(jugadorId);
        this.getObjeto(objetoId);

        Session session = null;
        try {
            session = FactorySession.openSession();
            session.beginTransaction();
            Inventario inv = this.inventarioDAO.getInventario(session, jugadorId, objetoId);
            if (inv == null || inv.getCantidad() < cantidad)
                throw new OperacionNoPermitidaException("No puedes devolver más unidades de las que tienes.");

            Jugador j = this.jugadorDAO.getJugador(session, jugadorId);
            Objeto o = this.objetoDAO.getObjeto(session, objetoId);
            j.setSaldo(j.getSaldo() + o.getPrecio() * cantidad);
            this.jugadorDAO.updateJugador(session, j);
            o.setExistencias(o.getExistencias() + cantidad);
            this.objetoDAO.updateObjeto(session, o);

            inv.setCantidad(inv.getCantidad() - cantidad);
            if (inv.getCantidad() == 0) this.inventarioDAO.deleteInventario(session, inv);
            else this.inventarioDAO.updateInventario(session, inv);
            session.commit();
            return inv;
        } catch (OperacionNoPermitidaException | RuntimeException e) {
            if (session != null) session.rollback();
            throw e;
        } finally {
            if (session != null) session.close();
        }
    }

    @Override
    public List<Inventario> getInventario(int jugadorId) throws JugadorNotFoundException {
        this.getJugador(jugadorId);
        return this.inventarioDAO.getInventarioByJugador(jugadorId);
    }

    // ---------------------------------------------------------------- Niveles

    @Override
    public List<Nivel> getNiveles() {
        return Niveles.getNiveles();
    }

    @Override
    public Nivel getNivel(int numero) throws NivelNotFoundException {
        Nivel n = Niveles.getNivel(numero);
        if (n == null) {
            logger.warn("nivel no encontrado " + numero);
            throw new NivelNotFoundException("El nivel " + numero + " no existe (hay del 1 al " + Niveles.NUM_NIVELES + ").");
        }
        return n;
    }

    // ---------------------------------------------------------------- Partidas y ranking

    @Override
    public Partida registrarPartida(int jugadorId, int nivel, int puntuacion, int duracionSegundos)
            throws DatosIncorrectosException, JugadorNotFoundException, NivelNotFoundException, OperacionNoPermitidaException {
        try {
            return this.registrarPartida(jugadorId, nivel, puntuacion, duracionSegundos, 0);
        } catch (ObjetoNotFoundException e) {
            throw new IllegalStateException(e);   // sin objeto (0) no puede pasar
        }
    }

    /**
     * Guarda una partida: nota y estrellas según el nivel, monedas para el saldo del jugador,
     * progreso del nivel y, si ha elegido una ventaja (objetoId), se gasta una unidad del inventario.
     */
    @Override
    public synchronized Partida registrarPartida(int jugadorId, int nivel, int puntuacion, int duracionSegundos, int objetoId)
            throws DatosIncorrectosException, JugadorNotFoundException, NivelNotFoundException,
            ObjetoNotFoundException, OperacionNoPermitidaException {
        logger.info("registrarPartida(jugador=" + jugadorId + ", nivel=" + nivel + ", puntuacion=" + puntuacion
                + ", objeto=" + objetoId + ")");
        Validaciones.validarId(jugadorId, "jugadorId");
        Validaciones.validarPuntuacion(puntuacion);
        if (duracionSegundos < 1 || duracionSegundos > 300)
            throw new DatosIncorrectosException("La duración debe estar entre 1 y 300 segundos.");
        this.getJugador(jugadorId);
        Nivel n = this.getNivel(nivel);
        if (!this.estaDesbloqueado(jugadorId, nivel)) {
            logger.warn("nivel bloqueado " + nivel + " para el jugador " + jugadorId);
            throw new OperacionNoPermitidaException("El nivel " + nivel + " (" + n.getCodigo() + ") está bloqueado: aprueba antes el examen de "
                    + this.getNivel(nivel - 1).getCodigo() + ".");
        }
        if (objetoId < 0) throw new DatosIncorrectosException("objetoId no puede ser negativo.");
        if (objetoId > 0) this.getObjeto(objetoId);

        double nota = Niveles.calcularNota(n, puntuacion);
        int estrellas = Niveles.calcularEstrellas(nota);
        String fecha = new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date());
        Partida p = new Partida(0, jugadorId, nivel, puntuacion, duracionSegundos, nota, estrellas, fecha);
        p.setMonedas(Niveles.calcularMonedas(n, nota));

        // Partida, objeto gastado, monedas y progreso: o se guarda todo o nada
        Session session = null;
        try {
            session = FactorySession.openSession();
            session.beginTransaction();

            if (objetoId > 0) {
                Inventario inv = this.inventarioDAO.getInventario(session, jugadorId, objetoId);
                if (inv == null || inv.getCantidad() < 1)
                    throw new OperacionNoPermitidaException("No tienes ese objeto en el inventario.");
                inv.setCantidad(inv.getCantidad() - 1);
                if (inv.getCantidad() == 0) this.inventarioDAO.deleteInventario(session, inv);
                else this.inventarioDAO.updateInventario(session, inv);
            }

            Jugador j = this.jugadorDAO.getJugador(session, jugadorId);
            j.setSaldo(j.getSaldo() + p.getMonedas());
            this.jugadorDAO.updateJugador(session, j);

            this.partidaDAO.addPartida(session, p);
            Progreso progreso = this.progresoDAO.getProgreso(session, jugadorId, nivel);
            if (progreso == null) {
                this.progresoDAO.addProgreso(session, new Progreso(jugadorId, nivel, nota, estrellas));
            } else if (nota > progreso.getMejorNota()) {
                progreso.setMejorNota(nota);
                progreso.setEstrellas(estrellas);
                this.progresoDAO.updateProgreso(session, progreso);
            }
            session.commit();
        } catch (OperacionNoPermitidaException | RuntimeException e) {
            if (session != null) session.rollback();
            throw e;
        } finally {
            if (session != null) session.close();
        }
        logger.info("partida guardada " + p);
        return p;
    }

    /** El nivel 1 siempre se puede jugar; los demás, si se ha aprobado el anterior. */
    private boolean estaDesbloqueado(int jugadorId, int nivel) {
        if (nivel <= 1) return true;
        Nivel anterior = Niveles.getNivel(nivel - 1);
        for (Progreso pr : this.progresoDAO.getProgresoByJugador(jugadorId)) {
            if (pr.getNivel() == nivel - 1) return Niveles.aprobado(anterior, pr.getMejorNota());
        }
        return false;
    }

    @Override
    public ProgresoTO getProgreso(int jugadorId) throws JugadorNotFoundException {
        this.getJugador(jugadorId);
        Map<Integer, Progreso> porNivel = new HashMap<>();
        for (Progreso pr : this.progresoDAO.getProgresoByJugador(jugadorId)) porNivel.put(pr.getNivel(), pr);

        ProgresoTO to = new ProgresoTO(jugadorId);
        boolean desbloqueado = true;            // el nivel 1 siempre
        int estrellasTotales = 0;
        for (Nivel n : Niveles.getNiveles()) {
            Progreso pr = porNivel.get(n.getNumero());
            double mejorNota = pr == null ? 0 : pr.getMejorNota();
            int estrellas = pr == null ? 0 : pr.getEstrellas();
            boolean aprobado = pr != null && Niveles.aprobado(n, mejorNota);
            to.getNiveles().add(new NivelProgresoTO(n, mejorNota, estrellas, aprobado, desbloqueado));
            if (desbloqueado) to.setNivelMaximo(n.getNumero());
            estrellasTotales += estrellas;
            desbloqueado = desbloqueado && aprobado;   // el siguiente solo si se aprueba este
        }
        to.setEstrellasTotales(estrellasTotales);
        return to;
    }

    @Override
    public List<Partida> getPartidas(int jugadorId) throws JugadorNotFoundException {
        this.getJugador(jugadorId);
        List<Partida> resultado = this.partidaDAO.getPartidasByJugador(jugadorId);
        // Las más recientes primero (el id es AUTO_INCREMENT)
        Collections.sort(resultado, new Comparator<Partida>() {
            @Override
            public int compare(Partida a, Partida b) {
                return Integer.compare(b.getId(), a.getId());
            }
        });
        return resultado.size() > 10 ? new ArrayList<>(resultado.subList(0, 10)) : resultado;
    }

    @Override
    public List<RankingTO> getRanking(int limite) throws DatosIncorrectosException {
        List<Partida> ordenadas = this.partidaDAO.getPartidas();
        return this.ranking(ordenadas, limite);
    }

    /** Ranking de un nivel (nivel 0 = todos los niveles). */
    @Override
    public List<RankingTO> getRanking(int limite, int nivel) throws DatosIncorrectosException, NivelNotFoundException {
        if (nivel == 0) return this.getRanking(limite);
        this.getNivel(nivel);
        List<Partida> delNivel = new ArrayList<>();
        for (Partida p : this.partidaDAO.getPartidas()) {
            if (p.getNivel() == nivel) delNivel.add(p);
        }
        return this.ranking(delNivel, limite);
    }

    private List<RankingTO> ranking(List<Partida> ordenadas, int limite) throws DatosIncorrectosException {
        if (limite < 1 || limite > 100) throw new DatosIncorrectosException("El límite debe estar entre 1 y 100.");
        Collections.sort(ordenadas, new Comparator<Partida>() {
            @Override
            public int compare(Partida a, Partida b) {
                int c = Integer.compare(b.getPuntuacion(), a.getPuntuacion());
                return c != 0 ? c : Integer.compare(a.getId(), b.getId());   // empate: la primera que se jugó
            }
        });
        Map<Integer, String> nombres = new HashMap<>();
        List<RankingTO> ranking = new ArrayList<>();
        for (Partida p : ordenadas) {
            if (ranking.size() >= limite) break;
            if (!nombres.containsKey(p.getJugadorId())) {
                Jugador j = this.jugadorDAO.getJugador(p.getJugadorId());
                nombres.put(p.getJugadorId(), j == null ? null : j.getNombre());
            }
            String nombre = nombres.get(p.getJugadorId());
            if (nombre == null) continue;
            ranking.add(new RankingTO(ranking.size() + 1, nombre, p.getPuntuacion(), p.getNivel()));
        }
        return ranking;
    }

    // ---------------------------------------------------------------- Utilidades

    @Override
    public int numJugadores() { return this.jugadorDAO.getJugadores().size(); }

    @Override
    public int numObjetos() { return this.objetoDAO.getObjetos().size(); }

    /** Vacía todas las tablas (lo usan los tests, con la base de datos examrush_test). */
    @Override
    public synchronized void clear() {
        // Primero las tablas que apuntan a otras (claves foráneas)
        this.progresoDAO.clear();
        this.inventarioDAO.clear();
        this.partidaDAO.clear();
        this.objetoDAO.clear();
        this.jugadorDAO.clear();
    }
}
