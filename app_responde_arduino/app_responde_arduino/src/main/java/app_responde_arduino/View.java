package app_responde_arduino;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class View extends Application {

    private static Controller controllerCompartilhado;

    private Controller caminhos;
    private VBox listaAplicativos;
    private Stage primaryStage;

    public static void setControllerCompartilhado(Controller controller) {
        controllerCompartilhado = controller;
    }

    public Controller getController() {
        return caminhos;
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        this.primaryStage = primaryStage;
        if (controllerCompartilhado != null) {
            caminhos = controllerCompartilhado;
            System.out.println("View usando controller compartilhado!");
        } else {
            caminhos = new Controller();
            System.out.println("View criou novo controller");
        }

        primaryStage.setTitle("Gerenciador de Aplicativos");

        primaryStage.setOnCloseRequest(e -> {
            Platform.exit();
            System.exit(0);
        });

        listaAplicativos = new VBox();
        listaAplicativos.setPadding(new Insets(10));

        ScrollPane scrollPane = new ScrollPane(listaAplicativos);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(400);
        scrollPane.setStyle("-fx-background-color: #f0f0f0;");

        Button btnAdicionar = new Button("Adicionar Aplicativo");
        btnAdicionar.setPrefWidth(200);
        btnAdicionar.setOnAction(e -> abrirJanelaAdicionar());

        HBox hbBtnAdicionar = new HBox(btnAdicionar);
        hbBtnAdicionar.setAlignment(Pos.CENTER);
        hbBtnAdicionar.setPadding(new Insets(10));

        BorderPane root = new BorderPane();

        Label lblTitulo = new Label("Gerenciador de Aplicativos");
        lblTitulo.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        lblTitulo.setPadding(new Insets(15));
        lblTitulo.setAlignment(Pos.CENTER);
        lblTitulo.setMaxWidth(Double.MAX_VALUE);
        lblTitulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-background-color: #e0e0e0;");

        root.setTop(lblTitulo);
        root.setCenter(scrollPane);
        root.setBottom(hbBtnAdicionar);

        Scene scene = new Scene(root, 600, 500);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void abrirJanelaAdicionar() {
        Stage janelaAdcionar = new Stage();
        janelaAdcionar.setTitle("Adicionar Aplicativo");
        janelaAdcionar.initOwner(primaryStage);

        Label lblNome = new Label("Nome do Aplicativo:");
        TextField tfNome = new TextField();
        tfNome.setPrefWidth(300);

        Label lblCaminho = new Label("Caminho do Executável:");
        TextField tfCaminho = new TextField();
        tfCaminho.setPrefWidth(300);

        Button btnSalvar = new Button("Salvar");
        btnSalvar.setPrefWidth(150);
        btnSalvar.setOnAction(e -> {
            String nome = tfNome.getText().trim();
            String caminho = tfCaminho.getText().trim();

            if (nome.isEmpty() || caminho.isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Aviso");
                alert.setHeaderText("Campos obrigatórios não preenchidos");
                alert.setContentText("Por favor, preencha todos os campos.");
                alert.showAndWait();
                return;
            }

            caminhos.criarCaminhos(nome, caminho);
            System.out.println("App adicionado! Total: " + caminhos.getItensLista().size());
            atualizarListaAplicativos();
            janelaAdcionar.close();
        });

        VBox vbLayout = new VBox(15);
        vbLayout.setPadding(new Insets(20));
        vbLayout.setAlignment(Pos.CENTER);
        vbLayout.getChildren().addAll(lblNome, tfNome, lblCaminho, tfCaminho, btnSalvar);

        Scene scene = new Scene(vbLayout, 400, 250);
        janelaAdcionar.setScene(scene);
        janelaAdcionar.showAndWait();
    }

    private void atualizarListaAplicativos() {
        listaAplicativos.getChildren().clear();

        for (int i = 0; i < caminhos.getItensLista().size(); i++) {
            final int index = i;
            String[] executaveis = caminhos.getItensLista().get(i).listaDosItens();

            HBox hbItem = new HBox(10);
            hbItem.setPadding(new Insets(10));
            hbItem.setAlignment(Pos.CENTER_LEFT);
            hbItem.setStyle("-fx-background-color: white; -fx-border-color: #cccccc; -fx-border-width: 1;");

            Button btnDeletar = new Button("X");
            btnDeletar.setStyle("-fx-background-color: #ff4444; -fx-text-fill: white; -fx-font-weight: bold;");
            btnDeletar.setPrefSize(30, 30);
            btnDeletar.setOnAction(e -> {
                caminhos.deletarCaminhos(index);
                atualizarListaAplicativos();
            });

            Label lblNome = new Label(executaveis[0]);
            lblNome.setStyle("-fx-font-weight: bold;");
            lblNome.setPrefWidth(200);

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Label lblCaminho = new Label(executaveis[1]);
            lblCaminho.setStyle("-fx-text-fill: #666666;");

            hbItem.getChildren().addAll(btnDeletar, lblNome, spacer, lblCaminho);

            listaAplicativos.getChildren().add(hbItem);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }

}
