using UnityEngine;

/// El estudiante que corre por el recorrido, visto de lado como en los juegos de plataformas clásicos.
/// Adelante / atrás para moverse, saltar (si mantienes pulsado salta más alto) y agacharse para pasar por debajo
/// de los carteles. Recoge libros y distracciones al tocarlos y acaba el nivel al llegar a la meta.
/// El dibujo está hecho con rectángulos (Dibujo) y se anima desde código hasta que tengamos sprites.
[RequireComponent(typeof(Rigidbody2D), typeof(BoxCollider2D))]
public class PlayerController : MonoBehaviour
{
    public Controles controles;
    public Recorrido recorrido;

    public float velocidadMax = 7f;        // la cambia GameManager según la velocidad del nivel
    public float aceleracion = 45f;
    public float fuerzaSalto = 13f;
    public float gravedad = 3f;

    public bool Activo { get; set; }       // solo se mueve durante la partida

    const float Ancho = 0.8f, Alto = 1.6f, AltoAgachado = 0.8f;
    const float MargenSalto = 0.12f;       // se puede saltar un poco después de dejar el suelo o un poco antes de tocarlo

    private Rigidbody2D rb;
    private BoxCollider2D caja;
    private Transform visual, piernaI, piernaD, brazo, torso;
    private bool enSuelo, agachado;
    private float tiempoSinSuelo, tiempoSalto, fase, parpadeo;

    void Awake()
    {
        rb = GetComponent<Rigidbody2D>();
        rb.gravityScale = gravedad;
        rb.freezeRotation = true;
        rb.interpolation = RigidbodyInterpolation2D.Interpolate;
        rb.collisionDetectionMode = CollisionDetectionMode2D.Continuous;
        caja = GetComponent<BoxCollider2D>();
        // Sin rozamiento: así no se queda pegado a la pared de un obstáculo al saltar
        caja.sharedMaterial = new PhysicsMaterial2D("SinRozamiento") { friction = 0f, bounciness = 0f };
        Tamano(Alto);
        Dibujar();
    }

    /// Coloca al jugador al principio del nivel
    public void Empezar(Vector2 salida, float velocidad)
    {
        velocidadMax = velocidad;
        transform.position = salida;
        Velocidad = Vector2.zero;
        visual.localScale = Vector3.one;
        agachado = false;
        Tamano(Alto);
        parpadeo = 0;
    }

    Vector2 Velocidad
    {
#if UNITY_6000_0_OR_NEWER
        get { return rb.linearVelocity; }
        set { rb.linearVelocity = value; }
#else
        get { return rb.velocity; }
        set { rb.velocity = value; }
#endif
    }

    void Update()
    {
        if (controles != null && controles.ConsumirSalto() && Activo) tiempoSalto = MargenSalto;
        Animar();
    }

    void FixedUpdate()
    {
        enSuelo = Velocidad.y < 0.1f && HayAlgo(new Vector2(0, -0.03f), new Vector2(Ancho * 0.9f, 0.1f));
        tiempoSinSuelo = enSuelo ? 0 : tiempoSinSuelo + Time.fixedDeltaTime;
        tiempoSalto -= Time.fixedDeltaTime;

        var v = Velocidad;
        float dir = 0;
        bool quiereAgacharse = false, salto = false;
        if (Activo && controles != null)
        {
            if (controles.Adelante) dir += 1;
            if (controles.Atras) dir -= 1;
            quiereAgacharse = controles.Agacharse;
            salto = controles.Salto;
        }

        // Agacharse: solo en el suelo. Para levantarse no puede haber nada encima.
        if (quiereAgacharse && enSuelo && !agachado) { agachado = true; Tamano(AltoAgachado); }
        else if (!quiereAgacharse && agachado && !HayAlgo(new Vector2(0, (AltoAgachado + 0.05f + Alto) / 2), new Vector2(Ancho * 0.9f, Alto - AltoAgachado - 0.05f)))
        { agachado = false; Tamano(Alto); }

        float maxima = agachado ? velocidadMax * 0.55f : velocidadMax;
        float acel = enSuelo ? aceleracion : aceleracion * 0.6f;
        v.x = Mathf.MoveTowards(v.x, dir * maxima, acel * Time.fixedDeltaTime);

        if (tiempoSalto > 0 && tiempoSinSuelo < MargenSalto && !agachado)
        {
            v.y = fuerzaSalto;
            tiempoSalto = 0;
            tiempoSinSuelo = MargenSalto;
        }
        // Si sueltas el botón de saltar, el salto es más bajo; al caer, cae un poco más rápido
        if (v.y > 0 && !salto) rb.gravityScale = gravedad * 2.2f;
        else if (v.y < 0) rb.gravityScale = gravedad * 1.3f;
        else rb.gravityScale = gravedad;
        Velocidad = v;

        // Se ha caído por un hueco: vuelve justo antes y pierde el tiempo de la caída
        if (transform.position.y < -4f)
        {
            transform.position = recorrido != null ? recorrido.Reaparicion(transform.position.x) : Vector2.zero;
            Velocidad = Vector2.zero;
            parpadeo = 1f;
        }
    }

