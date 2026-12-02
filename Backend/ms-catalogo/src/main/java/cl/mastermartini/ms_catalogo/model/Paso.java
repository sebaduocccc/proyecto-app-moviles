package cl.mastermartini.ms_catalogo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class Paso {

    @Column(nullable = false, length = 1000)
    private String texto;

    @Column(length = 500)
    private String imageUri;

    public Paso() {
    }

    public Paso(String texto, String imageUri) {
        this.texto = texto;
        this.imageUri = imageUri;
    }

    public String getTexto() { return texto; }
    public void setTexto(String texto) { this.texto = texto; }

    public String getImageUri() { return imageUri; }
    public void setImageUri(String imageUri) { this.imageUri = imageUri; }
}
