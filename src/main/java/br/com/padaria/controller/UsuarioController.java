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
import br.com.padaria.view.UsuarioView;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.JOptionPane;
/**
 *
 * @author igoor
 */
public class UsuarioController {
    
    //constantes, valores fixos com nome
    private static final int ERRO_LOGIN_DUPLICADO = 1062; //codigo do mysql para valore repetido em UNIQUE
    private static final int SENHA_MINIMA = 6;//tamanho minimo de senha
    private static final int LOGIN_MAXIMO = 50;//tamanho maximo de usuario
    
    private UsuarioView view;
    private UsuarioDao usuarioDao;
    
    //recebe a tela pai (menu) para o JDialog abrir em cima dela
    public UsuarioController(java.awt.Frame telaPai){
        this.view = new UsuarioView(telaPai, true);//true = mmodal, trava o menu quando aberta
        
        this.usuarioDao = new UsuarioDao();
        
        view.getBtnSalvar().addActionListener(e -> salvar());
        view.getBtnLimpar().addActionListener(e -> limparCampos());
        view.getBtnVoltar().addActionListener(e -> view.dispose());
        
        //enter aciona o salvar
        view.getRootPane().setDefaultButton(view.getBtnSalvar());
        
    }
    
    public void iniciar(){
        //autorizacao, mesmo que alguem chame o metodo, so o admin entra
        if(!Sessao.isAdmin()){
            JOptionPane.showMessageDialog(null, "Acesso permitido apenas para administradores");
            return;
        }
        view.setVisible(true);
    }
    
    private void salvar(){
        //le os campos
        String login = view.getTxtLogin().getText().trim();
        char[] senha = view.getTxtSenha().getPassword();
        char[] confirmacao = view.getTxtConfirmarSenha().getPassword();
        String perfil = (String) view.getCmbPerfil().getSelectedItem();
        
        try{
            //validacoes
            if(login.isEmpty()){
                avisar("Informe o login");
                return;
        }
            if (login.length() > LOGIN_MAXIMO){
                avisar("O login pode ter no máximo " + LOGIN_MAXIMO + " caracteres");
                return;
            }
            if(senha.length < SENHA_MINIMA){
                avisar("A senha deve ter pelo menos " + SENHA_MINIMA + " caracteres");
                return;
            }
            
            //arrays.equals compara o conteudo dos dois char
            if(!Arrays.equals(senha, confirmacao)){
                avisar("A senha e a confirmação não conferem");
                view.getTxtConfirmarSenha().setText("");
                view.getTxtConfirmarSenha().requestFocus();
                return;
            }
            //monta o objeto a senha vira hash antes de sair do controller
            Usuario usuario = new Usuario();
            usuario.setLogin(login);
            usuario.setSenhaHash(HashUtil.sha256(new String(senha)));
            usuario.setPerfil(perfil);
            
            //grava
            usuarioDao.inserir(usuario);
            JOptionPane.showMessageDialog(view, "Usuario \"" + login + "\" cadastrado com sucesso");
            limparCampos();
    } catch(SQLException ex){
        if(ex.getErrorCode() == ERRO_LOGIN_DUPLICADO){
            avisar("Já existe um usuário com o login \"" + login + "\". Escolha outro.");
            
            view.getTxtLogin().requestFocus();
        } else {
            ErroBanco.mostrar(view, "Nao foi possivel salvar o usuario.", ex);
        }
    } catch (RuntimeException ex){
        //falha de conexao
        ErroBanco.mostrar(view, "Nao foi possivel salvar o usuario.", ex);
        } finally {
            // roda sempre, apaga a senha da memoria
            Arrays.fill(senha, '\0');
            Arrays.fill(confirmacao, '\0');
    }
    }
    
    private void limparCampos(){
        view.getTxtLogin().setText("");
        view.getTxtSenha().setText("");
        view.getTxtConfirmarSenha().setText("");
        view.getCmbPerfil().setSelectedIndex(0); // volta para operador
        view.getTxtLogin().requestFocus();
    }
    
    //atalhos para nao repettir o JOptionPane
    private void avisar(String mensagem){
        JOptionPane.showMessageDialog(view, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE);
    }
    
    private void erro (String mensagem){
        JOptionPane.showMessageDialog(view, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
}
}  

