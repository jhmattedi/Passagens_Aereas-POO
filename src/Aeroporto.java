public class Aeroporto {
    private String sigla; //sigla dos estados q estarão disponiveis
    private String aeroporto;
    private String estado;
    private String cidade;

    public Aeroporto(String sigla, String aeroporto, String estado, String cidade) {
        this.sigla = sigla;
        this.aeroporto = aeroporto;
        this.estado = estado;
        this.cidade = cidade;
    }

    public String getSigla() { return sigla; }
    public void setSigla(String sigla) { this.sigla = sigla; }

    public String getAeroporto() { return aeroporto; }
    public void setAeroporto(String aeroporto) { this.aeroporto = aeroporto; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getCidade() { return cidade; }
    public void setCidade(String cidade) { this.cidade = cidade; }

    @Override
    public String toString() {
        return "Aeroporto{" +
                "sigla='" + sigla + '\'' +
                ", aeroporto='" + aeroporto + '\'' +
                ", estado='" + estado + '\'' +
                ", cidade='" + cidade + '\'' +
                '}';
    }
}