/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.padaria.util;
import br.com.padaria.model.Usuario;
/**
 *
 * @author igoor
 */
public class Sessao {
    
    //static -> pertence a classe e nao a um objeto, mesmo valor no app inteiro
    private static Usuario usuarioLogado;
    
    //construtor privado
    private Sessao(){
    }
    
    //chamado pelo loginController quando login da certo
    public static void setUsuario(Usuario usuario){
        usuarioLogado = usuario;
    }
    
    public static Usuario getUsuario(){
        return usuarioLogado;
    }
    
    //atalho para as telas, "quem esta logado e admin?"
    //se for null nem chama IsAdmin()
    public static boolean isAdmin(){
        return usuarioLogado != null && usuarioLogado.isAdmin();
    }
    
    //futuro botao logout
    public static void encerrar(){
        usuarioLogado = null;
    }
}
