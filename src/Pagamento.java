public abstract class Pagamento {
    private double valorTotal;

    public Pagamento(double valortotal) {
        this.valorTotal = valortotal;
    }

    public double getvalorTotal() {
        return valorTotal;
    }
    public void setvalorTotal(double valorTotal) {
        this.valorTotal = valorTotal;
    }
    public abstract boolean processarPagamento();
}
