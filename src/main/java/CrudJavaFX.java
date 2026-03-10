package com.crudcsv;

import com.crudcsv.dao.ClienteDAO;
import com.crudcsv.model.Cliente;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

public class CrudJavaFX extends Application {

    private TableView<Cliente> tableView;
    private ObservableList<Cliente> clientesObservable;
    private ClienteDAO clienteDAO;

    // Campos do formulário
    private TextField txtId;
    private TextField txtNome;
    private TextField txtEmail;
    private TextField txtTelefone;
    private DatePicker dateDataCadastro;
    private Button btnSalvar;
    private Button btnNovo;
    private Button btnExcluir;
    private Button btnCancelar;

    @Override
    public void start(Stage primaryStage) {
        clienteDAO = new ClienteDAO();
        clientesObservable = FXCollections.observableArrayList(clienteDAO.listarTodos());

        primaryStage.setTitle("Sistema CRUD - Cadastro de Clientes");

        BorderPane borderPane = new BorderPane();
        borderPane.setPadding(new Insets(10));

        // Topo - Título
        Label lblTitulo = new Label("Cadastro de Clientes");
        lblTitulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        borderPane.setTop(lblTitulo);
        BorderPane.setMargin(lblTitulo, new Insets(0, 0, 10, 0));

        // Centro - Tabela
        borderPane.setCenter(criarTabela());

        // Direita - Formulário
        borderPane.setRight(criarFormulario());

        Scene scene = new Scene(borderPane, 900, 500);
        primaryStage.setScene(scene);
        primaryStage.show();

        carregarTabela();
    }

    private VBox criarFormulario() {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));
        vbox.setPrefWidth(300);
        vbox.setStyle("-fx-border-color: #ccc; -fx-border-width: 1; -fx-padding: 10;");

        // Campos do formulário
        txtId = new TextField();
        txtId.setEditable(false);
        txtId.setPromptText("ID (gerado automaticamente)");

        txtNome = new TextField();
        txtNome.setPromptText("Nome completo");

        txtEmail = new TextField();
        txtEmail.setPromptText("Email");

        txtTelefone = new TextField();
        txtTelefone.setPromptText("Telefone");

        dateDataCadastro = new DatePicker(LocalDate.now());
        dateDataCadastro.setPromptText("Data de cadastro");

        // Botões
        btnSalvar = new Button("Salvar");
        btnSalvar.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        btnSalvar.setMaxWidth(Double.MAX_VALUE);

        btnNovo = new Button("Novo");
        btnNovo.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
        btnNovo.setMaxWidth(Double.MAX_VALUE);

        btnExcluir = new Button("Excluir");
        btnExcluir.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
        btnExcluir.setMaxWidth(Double.MAX_VALUE);

        btnCancelar = new Button("Cancelar");
        btnCancelar.setStyle("-fx-background-color: #9e9e9e; -fx-text-fill: white;");
        btnCancelar.setMaxWidth(Double.MAX_VALUE);

        // Adicionar campos ao VBox
        vbox.getChildren().addAll(
                new Label("ID:"), txtId,
                new Label("Nome:*"), txtNome,
                new Label("Email:*"), txtEmail,
                new Label("Telefone:"), txtTelefone,
                new Label("Data de Cadastro:"), dateDataCadastro,
                new Separator(),
                btnSalvar,
                btnNovo,
                btnExcluir,
                btnCancelar
        );

        // Eventos dos botões
        btnSalvar.setOnAction(e -> salvarCliente());
        btnNovo.setOnAction(e -> novoCliente());
        btnExcluir.setOnAction(e -> excluirCliente());
        btnCancelar.setOnAction(e -> limparFormulario());

        return vbox;
    }

    private TableView<Cliente> criarTabela() {
        tableView = new TableView<>();

        // Colunas
        TableColumn<Cliente, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(50);

        TableColumn<Cliente, String> colNome = new TableColumn<>("Nome");
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colNome.setPrefWidth(200);

        TableColumn<Cliente, String> colEmail = new TableColumn<>("Email");
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colEmail.setPrefWidth(150);

        TableColumn<Cliente, String> colTelefone = new TableColumn<>("Telefone");
        colTelefone.setCellValueFactory(new PropertyValueFactory<>("telefone"));
        colTelefone.setPrefWidth(100);

        TableColumn<Cliente, String> colData = new TableColumn<>("Data Cadastro");
        colData.setCellValueFactory(new PropertyValueFactory<>("dataCadastroFormatada"));
        colData.setPrefWidth(100);

        tableView.getColumns().addAll(colId, colNome, colEmail, colTelefone, colData);

        // Evento de clique na tabela
        tableView.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null) {
                        preencherFormulario(newSelection);
                    }
                }
        );

        return tableView;
    }

    private void carregarTabela() {
        clientesObservable.clear();
        clientesObservable.addAll(clienteDAO.listarTodos());
        tableView.setItems(clientesObservable);
    }

    private void preencherFormulario(Cliente cliente) {
        txtId.setText(String.valueOf(cliente.getId()));
        txtNome.setText(cliente.getNome());
        txtEmail.setText(cliente.getEmail());
        txtTelefone.setText(cliente.getTelefone());
        dateDataCadastro.setValue(cliente.getDataCadastro());
    }

    private void limparFormulario() {
        txtId.clear();
        txtNome.clear();
        txtEmail.clear();
        txtTelefone.clear();
        dateDataCadastro.setValue(LocalDate.now());
        tableView.getSelectionModel().clearSelection();
    }

    private void salvarCliente() {
        // Validar campos obrigatórios
        if (txtNome.getText().trim().isEmpty() || txtEmail.getText().trim().isEmpty()) {
            mostrarAlerta("Erro", "Nome e Email são campos obrigatórios!", Alert.AlertType.ERROR);
            return;
        }

        Cliente cliente;
        if (txtId.getText().isEmpty()) {
            cliente = new Cliente();
        } else {
            Optional<Cliente> opt = clienteDAO.buscarPorId(Integer.parseInt(txtId.getText()));
            cliente = opt.orElse(new Cliente());
        }

        cliente.setNome(txtNome.getText().trim());
        cliente.setEmail(txtEmail.getText().trim());
        cliente.setTelefone(txtTelefone.getText().trim());
        cliente.setDataCadastro(dateDataCadastro.getValue());

        if (clienteDAO.salvar(cliente)) {
            carregarTabela();
            limparFormulario();
            mostrarAlerta("Sucesso", "Cliente salvo com sucesso!", Alert.AlertType.INFORMATION);
        } else {
            mostrarAlerta("Erro", "Erro ao salvar cliente!", Alert.AlertType.ERROR);
        }
    }

    private void novoCliente() {
        limparFormulario();
    }

    private void excluirCliente() {
        if (txtId.getText().isEmpty()) {
            mostrarAlerta("Erro", "Selecione um cliente para excluir!", Alert.AlertType.WARNING);
            return;
        }

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Confirmar exclusão");
        confirmacao.setHeaderText("Excluir cliente");
        confirmacao.setContentText("Tem certeza que deseja excluir este cliente?");

        Optional<ButtonType> resultado = confirmacao.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            int id = Integer.parseInt(txtId.getText());
            if (clienteDAO.excluir(id)) {
                carregarTabela();
                limparFormulario();
                mostrarAlerta("Sucesso", "Cliente excluído com sucesso!", Alert.AlertType.INFORMATION);
            } else {
                mostrarAlerta("Erro", "Erro ao excluir cliente!", Alert.AlertType.ERROR);
            }
        }
    }

    private void mostrarAlerta(String titulo, String mensagem, Alert.AlertType tipo) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}