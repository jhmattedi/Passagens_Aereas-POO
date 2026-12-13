import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class RepositorioDados {

    private static final List<String> MATRICULAS_PADRAO = Arrays.asList("FUNC01", "FUNC02");

    private final VooDAO vooDAO = new VooDAO();
    private final VendaDAO vendaDAO = new VendaDAO();
    private final FuncionarioDAO funcionarioDAO = new FuncionarioDAO();

    private boolean bancoOnline;

    public RepositorioDados() {
        this.bancoOnline = ConexaoBD.testarConexao();
    }

    public boolean isBancoOnline() {
        return bancoOnline;
    }

    public boolean reconectarBanco() {
        this.bancoOnline = ConexaoBD.testarConexao();
        return this.bancoOnline;
    }

    public List<Aeroporto> listarAeroportos() {
        if (bancoOnline) {
            try {
                List<Aeroporto> lista = vooDAO.listarAeroportos();
                if (!lista.isEmpty()) {
                    return lista;
                }
            } catch (SQLException e) {
                bancoOnline = false;
            }
        }
        return new ArrayList<>(criarAeroportosPadrao().values());
    }

    public List<Voo> listarVoosDisponiveis(String siglaOrigem, String siglaDestino) {
        List<Voo> todos;
        if (bancoOnline) {
            try {
                todos = vooDAO.listarVoosDisponiveis(siglaOrigem, siglaDestino);
                sincronizarAssentosDeArquivo(todos);
                // revalida lotacao apos mesclar assentos salvos localmente
                List<Voo> comVaga = new ArrayList<>();
                for (Voo v : todos) {
                    if (!v.isLotado()) {
                        comVaga.add(v);
                    }
                }
                return comVaga;
            } catch (SQLException e) {
                bancoOnline = false;
            }
        }

        List<Voo> disponiveis = new ArrayList<>();
        for (Voo voo : criarVoosPadrao()) {
            sincronizarAssentosDeArquivo(voo);
            Rota rota = voo.getRota();
            if (rota != null && rota.getOrigem() != null && rota.getDestino() != null) {
                boolean mesmaOrigem = rota.getOrigem().getSigla().equalsIgnoreCase(siglaOrigem);
                boolean mesmoDestino = rota.getDestino().getSigla().equalsIgnoreCase(siglaDestino);
                if (mesmaOrigem && mesmoDestino && !voo.isLotado()) {
                    disponiveis.add(voo);
                }
            }
        }
        return disponiveis;
    }

    public boolean validarMatriculaFuncionario(String matricula) {
        if (matricula == null || matricula.trim().isEmpty()) {
            return false;
        }
        if (bancoOnline) {
            try {
                return funcionarioDAO.validarMatricula(matricula);
            } catch (SQLException e) {
                bancoOnline = false;
            }
        }
        return MATRICULAS_PADRAO.contains(matricula.trim().toUpperCase());
    }

    // salva no banco (se ativo) e sempre replica em arquivo local para recuperacao
    public String registrarVenda(Eticket eticket, String caminhoPdf) throws Exception {
        String avisoBanco = null;
        if (bancoOnline) {
            try {
                vendaDAO.registrarVenda(eticket);
            } catch (SQLException e) {
                avisoBanco = "Venda salva em arquivo local (erro no MySQL: " + e.getMessage() + ")";
            }
        } else {
            avisoBanco = "MySQL offline: venda registrada apenas nos arquivos locais.";
        }

        try {
            PersistenciaArquivo.salvarAssentoOcupado(eticket.getVoo().getCodigoVoo(), eticket.getNumCadeira());
            PersistenciaArquivo.registrarVendaEmArquivo(eticket, caminhoPdf);
        } catch (IOException e) {
            throw new IOException("Erro ao gravar arquivos locais da venda: " + e.getMessage(), e);
        }

        eticket.getVoo().reservarAssento(eticket.getNumCadeira());
        return avisoBanco;
    }

    public List<String[]> listarHistoricoVendas() {
        return PersistenciaArquivo.listarHistoricoVendas();
    }

    private void sincronizarAssentosDeArquivo(List<Voo> voos) {
        for (Voo v : voos) {
            sincronizarAssentosDeArquivo(v);
        }
    }

    private void sincronizarAssentosDeArquivo(Voo voo) {
        Set<String> ocupadosArquivo = PersistenciaArquivo.carregarAssentosOcupados(voo.getCodigoVoo());
        for (String assento : ocupadosArquivo) {
            voo.reservarAssento(assento);
        }
    }

    // massa de dados padrao usada quando o MySQL nao estiver disponivel
    private Map<String, Aeroporto> criarAeroportosPadrao() {
        Map<String, Aeroporto> mapa = new LinkedHashMap<>();
        mapa.put("POA", new Aeroporto("POA", "Salgado Filho", "RS", "Porto Alegre"));
        mapa.put("GRU", new Aeroporto("GRU", "Guarulhos", "SP", "São Paulo"));
        mapa.put("GIG", new Aeroporto("GIG", "Galeão", "RJ", "Rio de Janeiro"));
        mapa.put("BSB", new Aeroporto("BSB", "Juscelino Kubitschek", "DF", "Brasília"));
        mapa.put("FOR", new Aeroporto("FOR", "Pinto Martins", "CE", "Fortaleza"));
        return mapa;
    }

    private List<Voo> criarVoosPadrao() {
        Map<String, Aeroporto> a = criarAeroportosPadrao();
        List<Voo> voos = new ArrayList<>();

        Conexoes poaGru = new Conexoes(a.get("POA"), a.get("GRU"), 852.0);
        Conexoes gruBsb = new Conexoes(a.get("GRU"), a.get("BSB"), 873.0);
        Conexoes gruGig = new Conexoes(a.get("GRU"), a.get("GIG"), 357.0);
        Conexoes gigFor = new Conexoes(a.get("GIG"), a.get("FOR"), 2190.0);
        Conexoes bsbFor = new Conexoes(a.get("BSB"), a.get("FOR"), 1685.0);

        Rota rPoaGru = new Rota();
        rPoaGru.adicionarConexao(poaGru);

        Rota rPoaBsb = new Rota();
        rPoaBsb.adicionarConexao(poaGru);
        rPoaBsb.adicionarConexao(gruBsb);

        Rota rPoaFor = new Rota();
        rPoaFor.adicionarConexao(poaGru);
        rPoaFor.adicionarConexao(gruGig);
        rPoaFor.adicionarConexao(gigFor);

        Rota rGruFor = new Rota();
        rGruFor.adicionarConexao(gruBsb);
        rGruFor.adicionarConexao(bsbFor);

        Rota rGruGig = new Rota();
        rGruGig.adicionarConexao(gruGig);

        voos.add(new Voo("PA101", rPoaGru, new Horario("20/12/2026", "08:00", 2), new Aviao(Aviao.Porte.PEQUENO), "A1"));
        voos.add(new Voo("PA102", rPoaGru, new Horario("20/12/2026", "18:30", 5), new Aviao(Aviao.Porte.MEDIO), "A4"));
        voos.add(new Voo("PA202", rPoaBsb, new Horario("25/12/2026", "10:30", 5), new Aviao(Aviao.Porte.MEDIO), "B3"));
        voos.add(new Voo("PA303", rPoaFor, new Horario("10/01/2027", "14:15", 10), new Aviao(Aviao.Porte.GRANDE), "C2"));
        voos.add(new Voo("PA404", rGruFor, new Horario("22/12/2026", "09:45", 4), new Aviao(Aviao.Porte.MEDIO), "D1"));
        voos.add(new Voo("PA505", rGruGig, new Horario("19/12/2026", "16:00", 1), new Aviao(Aviao.Porte.PEQUENO), "B2"));

        return voos;
    }
}
