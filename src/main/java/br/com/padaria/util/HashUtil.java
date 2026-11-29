/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.padaria.util;

/**
 *
 * @author igoor
 */

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public class HashUtil {
    
    //construtor private > impede new HashUtil()
    private HashUtil(){
    }
    
    //recebe a senha plana e devolve o hash SHA-256 em hexadecimal (64 caracteres)
    public static String sha256(String texto){
        try{
            //pede pro java o algoritmo SHA-256
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            
            //converte em bytes e calcula o hash
            byte[] hashBytes = md.digest(texto.getBytes(StandardCharsets.UTF_8));
            
            //converte os bytes em 64 caracteres hexadecimais minusculos
            return HexFormat.of().formatHex(hashBytes);
            
        } catch (NoSuchAlgorithmException e){
            //ex verificada o compilador obriga a tratar
            throw new RuntimeException("Algoritmo SHA-256 não disponível", e);
        }
    }   
}


