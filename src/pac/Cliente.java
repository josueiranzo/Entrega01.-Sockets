package pac;
import java.io.*;
import java.net.*;
import java.util.Scanner;

/**
 * Cliente de Chat con Sockets
 * Uso: java ClienteChat <host> <puerto> <palabraClave>
 * Ejemplo: java ClienteChat localhost 1234 bye
 */
public class Cliente {

    public static void main(String[] args) {
        // Comprobar argumentos
        if (args.length < 3) {
            System.out.println("Uso: java ClienteChat <host> <puerto> <palabraClave>");
            System.out.println("Ejemplo: java ClienteChat localhost 1234 bye");
            return;
        }

        String host = args[0];
        int puerto = Integer.parseInt(args[1]);
        String palabraClave = args[2];

        Socket socket = null;
        BufferedReader entrada = null;
        PrintWriter salida = null;
        Scanner teclado = null;

        try {
            // Conectar al servidor
            System.out.print("Conectando al servidor " + host + ":" + puerto + "...");
            socket = new Socket(host, puerto);
            System.out.println("OK");

            // Crear flujos de entrada/salida
            System.out.print("Configurando flujos de comunicación...");
            entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            salida = new PrintWriter(socket.getOutputStream(), true);
            teclado = new Scanner(System.in);
            System.out.println("OK");

            System.out.println("\n=== CHAT INICIADO === (escribe '" + palabraClave + "' para terminar)\n");

            // El cliente inicia la conversación
            boolean continuar = true;
            while (continuar) {
                // Leer mensaje del cliente (usuario)
                System.out.print("Tú (cliente): ");
                String mensajeEnviar = teclado.nextLine();

                // Enviar mensaje al servidor
                System.out.print("Enviando mensaje...");
                salida.println(mensajeEnviar);
                System.out.println("OK");

                // Comprobar si el cliente usa su palabra clave de cierre
                if (mensajeEnviar.equalsIgnoreCase(palabraClave)) {
                    System.out.println("[INFO] Has utilizado la palabra clave de cierre.");
                    continuar = false;
                    break;
                }

                // Recibir respuesta del servidor
                System.out.print("Esperando respuesta del servidor...");
                String mensajeRecibido = entrada.readLine();

                if (mensajeRecibido == null) {
                    System.out.println("OK");
                    System.out.println("[INFO] El servidor ha cerrado la conexión.");
                    continuar = false;
                    break;
                }

                System.out.println("OK");
                System.out.println("Servidor: " + mensajeRecibido);

                // Comprobar si el servidor envió su palabra clave de cierre
                if (mensajeRecibido.equalsIgnoreCase(palabraClave)) {
                    System.out.println("[INFO] El servidor ha utilizado la palabra clave de cierre.");
                    continuar = false;
                }
            }

        } catch (ConnectException e) {
            System.out.println("ERROR");
            System.err.println("[ERROR] No se puede conectar al servidor. ¿Está en marcha? " + e.getMessage());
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
                    System.out.print("Cerrando cliente...");
                    socket.close();
                    System.out.println("OK");
                }
            } catch (IOException e) {
                System.err.println("[ERROR] Al cerrar recursos: " + e.getMessage());
            }
            System.out.println("\n=== CLIENTE FINALIZADO ===");
        }
    }
}
