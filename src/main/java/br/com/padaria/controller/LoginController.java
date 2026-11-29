/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.padaria.controller;

import br.com.padaria.dao.UsuarioDao;
import br.com.padaria.model.Usuario;
import br.com.padaria.util.ErroBanco;
import br.com.padaria.util.HashUtil;
import br.com.padaria.util.Sessao;
import br.com.padaria.view.LoginView;
import java.util.Arrays;
import javax.swing.JOptionPane;

/**
 *
 * @author igoor
 */
//liga a view as regras de login e banco
public class LoginController {
    private LoginView view;
    private UsuarioDao usuarioDao;
    
    public LoginController(){
        this.view = new LoginView();
        this.usuarioDao = new UsuarioDao();
        //controller decide o que cada botao faz
        view.getBtnEntrar().addActionListener(e -> autenticar());
        view.getBtnSair().addActionListener(e -> System.exit(0));

        //enter aciona o botao entrar
        view.getRootPane().setDefaultButton(view.getBtnEntrar());
    }
    
    //mostra a tela de login
    public void iniciar(){
        view.setVisible(true);
    }
    
    private void autenticar(){
        //le oq ue foi digitado
        String login = view.getTxtUsuario().getText().trim();
        char[] senhaDigitada = view.getTxtSenha().getPassword();
        
        //validacao simples, campos obrigatiorios
        if (login.isEmpty() || senhaDigitada.length == 0){
            JOptionPane.showMessageDialog(view, "Informe usuario e senha");
            return;
        }
        
        //gera o hash do que foi digitado e apaga a senha da memoria
        String hashDigitado = HashUtil.sha256(new String(senhaDigitada));
        Arrays.fill(senhaDigitada, '\0'); //sobrescreve o char com 0
        
        try {
            //busca o usuario no banco
            Usuario usuario = usuarioDao.buscarPorLogin(login);
            
            //nao existe ou hash diferente
            if (usuario == null || !hashDigitado.equals(usuario.getSenhaHash())){
                JOptionPane.showMessageDialog(view, "Usuario ou senha invalidos",
                        "Login", JOptionPane.ERROR_MESSAGE);
                view.getTxtSenha().setText("");
                view.getTxtSenha().requestFocus();
                return;
            }
            
            //login certo, guarda quem entrou
            Sessao.setUsuario(usuario);
            view.dispose();
            new MenuController().menu();
        } catch (RuntimeException ex){
            ErroBanco.mostrar(view, "Nao foi possivel fazer o login.", ex);
        }
    }
}
