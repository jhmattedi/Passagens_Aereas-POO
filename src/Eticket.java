public class Eticket {
    private String numeroEticket;
    private Cliente cliente;
    private Voo voo;
    private String numCadeira;
    private Pagamento pagamento;

    public Eticket(Cliente cliente, Voo voo, String numCadeira, Pagamento pagamento) {
        this.cliente = cliente;
        this.voo = voo;
        this.numCadeira = numCadeira;
        this.pagamento = pagamento;
        this.cliente.gerarNumeroUnico(numCadeira, voo.getCodigoVoo());
        this.numeroEticket = gerarNumeroEticket();
    }
    //metodo p pegar o numero do eticket, basicamente msm ideia do q tem no metodo cliente
    private String gerarNumeroEticket() {
        return numCadeira + "-" + voo.getCodigoVoo();
    }
    //apenas os metodos gets pra n ter risco d mudar algum com set
    public String getNumeroEticket() { return numeroEticket; }
    public Cliente getCliente() { return cliente; }
    public Voo getVoo() { return voo; }
    public String getNumCadeira() { return numCadeira; }
    public Pagamento getPagamento() { return pagamento; }
}