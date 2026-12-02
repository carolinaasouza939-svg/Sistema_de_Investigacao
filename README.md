# Sistema de Investigação Criminal

Jogo de investigação em **Java puro (Swing/Java2D)**, feito com Programação Orientada a Objetos.
Você é o detetive: examine cenários, interrogue suspeitos, reúna as provas e acuse o culpado.

> Sem frameworks e sem outras linguagens. A interface é toda desenhada em código;
> as únicas imagens externas são os retratos dos personagens em `src/main/resources/avatares/`.

## Destaques
- **3 casos prontos** (Fácil, Médio e Difícil): *O Desaparecimento*, *O Mistério do Museu* e *O Roubo no Banco*.
- **Brasão da Polícia Investigativa** desenhado em Java2D, com brilho animado.
- **Foto de perícia para cada prova** (24 desenhos próprios), exibida no Caderno e numa janela de *Prova encontrada*.
- **Quadro de evidências**: mural com fios ligando locais, provas e suspeitos.
- **Retratos dos personagens** nas listas, no quadro e no detalhe do suspeito.
- Cenas noturnas com chuva, patentes, estrelas, ranking e salvamento automático.

## Como obter o projeto
Você precisa ter o projeto no seu computador. Escolha uma das opções:

**Opção 1: baixar o ZIP**
1. Abra o repositório no GitHub: https://github.com/carolinaasouza939-svg/Sistema_de_Investigacao
2. Clique no botão verde **Code** e depois em **Download ZIP**.
3. Extraia o arquivo (clique com o botão direito em **Extrair tudo**). Isso cria uma pasta, por exemplo `Sistema_de_Investigacao-main`.
4. Importante: entre na pasta extraída até ver o arquivo `pom.xml` e a pasta `src`. É nela que os comandos abaixo devem ser executados.

**Opção 2: clonar com o Git**
```bash
git clone https://github.com/carolinaasouza939-svg/Sistema_de_Investigacao.git
cd Sistema_de_Investigacao
```

