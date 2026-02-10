package app_responde_arduino;

public class Main {
    public static void main(String[] args) {

        Controller controller = new Controller();
        System.out.println("Controller criado!");

        View.setControllerCompartilhado(controller);

        new Thread(() -> {
            javafx.application.Application.launch(View.class, args);
        }).start();

        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        ControllerArduino controllerArduino = new ControllerArduino(controller.getItensLista());
        Thread threadArduino = new Thread(() -> controllerArduino.iniciarLeitura());
        threadArduino.start();

        System.out.println("Arduino iniciado! Lista compartilhada com View.");
    }
}