public class Conexoes {
    private Aeroporto origem;
    private Aeroporto destino;
    private double distanciaKm;

    public Conexoes(Aeroporto origem, Aeroporto destino, double distanciaKm) {
        this.origem = origem;
        this.destino = destino;
        this.distanciaKm = distanciaKm;
    }

    public Aeroporto getOrigem() { return origem; }
    public void setOrigem(Aeroporto origem) { this.origem = origem; }

    public Aeroporto getDestino() { return destino; }
    public void setDestino(Aeroporto destino) { this.destino = destino; }

    public double getDistanciaKm() { return distanciaKm; }
    public void setDistanciaKm(double distanciaKm) { this.distanciaKm = distanciaKm; }

    @Override
    public String toString() {
        return origem.getSigla() + " -> " + destino.getSigla() + " (" + distanciaKm + " km)";
    }
}
