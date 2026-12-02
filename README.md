# 🔍 Sistema de Investigação Criminal

Aplicação desktop interativa desenvolvida em **Java (Swing)** e **Maven** que simula uma mesa de investigação policial. O jogador assume o papel de um detetive encarregado de explorar cenários, coletar e analisar evidências, interrogar suspeitos, identificar contradições e formular a acusação final antes que suas ações ou sua credibilidade se esgotem.

---

## 🎯 Funcionalidades Principais

- **Mesa de Investigação Interativa:** Interface gráfica temática com HUD de acompanhamento em tempo real (ações utilizadas vs. par do caso, nível de credibilidade, provas decisivas reunidas e total de evidências).
- **Exploração de Cenários:** Vasculhe diferentes ambientes de cada caso; alguns locais exigem pistas prévias para serem desbloqueados.
- **Caderno de Evidências & Laboratório:** Visualize detalhes visuais das provas coletadas (físicas, digitais e testemunhais) e solicite análises periciais para obter laudos técnicos.
- **Interrogatório & Confronto de Provas:** Faça perguntas aos suspeitos e apresente evidências coletadas para observar reações e registrar contradições no **Diário**.
- **Quadro de Dedução (`QuadroPanel`):** Mural visual que conecta locais, fotografias de evidências e retratos dos suspeitos por meio de fios coloridos:
  - 🟡 **Fio Dourado:** Local onde a evidência foi encontrada.
  - 🔵 **Fio Azul:** Reação de um suspeito ao ser confrontado com a prova.
  - 🔴 **Fio Vermelho:** Contradição identificada durante o confronto.
- **Sistema de Acusação e Veredito:** Ao reunir as provas decisivas, o jogador aponta o culpado, o motivo e a prova principal, recebendo um relatório detalhado de desempenho.
- **Persistência de Progresso:** Salvamento e carregamento automático do estado das partidas, além de suporte a modo livre e reinício de casos.

---

## 🗂️ Casos Disponíveis

1. **O Desaparecimento** *(Nível: Fácil)* — Investigação no Parque Central envolvendo o sumiço da urna da feira e suspeitos ligados à organização e manutenção do local.
2. **O Mistério do Museu** *(Nível: Médio)* — Ocorrência noturna em uma exposição de arte envolvendo falhas de segurança, vestígios químicos e documentos suspeitos.
3. **O Roubo no Banco** *(Nível: Difícil)* — Subtração em sala de cofre sem sinais de arrombamento, exigindo cruzamento de logs digitais, rondas noturnas e movimentações financeiras.

---

## 🛠️ Tecnologias Utilizadas

- **Linguagem:** Java (JDK 17+)
- **Interface Gráfica:** Java Swing / AWT (`Graphics2D` customizado)
- **Gerenciamento de Dependências e Build:** Apache Maven
- **Arquitetura:** Separação em camadas (`model`, `service`, `ui`, `exception`, `util`)

---

## 📁 Estrutura do Projeto

```text
Sistema_de_Investigacao/
├── src/
│   └── main/
│       ├── java/
│       │   └── investigacao/
│       │       ├── Main.java              # Ponto de entrada da aplicação
│       │       ├── exception/             # Exceções de validação e persistência
│       │       ├── model/                 # Entidades (CasoCriminal, Suspeito, Evidencia, Cenario, etc.)
│       │       ├── service/               # Regras de negócio, persistência e dados demonstrativos
│       │       ├── ui/                    # Componentes visuais, painéis, diálogos e quadro de dedução
│       │       └── util/                  # Utilitários gerais
│       └── resources/
│           ├── avatares/                  # Retratos dos suspeitos (.png)
│           └── evidencias/                # Imagens das evidências coletadas (.png)
├── data/                                  # Arquivos locais de salvamento de progresso
└── pom.xml                                # Configuração do projeto Maven
```

---

## 🚀 Como Executar o Projeto

### Pré-requisitos
- **Java JDK 17** ou superior instalado.
- **Apache Maven** instalado (ou IDE com suporte integrado, como IntelliJ IDEA, Eclipse ou VS Code).

### Executando via Terminal (Maven)

1. Clone o repositório:
   ```bash
   git clone https://github.com/carolinaasouza939-svg/Sistema_de_Investigacao.git
   cd Sistema_de_Investigacao
   ```

2. Compile e execute a aplicação:
   ```bash
   mvn clean compile exec:java -Dexec.mainClass="investigacao.Main"
   ```

### Executando via IntelliJ IDEA

1. Abra a pasta do projeto no IntelliJ IDEA.
2. Certifique-se de que `src/main/java` está marcada como **Sources Root** e `src/main/resources` como **Resources Root**.
3. Abra o arquivo `src/main/java/investigacao/Main.java` e clique em **Run 'Main.main()'**.

---
