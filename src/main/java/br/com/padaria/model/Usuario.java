/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.padaria.model;

/**
 *
 * @author igoor
 */
public class Usuario {
    //atributos privados > encapsulamento
    private int idUsuario;
    private String login; 
    private String senhaHash;
    private String perfil;
    
    public Usuario(){
    } //construtor vazio, sera preenchido pelo dao
    
    //proprio usuario sabe se e admin
    //equal... compara o conteudo sem diferenciar uppe/lower
    public boolean isAdmin(){
        return "admin".equalsIgnoreCase(perfil);
    } //admin vem primeiro para nao dar NullPointerException se perfil for null
    
    // getters e setters

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public void setSenhaHash(String senhaHash) {
        this.senhaHash = senhaHash;
    }

    public String getPerfil() {
        return perfil;
    }

    public void setPerfil(String perfil) {
        this.perfil = perfil;
    }
}

