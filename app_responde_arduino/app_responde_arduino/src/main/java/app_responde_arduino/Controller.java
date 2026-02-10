package app_responde_arduino;

import java.util.ArrayList;

import javax.swing.JOptionPane;

public class Controller {

    private ArrayList<Model> itensLista;

    public Controller() {
        itensLista = new ArrayList<>();
    }

    public void criarCaminhos(String nome, String caminho) {

        Model itens = new Model(nome, caminho);
        itensLista.add(itens);

    }

    public void deletarCaminhos(int index) {
        if (index >= 0 && index < itensLista.size()) {
            itensLista.remove(index);
        } else {
            JOptionPane.showMessageDialog(null, "Índice inválido para exclusão.");
        }
    }

    public ArrayList<Model> getItensLista() {
        return itensLista;
    }
}
