const jugador = requerirLogin();

function linea(etiqueta, valor) {
  const termino = document.createElement('dt');
  termino.textContent = etiqueta;
  const detalle = document.createElement('dd');
  detalle.textContent = valor;
  document.querySelector('#datos').append(termino, detalle);
}

// ★ con un 5, ★★ con un 7, ★★★ con un 9
function estrellas(n) {
  return '★'.repeat(n) + '☆'.repeat(3 - n);
}

// Mapa de niveles (GET /jugadores/{id}/progreso): estrellas, mejor nota y 🔒 si está bloqueado
function pintarProgreso(progreso) {
  document.querySelector('#estrellas').textContent = `Estrellas: ${progreso.estrellasTotales} / 15`;
  const lista = document.querySelector('#niveles');
  for (const nivel of progreso.niveles) {
    const li = document.createElement('li');
    li.className = nivel.desbloqueado ? (nivel.aprobado ? 'aprobado' : 'abierto') : 'bloqueado';
    const titulo = document.createElement('strong');
    titulo.textContent = `${nivel.desbloqueado ? '' : '🔒 '}${nivel.numero}. ${nivel.codigo}`;
    const detalle = document.createElement('span');
    detalle.textContent = nivel.desbloqueado
      ? `${nivel.escenario} · ${estrellas(nivel.estrellas)} · ${nivel.mejorNota > 0 ? 'mejor nota ' + nivel.mejorNota : 'sin jugar'}`
      : `${nivel.escenario} · aprueba el nivel anterior`;
    li.append(titulo, detalle);
    lista.append(li);
  }
}

async function cargarPerfil() {
  if (!jugador) return;
  try {
    const [perfil, inventario, partidas, progreso] = await Promise.all([
      llamarApi(`/jugadores/${jugador.id}`),
      llamarApi(`/jugadores/${jugador.id}/inventario`),
      llamarApi(`/jugadores/${jugador.id}/partidas`),
      llamarApi(`/jugadores/${jugador.id}/progreso`)
    ]);
    linea('Nombre', perfil.nombre);
    linea('Email', perfil.email);
    linea('Saldo', `${perfil.saldo} puntos`);

    pintarProgreso(progreso);

    const listaInventario = document.querySelector('#inventario');
    if (!inventario.length) listaInventario.textContent = 'Todavía no tienes objetos.';
    for (const item of inventario) {
      const li = document.createElement('li');
      li.textContent = `${item.nombreObjeto}: ${item.cantidad}`;
      listaInventario.append(li);
    }

    const listaPartidas = document.querySelector('#partidas');
    if (!partidas.length) listaPartidas.textContent = 'Todavía no hay partidas.';
    for (const partida of partidas) {
      const li = document.createElement('li');
      li.textContent = `Nivel ${partida.nivel} · ${partida.puntuacion} puntos · nota ${partida.notaExamen}/10 · `
        + `${estrellas(partida.estrellas)} · +${partida.monedas} monedas · ${partida.fecha}`;
      listaPartidas.append(li);
    }
  } catch (error) {
    mostrarMensaje(textoError(error));
  }
}

cargarPerfil();
