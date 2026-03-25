import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/*
 * O controle de estoque é responsável por anotar quais produtos foram vendidos e por entregar um relatório
 * ao final da execução.
 */

public interface IEstoque extends Remote {
    public Integer remover_produto(String id) throws RemoteException;
    public String relatorio_produtos() throws RemoteException;
    public double obter_e_remover_produto(String id) throws RemoteException;
    public List<String> listar_ids_disponiveis() throws RemoteException;
}