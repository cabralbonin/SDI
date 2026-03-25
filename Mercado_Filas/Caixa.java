import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Random;
import java.util.List;

/*
    Caixa é o programa que irá consumir as operações do Servidor.
    Caixa não pode falar diretamente com Estoque.
 */

/* sorteia uns itens/cods do txt pra fingir q é uma compra*/

public class Caixa {
    public static void main(String[] args) {
        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 2099);
            IServidor servidor = (IServidor) registry.lookup("ServidorCaixa");
            IEstoque estoque = (IEstoque) registry.lookup("ServidorEstoque");

            // Obtém os IDs válidos do estoque via RMI
            List<String> idsValidos = estoque.listar_ids_disponiveis();
            if (idsValidos.isEmpty()) {
                System.out.println("Estoque está vazio!");
                return;
            }

            String cliente = "Cliente_" + (new Random().nextInt(1000));

            if (servidor.inicializar_venda(cliente)) {
                System.out.println("Venda iniciada para " + cliente);
                Random random = new Random();

                for (int i = 0; i < 20 && !idsValidos.isEmpty(); i++) {
                    String productId = idsValidos.get(random.nextInt(idsValidos.size()));
                    try {
                        double total = servidor.registrar_produto(cliente, productId);
                        System.out.println("Produto " + productId + " registrado. Total parcial: " + total);
                    } catch (Exception e) {
                        System.out.println("Erro ao registrar produto " + productId + ": " + e.getMessage());
                        idsValidos.remove(productId); // tenta outro da próxima vez
                    }
                }

                double total = servidor.consultar_valor_total(cliente);
                System.out.println("Valor total da compra: " + total);

                if (servidor.pagar(cliente, total + 10)) {
                    System.out.println("Pagamento realizado com sucesso!");
                    String relatorio = estoque.relatorio_produtos();
                    System.out.println("\nRelatório de estoque:\n" + relatorio);
                } else {
                    System.out.println("Falha no pagamento!");
                }
            } else {
                System.out.println("Falha ao iniciar venda!");
            }

        } catch (Exception e) {
            System.err.println("Caixa exception: " + e.toString());
            e.printStackTrace();
        }
    }
}