import com.rabbitmq.client.*;

import java.io.IOException;

import java.util.ArrayList;
import java.util.List;

public class Recv {
    private final static String QUEUE_NAME = "solicitacoes_transporte";
    private static List<String> bufferProdutos = new ArrayList<>();
    
    public static void main(String[] argv) throws Exception {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost("localhost");
        Connection connection = factory.newConnection();
        Channel channel = connection.createChannel();

        channel.queueDeclare(QUEUE_NAME, false, false, false, null);
        System.out.println(" [*] Aguardando solicitações de transporte. Para sair pressione CTRL+C");

        Consumer consumer = new DefaultConsumer(channel) {
            @Override
            public void handleDelivery(String consumerTag, Envelope envelope, AMQP.BasicProperties properties, byte[] body)
                throws IOException{
                String message = new String(body, "UTF-8");
                System.out.println(" [x] Received '" + message + "'");

                // Acumula produto recebido no buffer
                bufferProdutos.add(message.trim());

                // Quando acumular 10 produtos, processa e limpa buffer
                if (bufferProdutos.size() >= 10) {
                    processarSolicitacao(bufferProdutos);
                    bufferProdutos.clear();
                }
            }
        };
        channel.basicConsume(QUEUE_NAME, true, consumer);
    }
    
    private static void processarSolicitacao(List<String> produtos) {
        System.out.println("Processando caminhão com " + produtos.size() + " itens:");
        for (int i = 0; i < produtos.size(); i++) {
            System.out.println("  - Item " + (i + 1) + ": " + produtos.get(i));
        }
        System.out.println("Todos os itens do caminhão foram organizados para transporte!\n");
    }
}