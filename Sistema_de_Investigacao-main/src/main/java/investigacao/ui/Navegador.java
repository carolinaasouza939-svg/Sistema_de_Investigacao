package investigacao.ui;

import investigacao.model.CasoCriminal;

/** Contrato usado pelas telas para navegar sem depender da janela principal. */
public interface Navegador {
    void mostrar(String tela);
    void abrirCaso(CasoCriminal caso);
    CasoCriminal getCasoAtual();
    void setCasoAtual(CasoCriminal caso);
    void novoCaso();
    /** Grava o progresso em arquivo. */
    void salvar();
}
