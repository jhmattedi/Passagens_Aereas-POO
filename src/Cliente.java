public class Cliente {
    private String cpf; // chavezinha primaria p banco d dados, lembrar disso
    private String nome;
    private String numeroUnicoPassageiro;

    public Cliente(String cpf, String nome) {
        this.cpf = cpf;
        this.nome = nome;
    }

    /* metodo p gerar o codigo unico do cliente,
    usando a ideia de ser o assento mais o codigo do voo
     */
    public void gerarNumeroUnico(String assento, String codigoVoo) {
        this.numeroUnicoPassageiro = assento + "-" + codigoVoo;
    }

    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getNumeroUnicoPassageiro() { return numeroUnicoPassageiro; }
    public void setNumeroUnicoPassageiro(String numeroUnicoPassageiro) { this.numeroUnicoPassageiro = numeroUnicoPassageiro; }

    @Override
    public String toString() {
        return nome + " (CPF: " + cpf + ")";
    }
}