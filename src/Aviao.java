import java.util.ArrayList;
import java.util.List;

public class Aviao {
    public enum Porte {
        PEQUENO("Pequeno - Embraer E195", 140, 4),
        MEDIO("Médio - Boeing 737", 180, 4),
        GRANDE("Grande - Airbus A330", 220, 6);

        private final String descricao;
        private final int fileiras;
        private final int colunas;

        Porte(String descricao, int fileiras, int colunas) {
            this.descricao = descricao;
            this.fileiras = fileiras;
            this.colunas = colunas;
        }

        public String getDescricao() { return descricao; }
        public int getFileiras() { return fileiras; }
        public int getColunas() { return colunas; }
        public int getCapacidade() { return fileiras * colunas; }
    }

    private Porte porte;

    public Aviao(Porte porte) {
        this.porte = porte;
    }

    public Porte getPorte() { return porte; }
    public void setPorte(Porte porte) { this.porte = porte; }

    public int getCapacidadeMaxima() { return porte.getCapacidade(); }
    public int getFileiras() { return porte.getFileiras(); }
    public int getColunas() { return porte.getColunas(); }

    // metodo p gerar todos os codigos das poltronas p mostrar na interface
    public List<String> gerarMapaAssentos() {
        List<String> lista = new ArrayList<>();
        char[] letras = {'A', 'B', 'C', 'D', 'E', 'F'};
        for (int f = 1; f <= porte.getFileiras(); f++) {
            for (int c = 0; c < porte.getColunas(); c++) {
                lista.add(f + String.valueOf(letras[c]));
            }
        }
        return lista;
    }

    @Override
    public String toString() {
        return porte.getDescricao() + " (" + getCapacidadeMaxima() + " lugares)";
    }
}