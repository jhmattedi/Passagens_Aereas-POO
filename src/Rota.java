import java.util.ArrayList;
import java.util.List;

public class Rota {
    // limite maximo de 3 trechos (2 conexoes)
    public static final int MAX_TRECHOS = 3;
    private List<Conexoes> conexoes;

    public Rota() {
        this.conexoes = new ArrayList<>();
    }

    public boolean adicionarConexao(Conexoes trecho) {
        if (conexoes.size() >= MAX_TRECHOS) {
            throw new IllegalStateException("Uma rota pode ter no máximo 2 conexões (3 trechos).");
        }
        // garante continuidade entre o destino do trecho anterior e a origem do proximo
        if (!conexoes.isEmpty()) {
            Aeroporto ultimoDestino = conexoes.get(conexoes.size() - 1).getDestino();
            if (!ultimoDestino.getSigla().equals(trecho.getOrigem().getSigla())) {
                throw new IllegalArgumentException("A origem do próximo trecho deve ser " + ultimoDestino.getSigla());
            }
        }
        return conexoes.add(trecho);
    }

    public List<Conexoes> getConexoes() { return conexoes; }

    public Aeroporto getOrigem() {
        return conexoes.isEmpty() ? null : conexoes.get(0).getOrigem();
    }

    public Aeroporto getDestino() {
        return conexoes.isEmpty() ? null : conexoes.get(conexoes.size() - 1).getDestino();
    }

    public int getQuantidadeConexoes() {
        return Math.max(0, conexoes.size() - 1);
    }

    // soma a distancia de todos os trechos da rota em km
    public double getDistanciaTotal() {
        double total = 0;
        for (Conexoes c : conexoes) {
            total += c.getDistanciaKm();
        }
        return total;
    }

    @Override
    public String toString() {
        if (conexoes.isEmpty()) return "Rota vazia";
        if (getQuantidadeConexoes() == 0) {
            return getOrigem().getCidade() + " para " + getDestino().getCidade() + " (Voo Direto)";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(getOrigem().getCidade()).append(" para ").append(getDestino().getCidade());
        sb.append(" (Conexão em: ");
        for (int i = 0; i < conexoes.size() - 1; i++) {
            sb.append(conexoes.get(i).getDestino().getCidade());
            if (i < conexoes.size() - 2) sb.append(" e ");
        }
        sb.append(")");
        return sb.toString();
    }
}
