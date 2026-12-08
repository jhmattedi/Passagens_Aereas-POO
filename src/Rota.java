import java.util.ArrayList;
import java.util.List;

public class Rota {
    public static final int MAX_TRECHOS = 3; //static final pq há um maximo de apenas 3 trechos
    private List<Conexoes> conexoes;

    public Rota() {
        this.conexoes = new ArrayList<>();
    }
    //metodo pra adicionar conexoes
    public boolean adicionarConexao(Conexoes trecho) {
        if (conexoes.size() >= MAX_TRECHOS) {
            throw new IllegalStateException("Uma rota pode ter no máximo 2 conexões (3 trechos).");
        }
        if (!conexoes.isEmpty()) {
            Aeroporto ultimoDestino = conexoes.get(conexoes.size() - 1).getDestino();
            if (!ultimoDestino.getSigla().equals(trecho.getOrigem().getSigla())) {
                throw new IllegalArgumentException("A origem do próximo trecho deve ser " + ultimoDestino.getSigla());
            }
        }
        return conexoes.add(trecho);
    }

    public List<Conexoes> getConexoes() { return conexoes; }

    //verificam se origem/destino esta vazio
    public Aeroporto getOrigem() {
        return conexoes.isEmpty() ? null : conexoes.get(0).getOrigem();
    }
    public Aeroporto getDestino() {
        return conexoes.isEmpty() ? null : conexoes.get(conexoes.size() - 1).getDestino();
    }

    public int getQuantidadeConexoes() {
        return Math.max(0, conexoes.size() - 1);
    }
    //calcula a distancia total do trajeto
    public double getDistanciaTotal() {
        double total = 0;
        for (Conexoes c : conexoes) {
            total += c.getDistanciaMilhas();
        }
        return total;
    }

    //metodo pra imprimir se a rota for vazia ou se a rota estiver normal com todos os voos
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