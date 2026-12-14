using System.Collections.Generic;
using UnityEngine;
using UnityEngine.EventSystems;
using UnityEngine.UI;

/// Botón que cuenta mientras se mantiene pulsado (un Button normal solo avisa al soltar).
/// Admite varios dedos a la vez: se puede correr y saltar al mismo tiempo.
public class BotonTactil : MonoBehaviour, IPointerDownHandler, IPointerUpHandler, IPointerExitHandler
{
    private readonly HashSet<int> dedos = new HashSet<int>();
    private Image imagen;
    private Color normal;

    public bool Pulsado { get { return dedos.Count > 0; } }

    void Awake()
    {
        imagen = GetComponent<Image>();
        if (imagen != null) normal = imagen.color;
    }

    public void OnPointerDown(PointerEventData e) { dedos.Add(e.pointerId); Pintar(); }
    public void OnPointerUp(PointerEventData e) { dedos.Remove(e.pointerId); Pintar(); }
    // Si el dedo se sale del botón, deja de contar
    public void OnPointerExit(PointerEventData e) { dedos.Remove(e.pointerId); Pintar(); }

    void OnDisable() { dedos.Clear(); Pintar(); }

    void Pintar()
    {
        if (imagen == null) return;
        imagen.color = Pulsado ? new Color(normal.r, normal.g, normal.b, Mathf.Min(1f, normal.a + 0.35f)) : normal;
    }
}
