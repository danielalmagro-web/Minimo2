package edu.upc.dsa.domain.requests;

import io.swagger.annotations.ApiModel;

import javax.xml.bind.annotation.XmlRootElement;

/** Datos para iniciar sesión. */
@XmlRootElement
@ApiModel(value = "LoginRequest", description = "Email y contraseña para iniciar sesión")
public class LoginRequest {
    private String email;
    private String password;

    public LoginRequest() {
    }

    public LoginRequest(String email, String password) {
        this.email = email;
        this.password = password;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
