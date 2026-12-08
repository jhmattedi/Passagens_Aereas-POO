public class Horario {
    private String data; // Formato "dd/MM/yyyy"
    private String hora; // Formato "HH:mm"
    private int intervaloRetornoDias;

    public Horario(String data, String hora, int intervaloRetornoDias) {
        this.data = data;
        this.hora = hora;
        this.intervaloRetornoDias = intervaloRetornoDias;
    }

    public String getData() { return data; }
    public void setData(String data) { this.data = data; }

    public String getHora() { return hora; }
    public void setHora(String hora) { this.hora = hora; }

    public int getIntervaloRetornoDias() { return intervaloRetornoDias; }
    public void setIntervaloRetornoDias(int intervaloRetornoDias) { this.intervaloRetornoDias = intervaloRetornoDias; }

    @Override
    public String toString() {
        return data + " às " + hora;
    }
}