    /// ¿Hay algo sólido (no trigger, que no sea yo) en este rectángulo? centro medido desde los pies
    bool HayAlgo(Vector2 desdePies, Vector2 tamano)
    {
        Vector2 centro = (Vector2)transform.position + desdePies;
        foreach (var c in Physics2D.OverlapBoxAll(centro, tamano, 0))
            if (c != caja && !c.isTrigger) return true;
        return false;
    }

    void Tamano(float alto)
    {
        caja.size = new Vector2(Ancho, alto);
        caja.offset = new Vector2(0, alto / 2);   // el origen está en los pies
    }

    void OnTriggerEnter2D(Collider2D other)
    {
        var gm = GameManager.Instance;
        if (gm == null || !gm.EnJuego) return;
        if (other.name == "Meta") { gm.LlegarMeta(); return; }
        var item = other.GetComponent<Recogible>();
        if (item != null && item.Recoger())
        {
            if (!gm.Recoger(item.esLibro, other.transform.position)) parpadeo = 0.6f;
        }
    }

    // ---------- dibujo y animación ----------

    void Dibujar()
    {
        visual = new GameObject("Dibujo").transform;
        visual.SetParent(transform, false);
        Color piel = Dibujo.C(240, 200, 160), gorra = Dibujo.C(230, 60, 50), sudadera = Dibujo.C(40, 90, 190),
              pantalon = Dibujo.C(45, 45, 60), mochila = Dibujo.C(240, 170, 40), zapatos = Dibujo.C(25, 25, 25);

        piernaI = Pierna("Pierna trasera", pantalon, zapatos, 18);
        piernaD = Pierna("Pierna delantera", pantalon, zapatos, 22);
        torso = new GameObject("Torso").transform;
        torso.SetParent(visual, false);
        torso.localPosition = new Vector3(0, 0.62f, 0);
        Dibujo.Rect(torso, "Mochila", -0.3f, 0.25f, 0.28f, 0.48f, mochila, 19);
        Dibujo.Rect(torso, "Sudadera", 0, 0.24f, 0.5f, 0.55f, sudadera, 20);
        Dibujo.Rect(torso, "Cabeza", 0.04f, 0.74f, 0.46f, 0.44f, piel, 21);
        Dibujo.Rect(torso, "Ojo", 0.18f, 0.78f, 0.07f, 0.1f, Color.black, 22);
        Dibujo.Rect(torso, "Gorra", 0.0f, 0.98f, 0.5f, 0.16f, gorra, 23);
        Dibujo.Rect(torso, "Visera", 0.3f, 0.93f, 0.26f, 0.07f, Dibujo.Oscurecer(gorra, 0.8f), 23);
        brazo = new GameObject("Brazo").transform;
        brazo.SetParent(torso, false);
        brazo.localPosition = new Vector3(0, 0.45f, 0);
        Dibujo.Rect(brazo, "Manga", 0, -0.18f, 0.16f, 0.38f, Dibujo.Oscurecer(sudadera, 0.85f), 24);
        Dibujo.Rect(brazo, "Mano", 0, -0.4f, 0.14f, 0.1f, piel, 24);
    }

    Transform Pierna(string nombre, Color pantalon, Color zapato, int orden)
    {
        var p = new GameObject(nombre).transform;
        p.SetParent(visual, false);
        p.localPosition = new Vector3(0, 0.66f, 0);   // cadera
        Dibujo.Rect(p, "Pierna", 0, -0.3f, 0.2f, 0.6f, pantalon, orden);
        Dibujo.Rect(p, "Zapato", 0.06f, -0.62f, 0.3f, 0.1f, zapato, orden);
        return p;
    }

    void Animar()
    {
        var v = Velocidad;
        // Mira hacia donde va
        if (v.x > 0.1f) visual.localScale = new Vector3(1, visual.localScale.y, 1);
        else if (v.x < -0.1f) visual.localScale = new Vector3(-1, visual.localScale.y, 1);

        float angulo;
        if (!enSuelo) angulo = v.y > 0 ? 35f : 20f;                          // en el aire: piernas abiertas
        else
        {
            fase += Mathf.Abs(v.x) * Time.deltaTime * 2.2f;
            angulo = Mathf.Sin(fase) * 40f * Mathf.Clamp01(Mathf.Abs(v.x) / 2f);
        }
        piernaI.localRotation = Quaternion.Euler(0, 0, angulo);
        piernaD.localRotation = Quaternion.Euler(0, 0, -angulo);
        brazo.localRotation = Quaternion.Euler(0, 0, enSuelo ? angulo * 0.8f : 150f);   // brazo arriba al saltar

        // Agachado: se encoge
        float s = agachado ? 0.5f : 1f;
        visual.localScale = new Vector3(visual.localScale.x, Mathf.Lerp(visual.localScale.y, s, 20f * Time.deltaTime), 1);
        torso.localPosition = new Vector3(agachado ? 0.08f : 0, 0.62f, 0);

        // Parpadea al chocar con una distracción o al caer
        if (parpadeo > 0)
        {
            parpadeo -= Time.deltaTime;
            visual.gameObject.SetActive(parpadeo <= 0 || Mathf.Repeat(parpadeo, 0.16f) > 0.08f);
        }
        else if (!visual.gameObject.activeSelf) visual.gameObject.SetActive(true);
    }
}
