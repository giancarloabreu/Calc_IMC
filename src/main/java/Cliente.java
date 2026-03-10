package com.crudcsv.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Cliente {
    private int id;
    private String nome;
    private String email;
    private String telefone;
    private LocalDate dataCadastro;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public Cliente() {
        this.dataCadastro = LocalDate.now();
    }

    public Cliente(int id, String nome, String email, String telefone, LocalDate dataCadastro) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.telefone = telefone;
        this.dataCadastro = dataCadastro;
    }

    // Getters e Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public LocalDate getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(LocalDate dataCadastro) {
        this.dataCadastro = dataCadastro;
    }

    public String getDataCadastroFormatada() {
        return dataCadastro.format(DATE_FORMATTER);
    }

    // Converter para CSV
    public String toCSV() {
        return String.format("%d;%s;%s;%s;%s",
                id, nome, email, telefone, getDataCadastroFormatada());
    }

    // Criar objeto a partir de CSV
    public static Cliente fromCSV(String linha) {
        String[] campos = linha.split(";");
        if (campos.length >= 5) {
            Cliente cliente = new Cliente();
            cliente.setId(Integer.parseInt(campos[0]));
            cliente.setNome(campos[1]);
            cliente.setEmail(campos[2]);
            cliente.setTelefone(campos[3]);
            cliente.setDataCadastro(LocalDate.parse(campos[4], DATE_FORMATTER));
            return cliente;
        }
        return null;
    }

    @Override
    public String toString() {
        return String.format("ID: %d | Nome: %s | Email: %s | Telefone: %s | Data: %s",
                id, nome, email, telefone, getDataCadastroFormatada());
    }
}