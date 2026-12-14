package edu.upc.dsa.exceptions;

/** El nivel no existe (HTTP 404). */
public class NivelNotFoundException extends ExamRushException {
    public NivelNotFoundException(String mensaje) {
        super(404, mensaje);
    }
}
