package br.com.padaria.dao;


import br.com.padaria.controller.LoginController;

/**
 *
 * @author igoor
 */
public class ProjetoMensal {

    public static void main(String[] args) {

        //o app comeca pelo login; o menu so abre depois de autenticar
        //(invokeLater e o jeito correto de abrir telas Swing)
        java.awt.EventQueue.invokeLater(() -> {
            LoginController loginController = new LoginController();
            loginController.iniciar();
        });
    }
}