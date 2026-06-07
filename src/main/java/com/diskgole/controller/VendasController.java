package com.diskgole.controller;

import com.diskgole.dao.ClienteDAO;
import com.diskgole.dao.PedidoDAO;
import com.diskgole.dao.ProdutoDAO;
import com.diskgole.exception.ValidacaoException;
import com.diskgole.model.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;

public class VendasController {

    @FXML private ComboBox<Cliente>  cbCliente;
    @FXML private ComboBox<Produto>  cbProduto;
    @FXML private TextField          txtQuantidade;
    @FXML private RadioButton        rbDinheiro, rbCartao, rbPix;
    @FXML private ToggleGroup        tgPagamento;
    @FXML private ListView<String>   listaCarrinho;
    @FXML private Label              lblTotal, lblMsg;

    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final ProdutoDAO produtoDAO = new ProdutoDAO();
    private final PedidoDAO  pedidoDAO  = new PedidoDAO();

    private final Pedido pedidoAtual = new Pedido();
    private final ObservableList<String> itensDisplay = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        listaCarrinho.setItems(itensDisplay);
        configurarComboBoxes();
        carregarDados();
    }

    private void configurarComboBoxes() {
        cbCliente.setConverter(new StringConverter<>() {
            public String toString(Cliente c) { return c == null ? "" : c.getNomeRazao(); }
            public Cliente fromString(String s) { return null; }
        });
        cbProduto.setConverter(new StringConverter<>() {
            public String toString(Produto p) { return p == null ? "" : p.getNome() + " — R$ " + String.format("%.2f", p.getPrecoVenda()); }
            public Produto fromString(String s) { return null; }
        });
    }

    private void carregarDados() {
        try {
            cbCliente.setItems(FXCollections.observableArrayList(clienteDAO.listar()));
            cbProduto.setItems(FXCollections.observableArrayList(produtoDAO.listar()));
        } catch (Exception e) { erro("Erro ao carregar: " + e.getMessage()); }
    }

    @FXML
    private void adicionarItem() {
        try {
            if (cbCliente.getValue() == null) throw new ValidacaoException("Selecione um cliente.");
            if (cbProduto.getValue() == null) throw new ValidacaoException("Selecione um produto.");

            int qtd = Integer.parseInt(txtQuantidade.getText().trim());
            if (qtd <= 0) throw new ValidacaoException("Quantidade deve ser maior que zero.");

            Produto p = cbProduto.getValue();
            if (qtd > p.getQuantidade()) throw new ValidacaoException("Estoque insuficiente. Disponível: " + p.getQuantidade());

            pedidoAtual.setCliente(cbCliente.getValue());

            // Verifica se já existe o mesmo produto no carrinho
            for (ItemPedido item : pedidoAtual.getItens()) {
                if (item.getProduto().getId() == p.getId()) {
                    item.setQuantidade(item.getQuantidade() + qtd);
                    atualizarDisplay();
                    lblMsg.setText("");
                    return;
                }
            }

            ItemPedido item = new ItemPedido(p, qtd);
            pedidoAtual.adicionarItem(item);
            atualizarDisplay();
            lblMsg.setText("");
            txtQuantidade.setText("1");
        } catch (NumberFormatException e) {
            erro("Informe uma quantidade válida.");
        } catch (ValidacaoException ve) {
            erro(ve.getMessage());
        }
    }

    @FXML
    private void removerItem() {
        int idx = listaCarrinho.getSelectionModel().getSelectedIndex();
        if (idx < 0) { erro("Selecione um item para remover."); return; }
        pedidoAtual.removerItem(pedidoAtual.getItens().get(idx));
        atualizarDisplay();
    }

    private void atualizarDisplay() {
        itensDisplay.clear();
        for (ItemPedido item : pedidoAtual.getItens()) {
            itensDisplay.add(String.format("%s  x%d  = R$ %.2f",
                item.getProduto().getNome(), item.getQuantidade(), item.getSubtotal()));
        }
        lblTotal.setText(String.format("R$ %,.2f", pedidoAtual.getValorTotal()));
    }

    @FXML
    private void finalizarVenda() {
        try {
            if (pedidoAtual.getCliente() == null) throw new ValidacaoException("Selecione um cliente.");
            if (pedidoAtual.getItens().isEmpty()) throw new ValidacaoException("Adicione ao menos um produto.");

            Toggle sel = tgPagamento.getSelectedToggle();
            String pagamento = "DINHEIRO";
            if (sel == rbCartao) pagamento = "CARTAO_CREDITO";
            else if (sel == rbPix) pagamento = "PIX";
            pedidoAtual.setFormaPagamento(pagamento);

            pedidoDAO.inserir(pedidoAtual);

            Alert ok = new Alert(Alert.AlertType.INFORMATION,
                    "Venda finalizada!\nTotal: R$ " + String.format("%,.2f", pedidoAtual.getValorTotal()),
                    ButtonType.OK);
            ok.setTitle("Venda Concluída");
            ok.showAndWait();

            // Limpar pedido
            pedidoAtual.getItens().clear();
            pedidoAtual.setCliente(null);
            pedidoAtual.setValorTotal(0);
            cbCliente.getSelectionModel().clearSelection();
            cbProduto.getSelectionModel().clearSelection();
            txtQuantidade.setText("1");
            itensDisplay.clear();
            lblTotal.setText("R$ 0,00");
            lblMsg.setText("");
            carregarDados(); // recarrega estoque atualizado
        } catch (ValidacaoException ve) {
            erro(ve.getMessage());
        } catch (Exception e) {
            erro("Erro ao finalizar: " + e.getMessage());
        }
    }

    private void erro(String m) { lblMsg.setStyle("-fx-text-fill: #ff6b6b; -fx-font-size: 12px;"); lblMsg.setText(m); }
}
