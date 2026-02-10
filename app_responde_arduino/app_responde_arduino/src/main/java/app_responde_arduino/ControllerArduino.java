package app_responde_arduino;

// package beta;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;

import com.fazecast.jSerialComm.SerialPort;

public class ControllerArduino {

    private SerialPort arduino;
    private PrintWriter output;

    private ArrayList<Model> itensLista;
    private int indiceAtual = -1;

    public ControllerArduino(ArrayList<Model> itensLista) {
        this.itensLista = itensLista;
    }

    private boolean conectar() {

        for (SerialPort port : SerialPort.getCommPorts()) {
            String nomePort = port.getDescriptivePortName();
            if (nomePort.contains("Arduino") || nomePort.contains("USB-SERIAL") || nomePort.contains("CH340")) {
                arduino = port;
                System.out.println("Porta encontrada: " + port.getSystemPortName());
                break;
            }
        }

        if (arduino == null) {
            System.out.println("Arduino não encontrado!");
            return false;
        }

        arduino.setComPortParameters(9600, 8, 1, 0);
        arduino.setComPortTimeouts(SerialPort.TIMEOUT_READ_SEMI_BLOCKING, 0, 0);

        if (arduino.openPort()) {
            System.out.println("Porta aberta com sucesso!");
            output = new PrintWriter(arduino.getOutputStream());

            // Aguarda Arduino reiniciar
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            return true;
        }

        System.out.println("Falha ao abrir a porta!");
        return false;
    }

    private void enviarMensagem(String mensagem) {
        if (output != null) {
            output.println(mensagem);
            output.flush();
            System.out.println("Enviado: " + mensagem);
        }
    }

    public void iniciarLeitura() {
        if (!conectar())
            return;

        try (Scanner scanner = new Scanner(arduino.getInputStream())) {
            boolean appAberto = false;
            System.out.println("Aguardando comandos do Arduino...\n");

            while (scanner.hasNextLine()) {
                String comando = scanner.nextLine().trim();

                if (comando.isEmpty())
                    continue;

                System.out.println("Comando: " + comando);

                // Navegação (apenas se app não estiver aberto)
                if (!appAberto) {
                    if (comando.equals("1")) {
                        navegarLista(true); // anterior
                    } else if (comando.equals("2")) {
                        navegarLista(false); // próximo
                    } else if (comando.equals("3")) {
                        appAberto = executarApp();
                    }
                } else if (comando.equals("3")) {
                    // Fecha app
                    appAberto = false;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            fecharConexao();
        }
    }

    private void navegarLista(boolean item) {
        System.out.println("DEBUG: Tamanho da lista: " + itensLista.size());

        if (itensLista.isEmpty()) {
            System.out.println("DEBUG: Lista vazia!");
            return;
        }

        if (item) {
            indiceAtual = (indiceAtual - 1 + itensLista.size()) % itensLista.size();
        } else {
            indiceAtual = (indiceAtual + 1) % itensLista.size();
        }

        Model appSelecionado = itensLista.get(indiceAtual);
        enviarMensagem(appSelecionado.getNome());
    }

    private boolean executarApp() {
        if (indiceAtual < 0 || indiceAtual >= itensLista.size()) {
            return false;
        }

        Model appSelecionado = itensLista.get(indiceAtual);
        String caminho = appSelecionado.getCaminho();

        new Thread(() -> {
            try {
                new ProcessBuilder(caminho).start();
                System.out.println("Executando: " + caminho);
            } catch (Exception e) {
                System.err.println("Erro ao executar: " + e.getMessage());
            }
        }).start();

        return true;
    }

    private void fecharConexao() {
        if (arduino != null && arduino.isOpen()) {
            arduino.closePort();
            System.out.println("Conexão encerrada.");
        }
    }

}
