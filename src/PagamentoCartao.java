public class PagamentoCartao extends Pagamento{
    private String numCartao;
    private String tipo;

    public PagamentoCartao(double valortotal, String numCartao, String tipo) {
        super(valortotal);
        this.numCartao = numCartao;
        this.tipo = tipo;
    }

    public String getNumCartao() {
        return numCartao;
    }
    public void setNumCartao(String numCartao) {
        this.numCartao = numCartao;
    }

    public String getTipo() {
        return tipo;
    }
    public void setTipo(String tipo) {
        this.tipo = tipo;
    }
    public boolean processarPagamento() {
        boolean cartaoValido = numCartao != null && numCartao.trim().length() >= 13;
        boolean tipoValido = tipo != null && (tipo.equalsIgnoreCase("CRÉDITO") || tipo.equalsIgnoreCase("DÉBITO"));
        return cartaoValido && tipoValido;
    }
}
