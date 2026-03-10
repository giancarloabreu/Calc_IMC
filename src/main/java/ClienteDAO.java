package com.crudcsv.dao;

import com.crudcsv.model.Cliente;
import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClienteDAO {
    private static final String CSV_FILE = "clientes.csv";
    private static final String CSV_HEADER = "ID;NOME;EMAIL;TELEFONE;DATA_CADASTRO";
    private int nextId = 1;

    public ClienteDAO() {
        inicializarArquivo();
        carregarProximoId();
    }

    private void inicializarArquivo() {
        try {
            File file = new File(CSV_FILE);
            if (!file.exists()) {
                Files.write(Paths.get(CSV_FILE), CSV_HEADER.getBytes());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void carregarProximoId() {
        List<Cliente> clientes = listarTodos();
        if (!clientes.isEmpty()) {
            nextId = clientes.stream()
                    .mapToInt(Cliente::getId)
                    .max()
                    .getAsInt() + 1;
        }
    }

    public boolean salvar(Cliente cliente) {
        try {
            List<Cliente> clientes = listarTodos();

            if (cliente.getId() == 0) {
                // Novo cliente
                cliente.setId(nextId++);
                clientes.add(cliente);
            } else {
                // Atualizar cliente existente
                clientes.removeIf(c -> c.getId() == cliente.getId());
                clientes.add(cliente);
            }

            salvarTodos(clientes);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Cliente> listarTodos() {
        List<Cliente> clientes = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(CSV_FILE))) {
            // Pular cabeçalho
            reader.readLine();

            String linha;
            while ((linha = reader.readLine()) != null) {
                if (!linha.trim().isEmpty()) {
                    Cliente cliente = Cliente.fromCSV(linha);
                    if (cliente != null) {
                        clientes.add(cliente);
                    }
                }
            }
        } catch (FileNotFoundException e) {
            // Arquivo não existe ainda, retornar lista vazia
        } catch (IOException e) {
            e.printStackTrace();
        }

        return clientes;
    }

    public Optional<Cliente> buscarPorId(int id) {
        return listarTodos().stream()
                .filter(c -> c.getId() == id)
                .findFirst();
    }

    public boolean excluir(int id) {
        List<Cliente> clientes = listarTodos();
        boolean removido = clientes.removeIf(c -> c.getId() == id);

        if (removido) {
            salvarTodos(clientes);
        }

        return removido;
    }

    private void salvarTodos(List<Cliente> clientes) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(CSV_FILE))) {
            writer.write(CSV_HEADER);
            writer.newLine();

            for (Cliente cliente : clientes) {
                writer.write(cliente.toCSV());
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}