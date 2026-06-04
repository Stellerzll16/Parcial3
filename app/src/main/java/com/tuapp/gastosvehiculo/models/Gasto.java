package com.tuapp.gastosvehiculo.models;

public class Gasto {
    private int id;
    private int vehiculoId;
    private String categoria;
    private double monto;
    private String fecha;
    private String notas;
    private int kilometraje;
    private long timestamp;

    public static final String CAT_GASOLINA        = "Gasolina";
    public static final String CAT_ACEITE          = "Aceite";
    public static final String CAT_LLANTAS         = "Llantas";
    public static final String CAT_REPARACION      = "Reparación";
    public static final String CAT_LAVADO          = "Lavado";
    public static final String CAT_SOAT            = "SOAT";
    public static final String CAT_TECNICOMECANICA = "Téc. Mecánica";
    public static final String CAT_OTRO            = "Otro";

    public static final String[] CATEGORIAS = {
            CAT_GASOLINA, CAT_ACEITE, CAT_LLANTAS,
            CAT_REPARACION, CAT_LAVADO, CAT_SOAT,
            CAT_TECNICOMECANICA, CAT_OTRO
    };

    public Gasto() {}

    public Gasto(int vehiculoId, String categoria, double monto,
                 String fecha, String notas, int kilometraje) {
        this.vehiculoId  = vehiculoId;
        this.categoria   = categoria;
        this.monto       = monto;
        this.fecha       = fecha;
        this.notas       = notas;
        this.kilometraje = kilometraje;
        this.timestamp   = System.currentTimeMillis();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getVehiculoId() { return vehiculoId; }
    public void setVehiculoId(int vehiculoId) { this.vehiculoId = vehiculoId; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public double getMonto() { return monto; }
    public void setMonto(double monto) { this.monto = monto; }
    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public String getNotas() { return notas; }
    public void setNotas(String notas) { this.notas = notas; }
    public int getKilometraje() { return kilometraje; }
    public void setKilometraje(int kilometraje) { this.kilometraje = kilometraje; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public String getMontoFormateado() {
        return String.format("$%,.0f", monto);
    }

    public int getColorCategoria() {
        switch (categoria) {
            case CAT_GASOLINA:        return 0xFFFF6B00;
            case CAT_ACEITE:          return 0xFFFFD700;
            case CAT_LLANTAS:         return 0xFF00BCD4;
            case CAT_REPARACION:      return 0xFFF44336;
            case CAT_LAVADO:          return 0xFF4CAF50;
            case CAT_SOAT:            return 0xFF9C27B0;
            case CAT_TECNICOMECANICA: return 0xFF2196F3;
            default:                  return 0xFF607D8B;
        }
    }

    public String getEmojiCategoria() {
        switch (categoria) {
            case CAT_GASOLINA:        return "⛽";
            case CAT_ACEITE:          return "🛢️";
            case CAT_LLANTAS:         return "🔄";
            case CAT_REPARACION:      return "🔧";
            case CAT_LAVADO:          return "🚿";
            case CAT_SOAT:            return "📄";
            case CAT_TECNICOMECANICA: return "🔩";
            default:                  return "💳";
        }
    }
}