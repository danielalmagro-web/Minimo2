package edu.upc.dsa.domain.requests;

import io.swagger.annotations.ApiModel;

import javax.xml.bind.annotation.XmlRootElement;

/** Datos para registrarse. La contraseña se escribe dos veces (password y password2). */
@XmlRootElement
@ApiModel(value = "RegistroRequest", description = "Datos de registro de un jugador")
public class RegistroRequest {
    private String nombre;
    private String email;
    private String password;
    private String password2;

    public RegistroRequest() {
    }

    public RegistroRequest(String nombre, String email, String password, String password2) {
        this.nombre = nombre;
        this.email = email;
        this.password = password;
        this.password2 = password2;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getPassword2() { return password2; }
    public void setPassword2(String password2) { this.password2 = password2; }
}
