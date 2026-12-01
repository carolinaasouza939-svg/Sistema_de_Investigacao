# Sistema de Investigação Criminal (POO · Java · Swing)

Jogo de investigação: examine cenários, interrogue suspeitos, reúna as provas e acuse o culpado.
Abra a pasta no IntelliJ (projeto Maven) e execute `investigacao.Main` (Java 17+).

## Como jogar
1. **Casos prontos** (Fácil → Médio → Difícil). Cada caso só abre depois de resolver o anterior.
2. **Cenários**: clique para vasculhar (−1 ação). Alguns começam trancados e só abrem com a pista certa.
3. **Interrogatório**: faça perguntas (−1 ação) e **apresente evidências** aos suspeitos para provocar contradições.
4. **Caderno**: veja as evidências e peça o laudo (de graça). **Diário**: depoimentos e contradições.
   **Quadro**: mural de evidências com fios ligando locais, provas e suspeitos (clique numa prova para abri-la no Caderno).
5. **Provas decisivas**: quando todas forem reunidas, o botão **ACUSAR** é liberado. As demais evidências são pistas falsas.
6. **Acusação**: escolha culpado, motivo, método e as provas que sustentam. O veredito diz só *quantos* pontos estão certos.
7. Você tem **3 de credibilidade**: cada acusação errada custa um coração; sem credibilidade o caso é arquivado.
8. **Estrelas** (máx. 3): resolver (1) + dentro do número de ações "par" (1) + nenhuma acusação errada (1). As patentes sobem com as estrelas.
9. **Dica** custa 1 ação. Reler respostas e analisar evidências não gasta ação.

## Estrutura
- `model/` – Pessoa, Investigador, Suspeito, Evidencia*, Depoimento, CasoCriminal, Relatorio,
  Cenario, Pergunta, Reacao, Solucao, Partida, Veredito, Resultado, Patente e enums
- `service/` – InvestigacaoService (casos, progresso, desbloqueio), JogoService (regras do jogo),
  CatalogoCasos (os 3 casos prontos), ArquivoService (salvar/carregar)
- `ui/` – telas Swing (tema escuro): Início, Casos, JogoPanel (mesa de investigação), Ranking, Relatório,
  diálogos de Briefing, Acusação e Veredito
- `src/test/` – testes JUnit 5 das regras de negócio e do jogo

O progresso é salvo em `data/jogo.dat` (ao sair e após cada ação importante).
O **Modo livre** (menu) mantém o cadastro manual de casos, suspeitos, evidências e depoimentos.

## Visual (tudo em Java2D, sem imagens nem outras linguagens)
- `Distintivo` – brasão da Polícia Investigativa (escudo metálico, louros, lupa com estrela, fita) com brilho animado.
- `Tema` – paleta azul-petróleo + dourado, fontes serifadas nos títulos; vermelho só para perigo/contradição.
- `Capa` – cenas noturnas com chuva, chão molhado e fita de isolamento (museu, banco, parque).
- `QuadroPanel` – quadro de evidências (fio dourado = local, azul = reação, vermelho = contradição).
- `MenuLateral`, `CardPanel`, `BotaoJogo` (estilos PRINCIPAL/SECUNDARIO/PERIGO), `AbaBotao`, `Avatar` redesenhados.

## Ideias para evoluir
1. Novos casos: basta criar um método em `CatalogoCasos` e incluí-lo em `CODIGOS`.
2. Trocar as capas desenhadas por fotos (ver `Capa.java`).
3. Gerar relatório em PDF.
4. Salvar em CSV em vez de serialização.
