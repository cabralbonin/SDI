import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.io.*;
import java.util.*;
import javax.xml.namespace.QName;
import javax.xml.ws.Service;
import java.net.URL;
import java.rmi.registry.Registry;
import java.rmi.registry.LocateRegistry;
import com.fornecedor.*;

public class ServerEstoque extends UnicastRemoteObject implements IEstoque {

    private static final String ARQUIVO = "entrada_produtos.csv";
    private static final String SEPARADOR = ";";
    private FornecedorPortType fornecedor;
    private List<String> fornecedoresEndpoints;

    public ServerEstoque() throws RemoteException {
        super();
        this.fornecedoresEndpoints = new ArrayList<>();
        // Adiciona endpoints dos fornecedores
        fornecedoresEndpoints.add("http://localhost:8080/fornecedor");
        
        // Conecta ao primeiro fornecedor disponível
        conectarFornecedor();
    }

    private void conectarFornecedor() {
        for (String endpoint : fornecedoresEndpoints) {
            try {
                URL wsdlUrl = new URL(endpoint + "?wsdl");
                QName qname = new QName("http://estoque.fornecedor.com/", "FornecedorService");
                Service service = Service.create(wsdlUrl, qname);
                fornecedor = service.getPort(FornecedorPortType.class);
                System.out.println("Conectado ao fornecedor em: " + endpoint);
                break;
            } catch (Exception e) {
                System.err.println("Erro ao conectar ao fornecedor " + endpoint + ": " + e.getMessage());
            }
        }
    }

    @Override
    public Integer remover_produto(String id) throws RemoteException {
        return (obter_e_remover_produto(id) >= 0) ? 1 : -1;
    }

