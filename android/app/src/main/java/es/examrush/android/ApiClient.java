package es.examrush.android;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class ApiClient {
    // La API está en /dsaApp/ (BASE_URI de Main.java).
    // Servidor de la asignatura: dsa4.upc.edu, puerto 80 a través del proxy de la UPC
    // (el proxy lo reenvía a la máquina del grupo, 192.168.10.214:8080). Funciona en el móvil y en el emulador.
    // Para probar contra el backend del propio ordenador desde el emulador: "http://10.0.2.2:8080/dsaApp/".
    //private static final String BASE_URL = "http://dsa4.upc.edu/dsaApp/";
    private static final String BASE_URL = "http://10.0.2.2:8080/dsaApp/";
    private static final ApiService API = new Retrofit.Builder().baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create()).build().create(ApiService.class);
    private ApiClient() {}
    public static ApiService api() { return API; }
}
