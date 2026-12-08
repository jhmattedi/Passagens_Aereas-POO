public class PagamentoDinheiro extends Pagamento{
    private String matriculaFunc;
    //talvez adicionar try and catch pro bghl da matricula do funcionario


    public PagamentoDinheiro(double valortotal, String matriculaFunc) {
        super(valortotal);
        this.matriculaFunc = matriculaFunc;
    }

    public String getMatriculaFunc() {
        return matriculaFunc;
    }
    public void setMatriculaFunc(String matriculaFunc) {
        this.matriculaFunc = matriculaFunc;
    }
    public boolean processarPagamento() {
        return matriculaFunc != null && !matriculaFunc.trim().isEmpty();
    }
}
