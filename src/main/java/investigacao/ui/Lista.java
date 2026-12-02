package investigacao.ui;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/** Lista vertical de itens selecionáveis. */
public class Lista<T> extends JPanel {
    private final List<ItemLista> itens = new ArrayList<>();

    public Lista() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);
    }

    public void definir(List<T> dados, Function<T, ItemLista> fabrica, Consumer<T> aoSelecionar) {
        removeAll();
        itens.clear();
        for (T dado : dados) {
            ItemLista item = fabrica.apply(dado);
            item.setAlignmentX(LEFT_ALIGNMENT);
            item.setInterativo(() -> {
                for (ItemLista i : itens) i.setSelecionado(i == item);
                aoSelecionar.accept(dado);
            });
            itens.add(item);
            add(item);
            add(Box.createVerticalStrut(8));
        }
        revalidate();
        repaint();
    }

    public void selecionar(int indice) {
        if (indice >= 0 && indice < itens.size()) itens.get(indice).clicar();
    }

    public int tamanho() { return itens.size(); }
}
