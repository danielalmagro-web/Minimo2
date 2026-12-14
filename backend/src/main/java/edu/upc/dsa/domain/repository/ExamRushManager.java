package edu.upc.dsa.domain.repository;

import edu.upc.dsa.domain.models.Inventario;
import edu.upc.dsa.domain.models.Jugador;
import edu.upc.dsa.domain.models.Nivel;
import edu.upc.dsa.domain.models.Objeto;
import edu.upc.dsa.domain.models.Partida;
import edu.upc.dsa.domain.to.ProgresoTO;
import edu.upc.dsa.domain.to.RankingTO;
import edu.upc.dsa.exceptions.*;

import java.util.List;

/**
 * Lógica del juego: jugadores, tienda, inventario, niveles, partidas y ranking.
 */
public interface ExamRushManager {

    // Jugadores
    Jugador registrar(String nombre, String email, String password, String password2)
            throws DatosIncorrectosException, EmailYaRegistradoException;
    Jugador login(String email, String password) throws CredencialesIncorrectasException;
    Jugador getJugador(int id) throws JugadorNotFoundException;

    // Tienda
    Objeto addObjeto(String nombre, String descripcion, double precio, int existencias);
    Objeto addObjeto(String nombre, String descripcion, double precio, int existencias, String ventaja);
    List<Objeto> getObjetos();
    Objeto getObjeto(int id) throws ObjetoNotFoundException;
    Inventario comprar(int jugadorId, int objetoId, int cantidad)
            throws DatosIncorrectosException, JugadorNotFoundException, ObjetoNotFoundException, OperacionNoPermitidaException;
    Inventario devolver(int jugadorId, int objetoId, int cantidad)
            throws DatosIncorrectosException, JugadorNotFoundException, ObjetoNotFoundException, OperacionNoPermitidaException;
    List<Inventario> getInventario(int jugadorId) throws JugadorNotFoundException;

    // Niveles (asignaturas)
    List<Nivel> getNiveles();
    Nivel getNivel(int numero) throws NivelNotFoundException;

    // Partidas y ranking
    Partida registrarPartida(int jugadorId, int nivel, int puntuacion, int duracionSegundos)
            throws DatosIncorrectosException, JugadorNotFoundException, NivelNotFoundException, OperacionNoPermitidaException;
    Partida registrarPartida(int jugadorId, int nivel, int puntuacion, int duracionSegundos, int objetoId)
            throws DatosIncorrectosException, JugadorNotFoundException, NivelNotFoundException,
            ObjetoNotFoundException, OperacionNoPermitidaException;
    List<Partida> getPartidas(int jugadorId) throws JugadorNotFoundException;
    ProgresoTO getProgreso(int jugadorId) throws JugadorNotFoundException;
    List<RankingTO> getRanking(int limite) throws DatosIncorrectosException;
    List<RankingTO> getRanking(int limite, int nivel) throws DatosIncorrectosException, NivelNotFoundException;

    int numJugadores();
    int numObjetos();
    void clear();
}
