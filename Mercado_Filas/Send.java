import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.Channel;
import java.util.List;
import java.util.Arrays;

public class Send {
    private final static String QUEUE_NAME = "solicitacoes_transporte";
    
    public static void enviarSolicitacaoTransporte(List<String> produtos) {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost("localhost");

        try {
            Connection connection = factory.newConnection();
            Channel channel = connection.createChannel();

            channel.queueDeclare(QUEUE_NAME, false, false, false, null);

            String mensagem = String.join(",", produtos);

            channel.basicPublish("", QUEUE_NAME, null, mensagem.getBytes("UTF-8"));
            System.out.println(" [x] Enviada solicitação de transporte para: " + mensagem);

            channel.close();
            connection.close();
        } catch (Exception e) {
            System.err.println("Erro ao enviar solicitação de transporte: " + e.getMessage());
            e.printStackTrace();
        }
    }   
}