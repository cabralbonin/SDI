import java.util.Map;
import java.util.HashMap;
import javax.jws.WebService;
import javax.jws.WebMethod;
import javax.xml.ws.Endpoint;
import javax.jws.WebParam;
import com.fornecedor.*;

@WebService(serviceName = "FornecedorService", 
            targetNamespace = "http://estoque.fornecedor.com/",
            endpointInterface = "com.fornecedor.FornecedorPortType"
            )

public class Fornecedor {
    
    private Map<String, Double> catalogo = new HashMap<>();
    
    public Fornecedor() {
        // Inicializa o catálogo do fornecedor com alguns produtos e preços
        catalogo.put("1000", 25.00); // Mostarda 1kg
        catalogo.put("1001", 30.00); // Presunto 1kg
        catalogo.put("1002", 12.00); // Peixe 200g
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