public class Conexoes {
    private Aeroporto origem;
    private Aeroporto destino;
    private double distanciaMilhas;

    public Conexoes(Aeroporto origem, Aeroporto destino, double distanciaMilhas) {
        this.origem = origem;
        this.destino = destino;
        this.distanciaMilhas = distanciaMilhas;
    }

    public Aeroporto getOrigem() { return origem; }
    public void setOrigem(Aeroporto origem) { this.origem = origem; }

    public Aeroporto getDestino() { return destino; }
    public void setDestino(Aeroporto destino) { this.destino = destino; }

    public double getDistanciaMilhas() { return distanciaMilhas; }
    public void setDistanciaMilhas(double distanciaMilhas) { this.distanciaMilhas = distanciaMilhas; }

    //imprimir a sigla da origem pro destino, junto da distancia em milhas
    @Override
    public String toString() {
        return origem.getSigla() + " -> " + destino.getSigla() + " (" + distanciaMilhas + " milhas)";
    }
}
