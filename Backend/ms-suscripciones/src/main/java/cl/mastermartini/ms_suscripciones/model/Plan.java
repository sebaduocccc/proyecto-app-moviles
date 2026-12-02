package cl.mastermartini.ms_suscripciones.model;

public enum Plan {

    MENSUAL("PRO Mensual", 3990, 1),
    ANUAL("PRO Anual", 39990, 12);

    private final String nombre;
    private final int precio;
    private final int meses;

    Plan(String nombre, int precio, int meses) {
        this.nombre = nombre;
        this.precio = precio;
        this.meses = meses;
    }

    public String getNombre() { return nombre; }
    public int getPrecio() { return precio; }
    public int getMeses() { return meses; }
}
