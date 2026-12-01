package investigacao.ui;

import javax.swing.*;

/** Efeito de máquina de escrever (texto aparece aos poucos), como nas caixas de diálogo de jogos. */
public final class Digitacao {
    private Digitacao() { }

    public static Timer digitar(JLabel alvo, String texto, int largura, Runnable aoTerminar) {
        final int[] n = {0};
        Timer t = new Timer(14, null);
        t.addActionListener(e -> {
            n[0] = Math.min(texto.length(), n[0] + 2);
            alvo.setText(Visual.html(texto.substring(0, n[0]), largura));
            if (n[0] >= texto.length()) {
                t.stop();
                if (aoTerminar != null) aoTerminar.run();
            }
        });
        alvo.setText(Visual.html("", largura));
        t.start();
        return t;
    }
}
