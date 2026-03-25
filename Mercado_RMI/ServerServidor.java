import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.rmi.registry.Registry;
import java.rmi.registry.LocateRegistry;
import java.util.HashMap;
import java.util.Map;

/*
 * Implementação do Servidor de caixa.
  */

public class ServerServidor extends UnicastRemoteObject implements IServidor {
    private IEstoque estoque;
    private Map<String, Double> vendasEmAndamento;
    
    public ServerServidor(IEstoque estoque) throws RemoteException {
        super();
        this.estoque = estoque;
        this.vendasEmAndamento = new HashMap<>();
    }
    
    @Override
    public Boolean inicializar_venda(String cliente) throws RemoteException {
        if (vendasEmAndamento.containsKey(cliente)) {
            return false;
        }
        vendasEmAndamento.put(cliente, 0.0);
        return true;
    }
    
       
    @Override
    public double registrar_produto(String cliente, String id) throws RemoteException {
        if (!vendasEmAndamento.containsKey(cliente)) {
            throw new RemoteException("Venda não inicializada para este cliente");
        }

        double preco = estoque.obter_preco(id);
        if (preco < 0) {
            throw new RemoteException("Produto não encontrado no estoque.");
        }

        double total = vendasEmAndamento.get(cliente) + preco;
        vendasEmAndamento.put(cliente, total);

        estoque.remover_produto(id); // remove o produto vendido

        return total;
    }

    @Override
    public double consultar_valor_total(String cliente) throws RemoteException {
        if (!vendasEmAndamento.containsKey(cliente)) {
            throw new RemoteException("Venda não inicializada para este cliente");
        }
        return vendasEmAndamento.get(cliente);
    }
    
    @Override
    public Boolean pagar(String cliente, double valor) throws RemoteException {
        if (!vendasEmAndamento.containsKey(cliente)) {
            throw new RemoteException("Venda não inicializada para este cliente");
        }
        
        double total = vendasEmAndamento.get(cliente);
        if (valor < total) {
            return false;
        }
        
        vendasEmAndamento.remove(cliente);
                
        return true;
    }
    
    public static void main(String[] args) {
      try {
          ServerEstoque estoqueServer = new ServerEstoque();
          
          ServerServidor server = new ServerServidor(estoqueServer);
          
          Registry registry = LocateRegistry.createRegistry(2099);
          registry.rebind("ServidorCaixa", server);
          registry.rebind("ServidorEstoque", estoqueServer);
          
          System.out.println("Servidor de Caixa e Estoque pronto!");
      } catch (Exception e) {
          System.err.println("Server exception: " + e.toString());
          e.printStackTrace();
      }
  }
}
