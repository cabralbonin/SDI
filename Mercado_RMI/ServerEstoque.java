import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class ServerEstoque extends UnicastRemoteObject implements IEstoque {
    
    public ServerEstoque() throws RemoteException {
        super();
    }
    
    @Override
    public Integer remover_produto(String id) throws RemoteException {
        return removerProduto(Integer.parseInt(id));
    }
    
    private Integer removerProduto(int codigo) {
        List<String> linhas = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader("estoque.txt"))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                String[] dados = linha.split("\t");

                if (dados.length == 3) {
                    int codigoProduto = Integer.parseInt(dados[0]);

                    if (codigoProduto != codigo) {
                        linhas.add(linha);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Erro ao ler o arquivo: " + e.getMessage());
            return -1;
        } catch (NumberFormatException e) {
            System.err.println("Erro ao converter número: " + e.getMessage());
            return -1;
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter("estoque.txt"))) {
            for (String linha : linhas) {
                bw.write(linha);
                bw.newLine();
            }
            System.out.println("Produto com código " + codigo + " removido com sucesso.");
        } catch (IOException e) {
            System.err.println("Erro ao escrever no arquivo: " + e.getMessage());
        }

        return linhas.size();
    }

    @Override
    public String relatorio_produtos() throws RemoteException {
        StringBuilder estoque = new StringBuilder();

        try (BufferedReader br = new BufferedReader(new FileReader("estoque.txt"))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                estoque.append(linha).append("\n");
            }
        } catch (IOException e) {
            System.err.println("Erro ao ler o arquivo: " + e.getMessage());
            return "";
        }

        return estoque.toString().trim();
    }
    
    @Override
    public double obter_preco(String id) throws RemoteException {
        try (BufferedReader br = new BufferedReader(new FileReader("estoque.txt"))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                String[] dados = linha.split("\t");
                if (dados.length == 3 && dados[0].equals(id)) {
                    return Double.parseDouble(dados[2]);
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Erro ao obter preço: " + e.getMessage());
        }
        return -1.0;
    }

}