/// El recorrido fijo de cada nivel, escrito como una línea de texto: cada letra es un trozo del camino.
/// Siempre es el mismo para cada nivel, así se puede aprender y mejorar la nota.
///
///   .  suelo sin nada
///   L  libro a media altura (+)              D  distracción a media altura (-): agáchate o salta
///   d  distracción en el suelo (-): salta
///   v  valla baja con un libro encima          A  obstáculo alto con un libro encima
///   T  cartel colgante: hay que agacharse (debajo hay un libro)
///   p  plataforma con un libro encima          q  plataforma con una distracción encima
///   _  hueco: si caes vuelves un poco atrás y pierdes tiempo
///
/// Cada letra mide 1,5 unidades por la velocidad del nivel (GET /niveles), así que todos los
/// recorridos se acaban en unos 10 segundos corriendo sin parar, y hay 12 segundos (más con el café).
public static class Recorridos
{
    public static readonly string[] Mapas =
    {
        // 1 · IO · Mesa de ping pong: para aprender a saltar y a agacharse
        "..L.L..v...LL..d...v.v..LLL..T..L._..ppp..v.",
        // 2 · PP · Cafetería: aparecen los obstáculos altos y las distracciones a media altura
        "..LL..v..D..L.L..A...dd..v.v..T.T..L__L..pqp.",
        // 3 · SO · Biblioteca: más huecos y plataformas con trampa
        "..L.v..A..LL..D.D..T..L._..ppq..A.v..dLd..T.L.",
        // 4 · DSA · Pasillo: todo seguido, hay que encadenar saltos
        "..v.L..dd..A.L..T.T..D.L..__..pqpp..LvL..A..dD",
        // 5 · EA · Aula de examen: el examen final
        "..D.L.v..A.dd.A..TT.D..L__..qpqp..vLv..DdL..A.T",
    };

    /// Mapa del nivel (si hay más niveles que mapas, se repite el último)
    public static string De(int nivel)
    {
        int i = nivel - 1;
        if (i < 0) i = 0;
        if (i >= Mapas.Length) i = Mapas.Length - 1;
        return Mapas[i];
    }
}