    @Override
    public double obter_e_remover_produto(String id) throws RemoteException {
        List<String> linhasAtualizadas = new ArrayList<>();
        double preco = -1.0;
        boolean encontrado = false;
        boolean esgotou = false;
        String nomeProduto = "";

        try (BufferedReader br = new BufferedReader(new FileReader(ARQUIVO))) {
            String cabecalho = br.readLine();
            linhasAtualizadas.add(cabecalho);

            String linha;
            while ((linha = br.readLine()) != null) {
                String[] dados = linha.split(SEPARADOR);

                if (dados.length == 4 && dados[0].trim().equals(id) && !encontrado) {
                    int quantidade = Integer.parseInt(dados[2].trim());
                    preco = Double.parseDouble(dados[3].trim());
                    nomeProduto = dados[1].trim();

                    if (quantidade > 1) {
                        String novaLinha = dados[0] + SEPARADOR + dados[1] + SEPARADOR + 
                                         (quantidade - 1) + SEPARADOR + dados[3];
                        linhasAtualizadas.add(novaLinha);
                    } else {
                        esgotou = true;
                    }
                    encontrado = true;
                } else {
                    linhasAtualizadas.add(linha);
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Erro ao processar estoque: " + e.getMessage());
            return -1.0;
        }

        if (!encontrado) return -1.0;

        // Se o produto esgotou, pede ao fornecedor
        if (esgotou && fornecedor != null) {
            try {
                ObjectFactory factory = new ObjectFactory();
                ComprarProdutosRequest compraRequest = factory.createComprarProdutosRequest();
                compraRequest.getProdutos().add(id);
                
                ComprarProdutosResponse compraResponse = fornecedor.comprarProdutos(compraRequest);
                double valor = compraResponse.getValorTotal();
                
                PagarProdutosRequest pagamentoRequest = factory.createPagarProdutosRequest();
                pagamentoRequest.setValor(valor);
                
                PagarProdutosResponse pagamentoResponse = fornecedor.pagarProdutos(pagamentoRequest);
                
                if (pagamentoResponse.isConfirmacao()) {
                    System.out.println("Reposição do produto " + id + " (" + nomeProduto + ") solicitada ao fornecedor");
                    // Adiciona 10 unidades do produto de volta ao estoque
                    adicionarProdutoAoEstoque(id, nomeProduto, 10, preco);
                }
            } catch (Exception e) {
                System.err.println("Erro ao solicitar produto ao fornecedor: " + e.getMessage());
                // Tenta reconectar a outro fornecedor
                conectarFornecedor();
            }
        }

        // Atualiza o arquivo de estoque
        atualizarArquivoEstoque(linhasAtualizadas);

        return preco;
    }

    private void adicionarProdutoAoEstoque(String id, String nome, int quantidade, double preco) {
        List<String> linhas = new ArrayList<>();
        boolean produtoExistente = false;

        try (BufferedReader br = new BufferedReader(new FileReader(ARQUIVO))) {
            String cabecalho = br.readLine();
            linhas.add(cabecalho);

            String linha;
            while ((linha = br.readLine()) != null) {
                String[] dados = linha.split(SEPARADOR);
                if (dados.length == 4 && dados[0].trim().equals(id)) {
                    // Atualiza a quantidade do produto existente
                    int qtdAtual = Integer.parseInt(dados[2].trim());
                    String novaLinha = id + SEPARADOR + nome + SEPARADOR + 
                                      (qtdAtual + quantidade) + SEPARADOR + preco;
                    linhas.add(novaLinha);
                    produtoExistente = true;
                } else {
                    linhas.add(linha);
                }
            }

            // Se o produto não existia no estoque, adiciona como novo
            if (!produtoExistente) {
                String novaLinha = id + SEPARADOR + nome + SEPARADOR + quantidade + SEPARADOR + preco;
                linhas.add(novaLinha);
            }

            atualizarArquivoEstoque(linhas);
        } catch (IOException | NumberFormatException e) {
            System.err.println("Erro ao adicionar produto ao estoque: " + e.getMessage());
        }
    }

    private void atualizarArquivoEstoque(List<String> linhas) throws RemoteException {
        File arquivoTemp = new File(ARQUIVO + ".tmp");
        
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(arquivoTemp))) {
            for (String linha : linhas) {
                bw.write(linha);
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Erro ao salvar estoque temporário: " + e.getMessage());
            throw new RemoteException("Erro ao atualizar estoque");
        }

        // Substitui o arquivo original pelo temporário
        File arquivoOriginal = new File(ARQUIVO);
        if (!arquivoTemp.renameTo(arquivoOriginal)) {
            System.err.println("Erro ao substituir arquivo de estoque");
            throw new RemoteException("Erro ao atualizar estoque");
        }
    }

    @Override
    public List<String> listar_ids_disponiveis() throws RemoteException {
        List<String> ids = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(ARQUIVO))) {
            br.readLine(); // pula cabeçalho
            String linha;
            while ((linha = br.readLine()) != null) {
                String[] dados = linha.split(SEPARADOR);
                if (dados.length == 4 && Integer.parseInt(dados[2].trim()) > 0) {
                    ids.add(dados[0].trim());
                }
            }
        } catch (IOException e) {
            System.err.println("Erro ao ler IDs do estoque: " + e.getMessage());
            throw new RemoteException("Erro ao listar IDs disponíveis");
        }

        return ids;
    }

    @Override
    public String relatorio_produtos() throws RemoteException {
        StringBuilder sb = new StringBuilder();

        try (BufferedReader br = new BufferedReader(new FileReader(ARQUIVO))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                sb.append(linha).append("\n");
            }
        } catch (IOException e) {
            System.err.println("Erro ao gerar relatório: " + e.getMessage());
            throw new RemoteException("Erro ao gerar relatório");
        }

        return sb.toString().trim();
    }

    public void adicionarFornecedor(String endpoint) throws RemoteException {
        if (!fornecedoresEndpoints.contains(endpoint)) {
            fornecedoresEndpoints.add(endpoint);
            System.out.println("Novo fornecedor adicionado: " + endpoint);
            
            // Se não está conectado a nenhum fornecedor, tenta conectar a este novo
            if (fornecedor == null) {
                conectarFornecedor();
            }
        }
    }

    public static void main(String[] args) {
        try {
            ServerEstoque estoque = new ServerEstoque();
            Registry registry = LocateRegistry.createRegistry(2099);
            registry.rebind("ServidorEstoque", estoque);
            System.out.println("Servidor de Estoque pronto!");
        } catch (Exception e) {
            System.err.println("ServerEstoque exception: " + e.toString());
            e.printStackTrace();
        }
    }
}