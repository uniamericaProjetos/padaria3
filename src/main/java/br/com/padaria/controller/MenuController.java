/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.padaria.controller;

import br.com.padaria.dao.DashboardDAO;
import br.com.padaria.view.ConsultaClienteView;
import br.com.padaria.view.ConsultaProdutos;
import br.com.padaria.view.GraficoClientesView;
import br.com.padaria.view.GraficoProdutosView;
import br.com.padaria.view.MenuView;
import br.com.padaria.util.ErroBanco;
import br.com.padaria.util.Sessao;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author erick
 */
public class MenuController {
    private MenuView menuView;
    
    private Timer timerAvisos;
    private boolean carregando = false;
    
    public MenuController(){
        this.menuView = new MenuView();
        this.menuView.getBtnClientes().addActionListener(e -> viewClientes());
        this.menuView.getBtnProdutos().addActionListener(e -> viewProdutos());
        //graficos do dashboard (JFreeChart)
        this.menuView.getBtnPizzaProdutos().addActionListener(e -> viewPizzaProdutos());
        this.menuView.getBtnBarraClientes().addActionListener(e -> viewBarraClientes());
        //so admin ve o botao de logs
        this.menuView.getBtnLogs().setVisible(Sessao.isAdmin());
        this.menuView.getBtnLogs().addActionListener(e -> viewLogs());
        //so admin ve o botao de cadastro de usuarios
        this.menuView.getBtnUsuarios().setVisible(Sessao.isAdmin());
        this.menuView.getBtnUsuarios().addActionListener(e -> viewUsuarios());
    }
    
    public void menu(){
        this.menuView.setVisible(true);
    }
    
    public void viewClientes(){
        ConsultaClienteView viewCliente = new ConsultaClienteView();
        viewCliente.setVisible(true);
    }
    public void viewProdutos(){
        ConsultaProdutos viewProdutos = new ConsultaProdutos();
        viewProdutos.setVisible(true);
    }
    
    public void viewLogs(){
        //segunda checagem, nao confia so no botao escondido
        if(!Sessao.isAdmin()){
            JOptionPane.showMessageDialog(menuView, "Acesso permitido apenas para os administradores");
            return;
        }
        
        //TODO: abrir a tela de logs quando a AuditoriaView ficar pronta
        JOptionPane.showMessageDialog(menuView, "Tela de logs em desenvolvimento");
    }

    public void viewUsuarios(){
        //passa o menu como "pai": a tela abre centralizada em cima dele e fica modal
        UsuarioController usuarioController = new UsuarioController(menuView);
        //o iniciar() confere de novo se e admin antes de abrir
        usuarioController.iniciar();
    }
    
    public void iniciarAtualizacaoAutomaticaPizza(GraficoProdutosView view) {
        timerAvisos = new Timer(60_000, e -> {
            view.exibirGrafico(carregaDadosPizzaGrafico());
        });
        timerAvisos.start();
    }
    public void iniciarAtualizacaoAutomaticaBarra(GraficoClientesView view) {
        timerAvisos = new Timer(60_000, e -> {
            view.exibirGrafico(carregaDadosBarraGrafico());
        });
        timerAvisos.start();
    }
    
    public void pararAtualizacaoAutomatica() {
        if (timerAvisos != null && timerAvisos.isRunning()) {
            timerAvisos.stop();
        }
    }
    
    public Map<String, Double> carregaDadosPizzaGrafico(){
        Map<String, Double> dados = new HashMap<>();
        DashboardDAO dao = new DashboardDAO();
        try{
            dados = dao.produtosAgrupadosPorStatus();
        }
        catch(SQLException | RuntimeException e){
            ErroBanco.mostrar(menuView, "Nao foi possivel carregar o grafico de produtos.", e);
            e.printStackTrace();
        }
        return dados;
    }
    public Map<String, Double> carregaDadosBarraGrafico(){
        Map<String, Double> dados = new HashMap<>();
        DashboardDAO dao = new DashboardDAO();
        try{
            dados = dao.clientesAgrupadosPorCidade();
        }
        catch(SQLException | RuntimeException e){
            ErroBanco.mostrar(menuView, "Nao foi possivel carregar o grafico de clientes.", e);
        }
        return dados;
    }
    
    public void viewPizzaProdutos(){
        DashboardDAO dao = new DashboardDAO();
        
        if (carregando) {
            return;
        }
        carregando = true;    
        
        SwingWorker<Map<String, Double>, Void> worker = new SwingWorker<Map<String, Double>, Void>() {

            @Override
            protected Map<String, Double> doInBackground() throws Exception {
                return dao.produtosAgrupadosPorStatus();
            }

            @Override
            protected void done() {
                try {
                    Map<String, Double> dados = get();
                    GraficoProdutosView view = new GraficoProdutosView();
                    view.exibirGrafico(dados);
                    view.setVisible(true);
                    iniciarAtualizacaoAutomaticaPizza(view);
                    
                } catch (InterruptedException | ExecutionException e) {
                    Throwable erroReal = e.getCause() != null ? e.getCause() : e;
                    System.err.println("Erro ao atualizar avisos: " + erroReal.getMessage());
                    erroReal.printStackTrace();
                } finally {
                    carregando = false;
                }
            }
        };

        worker.execute();
    }
    
    public void viewBarraClientes(){
        DashboardDAO dao = new DashboardDAO();
        
        if (carregando) {
            return;
        }
        carregando = true;    
        
        SwingWorker<Map<String, Double>, Void> worker = new SwingWorker<Map<String, Double>, Void>() {

            @Override
            protected Map<String, Double> doInBackground() throws Exception {
                return dao.clientesAgrupadosPorCidade();
            }

            @Override
            protected void done() {
                try {
                    Map<String, Double> dados = get();
                    GraficoClientesView view = new GraficoClientesView();
                    view.exibirGrafico(dados);
                    view.setVisible(true);
                    
                    iniciarAtualizacaoAutomaticaBarra(view);
                    
                } catch (InterruptedException | ExecutionException e) {
                    Throwable erroReal = e.getCause() != null ? e.getCause() : e;
                    System.err.println("Erro ao atualizar avisos: " + erroReal.getMessage());
                    erroReal.printStackTrace();
                } finally {
                    carregando = false;
                }
            }
        };

        worker.execute();
    }
}

