import java.util.ArrayList;
import java.util.List;

public class Voo {
    private String codigoVoo;
    private Rota rota;
    private Horario horario;
    private Aviao aviao;
    private String portaoEmbarque;
    private List<String> assentosOcupados;

    public Voo(String codigoVoo, Rota rota, Horario horario, Aviao aviao, String portaoEmbarque) {
        this.codigoVoo = codigoVoo;
        this.rota = rota;
        this.horario = horario;
        this.aviao = aviao;
        this.portaoEmbarque = portaoEmbarque;
        this.assentosOcupados = new ArrayList<>();
    }

    public int getVagasDisponiveis() {
        return aviao.getCapacidadeMaxima() - assentosOcupados.size();
    }

    public double getPercentualVagas() {
        return ((double) getVagasDisponiveis() / aviao.getCapacidadeMaxima()) * 100.0;
    }
    //ve se o aviao ta lotado
    public boolean isLotado() {
        return getVagasDisponiveis() <= 0;
    }
    //ve se o assento ta ocupado
    public boolean isAssentoOcupado(String assento) {
        return assentosOcupados.contains(assento);
    }
    //reserva o assento p cliente
    public boolean reservarAssento(String assento) {
        if (isLotado() || isAssentoOcupado(assento)) return false;
        assentosOcupados.add(assento);
        return true;
    }

    /*gets das variaveis, nao tem set pq é atributo privado, poderia prejudicar
    de tal forma q outra classe poderia susbtituir a lista intera
    */
    public String getCodigoVoo() { return codigoVoo; }
    public Rota getRota() { return rota; }
    public Horario getHorario() { return horario; }
    public Aviao getAviao() { return aviao; }
    public String getPortaoEmbarque() { return portaoEmbarque; }
    public List<String> getAssentosOcupados() { return assentosOcupados; }

    @Override
    public String toString() {
        return "[" + codigoVoo + "] " + horario + " | " + aviao.getPorte().name() + " | Vagas: " + getVagasDisponiveis();
    }
}