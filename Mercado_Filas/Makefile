JAVA=/usr/bin/java
JAVAC=/usr/bin/javac

# JARs de dependência
LIBS=lib/amqp-client-4.0.2.jar:lib/slf4j-api-1.7.21.jar:lib/slf4j-simple-1.7.22.jar
CP=.:$(LIBS)

# Alvo padrão
all: compile

compile:
	$(JAVAC) -cp $(CP) *.java

run-fornecedor:
	$(JAVA) -cp $(CP) Fornecedor

run-servidor:
	$(JAVA) -cp $(CP) ServerServidor

run-recv:
	$(JAVA) -cp $(CP) Recv

run-caixa:
	$(JAVA) -cp $(CP) Caixa

# Executa tudo em terminais separados (usando gnome-terminal)
start: compile
	gnome-terminal -- bash -c "$(JAVA) -cp $(CP) Fornecedor; exec bash"
	sleep 2
	gnome-terminal -- bash -c "$(JAVA) -cp $(CP) ServerServidor; exec bash"
	sleep 2
	gnome-terminal -- bash -c "$(JAVA) -cp $(CP) Recv; exec bash"
	sleep 2
	gnome-terminal -- bash -c "$(JAVA) -cp $(CP) Caixa; exec bash"

clean:
	rm -f *.class
