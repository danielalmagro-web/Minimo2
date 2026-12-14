// Ranking general o de un nivel (GET /ranking?limite=10&nivel=N, nivel 0 = todos)
async function cargarRanking() {
  const nivel = document.querySelector('#nivel').value;
  try {
    const ranking = await llamarApi(`/ranking?limite=10&nivel=${nivel}`);
    const lista = document.querySelector('#resultados');
    lista.replaceChildren();
    for (const fila of ranking) {
      const li = document.createElement('li');
      li.textContent = `${fila.nombre}: ${fila.puntuacion} puntos (nivel ${fila.nivel})`;
      lista.append(li);
    }
    mostrarMensaje(ranking.length ? '' : 'Aún no hay partidas guardadas en este nivel.');
  } catch (error) {
    mostrarMensaje(textoError(error));
  }
}

document.querySelector('#cargar').addEventListener('click', cargarRanking);
document.querySelector('#nivel').addEventListener('change', cargarRanking);
cargarRanking();
