import java.util.Map;
import java.util.HashMap;
import javax.jws.WebService;
import javax.jws.WebMethod;
import javax.xml.ws.Endpoint;
import javax.jws.WebParam;
import com.fornecedor.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.List;

@WebService(serviceName = "FornecedorService", 
            targetNamespace = "http://estoque.fornecedor.com/",
            endpointInterface = "com.fornecedor.FornecedorPortType"
            )

public class Fornecedor {
    
    private Map<String, Double> catalogo = new HashMap<>();
    
    public Fornecedor() {
        carregarCatalogo();
    }

    private void carregarCatalogo() {
        try (BufferedReader br = new BufferedReader(new FileReader("entrada_produtos.csv"))) {
            // Pula o cabeçalho
            br.readLine();
            
            String linha;
            while ((linha = br.readLine()) != null) {
                String[] dados = linha.split(";");
                if (dados.length >= 4) {
                    String id = dados[0].trim();
                    double preco = Double.parseDouble(dados[3].trim());
                    catalogo.put(id, preco);
                }
            }
            System.out.println("Catálogo carregado com " + catalogo.size() + " produtos");
        } catch (IOException | NumberFormatException e) {
            System.err.println("Erro ao carregar catálogo: " + e.getMessage());
        }
    }

    @WebMethod
    public ComprarProdutosResponse comprarProdutos(ComprarProdutosRequest parameters) {
        ObjectFactory factory = new ObjectFactory();
        ComprarProdutosResponse response = factory.createComprarProdutosResponse();
        
        double total = 0.0;
        for (String produto : parameters.getProdutos()) {
            if (catalogo.containsKey(produto)) {
                total += catalogo.get(produto);
            }
        }
        response.setValorTotal(total);

        Send.enviarSolicitacaoTransporte(parameters.getProdutos());

        return response;
    }

   
    @WebMethod
    public PagarProdutosResponse pagarProdutos(PagarProdutosRequest parameters) {
        ObjectFactory factory = new ObjectFactory();
        PagarProdutosResponse response = factory.createPagarProdutosResponse();
        
        response.setConfirmacao(parameters.getValor() > 0);
        return response;
    }
    
    public static void main(String[] args) {
        Endpoint.publish("http://0.0.0.0:8080/fornecedor", new Fornecedor());
        System.out.println("Serviço Fornecedor SOAP rodando em: http://localhost:8080/fornecedor?wsdl");
    }
}


// Cada solicitação enviada pelo Fornecedor (produtor) para o transporte (consumidor) deve especificar:

// - um pedaço do csv
// - cada solicitação estará limitada em 10 regitros (máximo de 1 caminhão)