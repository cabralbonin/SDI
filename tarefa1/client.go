package main

import (
	"bufio"
	"fmt"
	"net"
	"os"
	"os/exec"
	"log"
)

const (
	tcpServerAddress = "127.0.0.1:65432"
	udpServerAddress = "127.0.0.1:65433"
)

func sendTCPRequest(dotName string) {
	conn, err := net.Dial("tcp", tcpServerAddress)
	if err != nil {
		fmt.Println("Erro ao conectar ao servidor TCP:", err)
		return
	}
	defer conn.Close()

	fmt.Fprintf(conn, "%s\n", dotName)

	response, err := bufio.NewReader(conn).ReadString('\n')
	if err != nil {
		fmt.Println("Erro ao ler resposta do servidor:", err)
		return
	}

	saveDotFile(dotName, response)
}

func sendUDPRequest(dotName string) {
	conn, err := net.Dial("udp", udpServerAddress)
	if err != nil {
		fmt.Println("Erro ao conectar ao servidor UDP:", err)
		return
	}
	defer conn.Close()

	fmt.Fprintf(conn, "%s", dotName)

	buffer := make([]byte, 4096)
	n, err := conn.Read(buffer)
	if err != nil {
		fmt.Println("Erro ao ler resposta do servidor UDP:", err)
		return
	}

	saveDotFile(dotName, string(buffer[:n]))
}

func saveDotFile(filename, content string) {
	file, err := os.Create(filename + ".dot")
	if err != nil {
		fmt.Println("Erro ao salvar arquivo:", err)
		return
	}
	defer file.Close()

	file.WriteString(content)
	fmt.Println("DOT salvo como", filename+".dot")
}

func main() {
	dotName := "graph1"
	outputFile := "graph1.png"
	fmt.Println("Solicitando DOT via TCP...")
	sendTCPRequest(dotName)

	fmt.Println("Solicitando DOT via UDP...")
	sendUDPRequest(dotName)

	cmd := exec.Command("dot", "-Tpng", dotName+".dot", "-o", outputFile)
	err := cmd.Run()
	if err != nil {
		log.Fatalf("Erro ao gerar imagem do grafo: %v", err)
	}

	fmt.Println("Grafo renderizado como: ", outputFile)
}
