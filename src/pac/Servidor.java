package pac;
import java.io.*;
import java.net.*;
import java.util.Scanner;

/**
 * Servidor de Chat con Sockets
 * Uso: java ServidorChat <puerto> <palabraClave>
 * Ejemplo: java ServidorChat 1234 adios
 */
public class Servidor {

    public static void main(String[] args) {
        // Comprobar argumentos
        if (args.length < 2) {
            System.out.println("Uso: java ServidorChat <puerto> <palabraClave>");
            System.out.println("Ejemplo: java ServidorChat 1234 adios");
            return;
        }

        int puerto = Integer.parseInt(args[0]);
        String palabraClave = args[1];

        ServerSocket serverSocket = null;
        Socket socket = null;
        BufferedReader entrada = null;
        PrintWriter salida = null;
        Scanner teclado = null;

        try {
            // Crear el servidor
            System.out.print("Iniciando servidor en el puerto " + puerto + "...");
            serverSocket = new ServerSocket(puerto);
            System.out.println("OK");

            // Esperar conexión del cliente
            System.out.print("Esperando conexión del cliente...");
            socket = serverSocket.accept();
            System.out.println("OK - Cliente conectado desde: " + socket.getInetAddress());

            // Crear flujos de entrada/salida
            System.out.print("Configurando flujos de comunicación...");
            entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            salida = new PrintWriter(socket.getOutputStream(), true);
            teclado = new Scanner(System.in);
            System.out.println("OK");

            System.out.println("\n=== CHAT INICIADO === (escribe '" + palabraClave + "' para terminar)\n");

            // Bucle principal de chat
            boolean continuar = true;
            while (continuar) {
                // Recibir mensaje del cliente
                System.out.print("Esperando mensaje del cliente...");
                String mensajeRecibido = entrada.readLine();

                if (mensajeRecibido == null) {
                    System.out.println("OK");
                    System.out.println("[INFO] El cliente ha cerrado la conexión.");
                    continuar = false;
                    break;
                }

                System.out.println("OK");
                System.out.println("Cliente: " + mensajeRecibido);

                // Comprobar si el cliente envió su palabra clave de cierre
                if (mensajeRecibido.equalsIgnoreCase(palabraClave)) {
                    System.out.println("[INFO] El cliente ha utilizado la palabra clave de cierre.");
                    continuar = false;
                    break;
                }

                // Leer respuesta del servidor (usuario)
                System.out.print("Tú (servidor): ");
                String mensajeEnviar = teclado.nextLine();

                // Enviar respuesta al cliente
                System.out.print("Enviando mensaje...");
                salida.println(mensajeEnviar);
                System.out.println("OK");

                // Comprobar si el servidor usa su palabra clave de cierre
                if (mensajeEnviar.equalsIgnoreCase(palabraClave)) {
                    System.out.println("[INFO] Has utilizado la palabra clave de cierre.");
                    continuar = false;
                }
            }

        } catch (IOException e) {
            System.out.println("ERROR");
            System.err.println("[ERROR] Excepción de red: " + e.getMessage());
        } finally {
            // Cerrar todos los recursos
            try {
                if (teclado != null) {
                    System.out.print("Cerrando scanner...");
                    teclado.close();
                    System.out.println("OK");
                }
                if (entrada != null) {
                    System.out.print("Cerrando flujo de entrada...");
                    entrada.close();
                    System.out.println("OK");
                }
                if (salida != null) {
                    System.out.print("Cerrando flujo de salida...");
                    salida.close();
                    System.out.println("OK");
                }
                if (socket != null) {
                    System.out.print("Cerrando socket del cliente...");
                    socket.close();
                    System.out.println("OK");
                }
                if (serverSocket != null) {
                    System.out.print("Cerrando servidor...");
                    serverSocket.close();
                    System.out.println("OK");
                }
            } catch (IOException e) {
                System.err.println("[ERROR] Al cerrar recursos: " + e.getMessage());
            }
            System.out.println("\n=== SERVIDOR FINALIZADO ===");
        }
    }
}
