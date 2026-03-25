import java.io.*;
import java.net.*;
import java.util.HashMap;
import java.util.Map;

public class DotServer {
    private static final int TCP_PORT = 65432;
    private static final int UDP_PORT = 65433;
    private static final Map<String, String> storedDots = new HashMap<>();

    public static void main(String[] args) {
        storedDots.put("graph1", "graph G { A -- B; B -- C; C -- A; }");
        storedDots.put("graph2", "digraph G { A -> B; B -> C; C -> A; }");
        
        new Thread(DotServer::startTcpServer).start();
        new Thread(DotServer::startUdpServer).start();
    }

    private static void startTcpServer() {
        try (ServerSocket serverSocket = new ServerSocket(TCP_PORT)) {
            System.out.println("Servidor TCP rodando na porta " + TCP_PORT);
            while (true) {
                try (Socket clientSocket = serverSocket.accept();
                     BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                     PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)) {
                    
                    String request = in.readLine();
                    String response = storedDots.getOrDefault(request, "Erro: DOT não encontrado");
                    out.println(response);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void startUdpServer() {
        try (DatagramSocket socket = new DatagramSocket(UDP_PORT)) {
            System.out.println("Servidor UDP rodando na porta " + UDP_PORT);
            byte[] buffer = new byte[4096];
            
            while (true) {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);
                
                String request = new String(packet.getData(), 0, packet.getLength());
                String response = storedDots.getOrDefault(request, "Erro: DOT não encontrado");
                
                byte[] responseData = response.getBytes();
                DatagramPacket responsePacket = new DatagramPacket(responseData, responseData.length, packet.getAddress(), packet.getPort());
                socket.send(responsePacket);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
