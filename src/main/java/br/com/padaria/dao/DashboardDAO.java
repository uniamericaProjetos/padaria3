/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.padaria.dao;

import br.com.padaria.model.Cliente;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author erick
 */
public class DashboardDAO {
    
    private Conexao conexao = new Conexao();
    
    public Map<String, Double> produtosAgrupadosPorStatus() throws SQLException {
        Map<String, Double> dados = new HashMap<>();
        conexao.conectar();
        
        String sql = "SELECT count(*) as qtde, status FROM `produto_pronto` group by status";
        
        try (PreparedStatement ps = conexao.getConnection().prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while(rs.next()){
                String status = rs.getString("status");
                double qtde = rs.getDouble("qtde");
                
                dados.put(status, qtde);
            }
        } finally {
            conexao.desconectar();
        }
        
        return dados;
    }
    
    public Map<String, Double> clientesAgrupadosPorCidade() throws SQLException{
        Map<String, Double> dados = new HashMap<>();
        conexao.conectar();
        
        String sql = "SELECT count(*) as total, cidade FROM clientes group by cidade";
        
        try(PreparedStatement ps = conexao.getConnection().prepareStatement(sql)){
            ResultSet rs = ps.executeQuery();
            
            while(rs.next()){
                String cidade = rs.getString("cidade");
                double total = rs.getDouble("total");
                
                dados.put(cidade, total);
            }
        }
        finally{
            conexao.desconectar();
        }
        
        return dados;
    }
}
