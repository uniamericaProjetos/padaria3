/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.padaria.dao;

/**
 *
 * @author igoor
 */

import br.com.padaria.model.Usuario;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UsuarioDao {
    
    private Conexao conexao = new Conexao();
    
    //busca pelo login, devolve null se nao existir
    public Usuario buscarPorLogin(String login){
        Usuario usuario = null; //comeca null e muda se o banco encontrar
        
        conexao.conectar();
        
        String sql = "SELECT id_usuario, login, senha_hash, perfil "
                + "FROM usuarios WHERE login = ?";

        try (PreparedStatement ps = conexao.getConnection().prepareStatement(sql)){
            ps.setString(1, login); //troca o ? pelo login digitado

            try(ResultSet rs = ps.executeQuery()) {
                //if pois vem no max 1 linha
                if(rs.next()){
                    usuario = montar(rs);
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Erro ao buscar usuário: " + ex.getMessage(), ex);
        } finally {
            conexao.desconectar();
        }

        return usuario;
    }
    
    //grava novo usuario no banco, a senha ja chega em hash e o dao nunca ve a senha plana
    public void inserir(Usuario usuario) throws SQLException{
        conexao.conectar();
        
        String sql = "INSERT INTO usuarios (login, senha_hash, perfil) VALUES (?,?,?)";
        
        try(PreparedStatement ps = conexao.getConnection().prepareStatement(sql)){
            ps.setString(1, usuario.getLogin());
            ps.setString(2, usuario.getSenhaHash());
            ps.setString(3, usuario.getPerfil());
            ps.executeUpdate();
        } finally {
        conexao.desconectar();
        }  
    }

    //converte a linha atual do result set em um obj usuario
    private Usuario montar(ResultSet rs) throws SQLException{
        Usuario u = new Usuario();
        u.setIdUsuario(rs.getInt("id_usuario"));
        u.setLogin(rs.getString("login"));
        u.setSenhaHash(rs.getString("senha_hash"));
        u.setPerfil(rs.getString("perfil"));
        return u;
    }
}