**Antes de rodar, confira se o Java está instalado:**
```bash
java -version
javac -version
```
Os dois precisam mostrar a versão **17 ou superior**. Se não mostrarem, instale um JDK 17+ (por exemplo, o Temurin, em https://adoptium.net).

## Como executar
Requisitos: **JDK 17 ou superior** e Maven (o IntelliJ já traz o Maven embutido).
Se você não tem o Maven, use a opção **Sem Maven**, mais abaixo.

**Resumo dos passos:** baixe ou clone o projeto, abra o terminal dentro da pasta dele
(a que tem o `pom.xml`), compile, copie as imagens e execute a classe `investigacao.Main`.

**Pelo IntelliJ**
1. `File > Open` e escolha a pasta do projeto (ele é reconhecido como projeto Maven).
2. Execute a classe `investigacao.Main`.

**Pelo terminal**
```bash
mvn compile
java -cp target/classes investigacao.Main
```

**Sem Maven (só com o JDK)**

Se o comando `mvn` não for reconhecido, dá para compilar e rodar só com o JDK.
Abra o terminal **na pasta do projeto** (a que contém o `pom.xml`).
No Windows, uma forma fácil é abrir a pasta no Explorador de Arquivos, clicar na barra de endereço,
digitar `cmd` e apertar Enter. O terminal abre já dentro da pasta certa.

No **CMD** (Prompt de Comando do Windows):
```bat
mkdir out
dir /s /b src\main\java\*.java > fontes.txt
javac -encoding UTF-8 -d out @fontes.txt
xcopy src\main\resources out /E /I /Y
java -cp out investigacao.Main
```

No **PowerShell**:
```powershell
mkdir out -Force
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java src/main/java).FullName
Copy-Item -Recurse -Force src/main/resources/* out
java -cp out investigacao.Main
```

No Linux ou macOS:
```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src/main/java -name "*.java")
cp -r src/main/resources/* out/
java -cp out investigacao.Main
```

> O `xcopy`/`Copy-Item`/`cp` copia as fotos dos personagens para `out`. Sem esse passo o jogo abre,
> mas mostra silhuetas no lugar dos retratos.

**Problemas comuns**
| Mensagem | Causa e solução |
|---|---|
| `mvn não é reconhecido` | O Maven não está instalado. Use a opção "Sem Maven" acima ou rode pelo IntelliJ. |
| `javac não é reconhecido` | O JDK não está no PATH. Instale o JDK 17+ e confira com `javac -version`. |
| `error: invalid flag: (Get-ChildItem` | Você está no CMD usando o comando do PowerShell. Use os comandos da seção **CMD**. |
| `A subdirectory or file out already exists` | A pasta `out` já existe. Pode ignorar e seguir com os próximos comandos. |
| Retratos aparecem como silhuetas | Faltou copiar `src/main/resources` para `out`. |

**Testes (JUnit 5)**
```bash
mvn test
```

## Como jogar
1. Os casos abrem em sequência: só se desbloqueia o próximo ao resolver o anterior.
2. **Cenários**: clique para vasculhar (−1 ação). Alguns começam trancados e só abrem com a pista certa.
3. **Suspeitos**: faça perguntas (−1 ação por pergunta nova) e **apresente evidências** (−1 ação) para provocar contradições.
4. **Caderno**: veja cada prova com sua foto e peça o laudo (não gasta ação). Clique na foto para ampliar.
5. **Diário**: depoimentos e contradições registradas.
6. **Quadro**: fio dourado = onde a prova foi achada, azul = reação do suspeito, vermelho = contradição.
7. **Provas decisivas**: quando todas forem reunidas, o botão **ACUSAR** é liberado. As demais evidências são pistas falsas.
8. **Acusação**: escolha culpado, motivo, método e as provas que sustentam. O veredito diz apenas *quantos* pontos estão certos.
9. **Credibilidade**: você tem 3 corações. Cada acusação errada custa um; sem credibilidade o caso é arquivado.
10. **Dica** custa 1 ação. Reler respostas e analisar evidências não gasta ação.

### Pontuação e patentes
Cada caso vale até **3 estrelas**: resolver (1) + terminar dentro do número de ações "par" (1) + nenhuma acusação errada (1).

| Patente | Estrelas necessárias |
|---|---|
| Novato | 0 |
| Investigador | 1 |
| Detetive | 4 |
| Inspetor | 7 |
| Mestre Detetive | 9 |

## Estrutura do projeto
```
src/
├── main/
│   ├── java/investigacao/
│   │   ├── Main.java
│   │   ├── model/       Pessoa, Investigador, Suspeito, Evidencia (Física, Digital, Testemunhal),
│   │   │                Depoimento, CasoCriminal, Cenario, Pergunta, Reacao, Solucao, Partida,
│   │   │                Veredito, Resultado, Relatorio, Patente e enums
│   │   ├── service/     InvestigacaoService (casos, progresso, desbloqueio)
│   │   │                JogoService (regras do jogo)
│   │   │                CatalogoCasos (os 3 casos prontos)
│   │   │                ArquivoService (salvar e carregar)
│   │   ├── exception/   ValidacaoException, PersistenciaException
│   │   ├── util/        Validador
│   │   └── ui/          telas e componentes Swing (veja abaixo)
│   └── resources/avatares/   retratos dos personagens
└── test/java/investigacao/   testes JUnit 5 (regras de negócio e do jogo)
```

### Interface (`ui/`)
| Arquivo | Função |
|---|---|
| `MainFrame`, `MenuLateral` | Janela principal e navegação |
| `InicioPanel`, `CasosPanel`, `RankingPanel`, `RelatorioPanel` | Telas do menu |
| `JogoPanel` | Mesa de investigação (cenários, suspeitos, caderno, diário, quadro) |
| `QuadroPanel` | Quadro de evidências com fios |
| `ImagemProva`, `ProvaDialog` | Foto de perícia de cada prova e janela "Prova encontrada" |
| `Distintivo` | Brasão da polícia |
| `Capa` | Cenas noturnas dos casos |
| `Avatar` | Retratos dos personagens (com silhueta como alternativa) |
| `Tema`, `CardPanel`, `BotaoJogo`, `AbaBotao`, `Barra`, `Visual` | Tema e componentes visuais |
| `BriefingDialog`, `AcusacaoDialog`, `VereditoDialog` | Diálogos do jogo |
| `Formularios`, `EvidenciasPanel`, `DetalhesCasoPanel` | Modo livre (cadastro manual) |

## Conceitos de POO aplicados
- **Herança e polimorfismo**: `Pessoa` → `Suspeito` e `Investigador`; `Evidencia` → `EvidenciaFisica`, `EvidenciaDigital` e `EvidenciaTestemunhal`, cada uma com seu `analisar()`.
- **Encapsulamento**: atributos privados com getters e validação em `Validador`.
- **Camadas**: `model` (dados), `service` (regras) e `ui` (apresentação) separadas.
- **Exceções próprias** para validação e persistência.
- **Serialização** para salvar o progresso.

## Salvamento
O progresso fica em `data/jogo.dat`, gravado ao sair e após ações importantes.
Para recomeçar do zero, apague esse arquivo ou use **Reiniciar progresso** na tela de Ranking.
O **Modo livre** (menu lateral) mantém o cadastro manual de casos, suspeitos, evidências e depoimentos.

## Personalização
- **Novo caso**: crie um método em `CatalogoCasos` e inclua o código dele em `CODIGOS`.
- **Nova prova**: o desenho vem de `ImagemProva`. Se a descrição não for reconhecida, usa um desenho padrão pelo tipo.
- **Novo personagem**: coloque o retrato quadrado em `src/main/resources/avatares/` e registre o nome em `Avatar.caminhoPorNome`.
- **Cores e fontes**: tudo está em `Tema.java`.

## Ideias para evoluir
1. Gerar relatório em PDF.
2. Exportar e importar casos em CSV ou JSON.
3. Efeitos sonoros e música de ambiente.
4. Mais casos e retratos para as testemunhas.
