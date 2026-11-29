package br.com.padaria.util;

import java.awt.Component;
import java.sql.SQLException;
import java.sql.SQLTimeoutException;
import javax.swing.JOptionPane;

/**
 *
 * @author igoor
 */
//traduz os erros do banco (SQLException) em mensagens que o usuario entende
public class ErroBanco {

    //codigos de erro do MySQL que tratamos de forma especifica
    private static final int ACESSO_NEGADO = 1045;       //usuario ou senha do banco errados
    private static final int BANCO_DESCONHECIDO = 1049;  //banco nao existe no servidor
    private static final int CAMPO_NULO = 1048;          //coluna NOT NULL recebeu null
    private static final int REGISTRO_DUPLICADO = 1062;  //valor repetido em coluna UNIQUE
    private static final int TEXTO_GRANDE = 1406;        //texto maior que o tamanho da coluna
    private static final int EM_USO = 1451;              //FK impede excluir/alterar o registro pai
    private static final int REFERENCIA_INVALIDA = 1452; //FK aponta para registro que nao existe

    private ErroBanco() {
        //classe utilitaria, so tem metodos estaticos
    }

    //mostra o erro numa caixa JOptionPane, ex: mostrar(this, "Nao foi possivel salvar o cliente.", ex)
    public static void mostrar(Component pai, String acao, Throwable erro) {
        //o detalhe tecnico vai para o console, ajuda quem estiver depurando
        erro.printStackTrace();
        JOptionPane.showMessageDialog(pai, mensagem(acao, erro), "Erro", JOptionPane.ERROR_MESSAGE);
    }

    //monta o texto: o que deu errado + o motivo em linguagem simples
    public static String mensagem(String acao, Throwable erro) {
        return acao + "\n\n" + motivo(erro);
    }

    private static String motivo(Throwable erro) {
        SQLException sql = encontrarSQLException(erro);

        //erro que nao veio do banco (bug no codigo, por exemplo)
        if (sql == null) {
            return "Ocorreu um erro inesperado. Tente novamente.";
        }

        if (ehFalhaDeConexao(sql)) {
            return "Não foi possível conectar ao banco de dados.\n"
                    + "Verifique sua conexão com a internet ou se o servidor está no ar.";
        }

        if (sql instanceof SQLTimeoutException) {
            return "O banco de dados demorou demais para responder. Tente novamente.";
        }

        switch (sql.getErrorCode()) {
            case REGISTRO_DUPLICADO:
                return "Já existe um registro com esses dados (ex.: CPF ou login repetido).";
            case EM_USO:
                return "Este registro está sendo usado em outro cadastro e não pode ser excluído.";
            case REFERENCIA_INVALIDA:
                return "Um dos dados selecionados não existe mais no banco. Atualize a tela e tente de novo.";
            case CAMPO_NULO:
                return "Um campo obrigatório ficou vazio.";
            case TEXTO_GRANDE:
                return "Algum campo tem mais caracteres do que o permitido.";
            default:
                return "Erro no banco de dados: " + sql.getMessage();
        }
    }

    //SQLState que comeca com 08 e o padrao JDBC para erro de conexao
    private static boolean ehFalhaDeConexao(SQLException sql) {
        String estado = sql.getSQLState();
        return (estado != null && estado.startsWith("08"))
                || sql.getErrorCode() == ACESSO_NEGADO
                || sql.getErrorCode() == BANCO_DESCONHECIDO;
    }

    //o DAO costuma embrulhar a SQLException numa RuntimeException, entao procura na cadeia de causas
    private static SQLException encontrarSQLException(Throwable erro) {
        Throwable atual = erro;
        while (atual != null) {
            if (atual instanceof SQLException) {
                return (SQLException) atual;
            }
            atual = atual.getCause();
        }
        return null;
    }
}
