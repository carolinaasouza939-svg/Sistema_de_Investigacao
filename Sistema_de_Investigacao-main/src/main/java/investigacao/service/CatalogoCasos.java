package investigacao.service;

import investigacao.model.*;

import java.time.LocalDate;

/** Casos prontos do jogo, em ordem de dificuldade. */
public final class CatalogoCasos {
    public static final String[] CODIGOS = {"desaparecimento", "museu", "banco"};

    private CatalogoCasos() { }

    public static int indice(String codigo) {
        if (codigo == null) return -1;
        for (int i = 0; i < CODIGOS.length; i++) if (CODIGOS[i].equals(codigo)) return i;
        return -1;
    }

    public static CasoCriminal criar(String codigo) {
        switch (codigo) {
            case "desaparecimento": return desaparecimento();
            case "museu": return museu();
            case "banco": return banco();
            default: throw new IllegalArgumentException("Caso desconhecido: " + codigo);
        }
    }

    // ---------- helpers ----------
    private static Evidencia fis(LocalDate d, String cod, String desc, String local, String material,
                                 String detalhe, String laudo, String dica, boolean decisiva) {
        return new EvidenciaFisica(desc, local, d, material).dados(cod, detalhe, laudo, dica, decisiva);
    }

    private static Evidencia dig(LocalDate d, String cod, String desc, String local, String arquivo,
                                 String detalhe, String laudo, String dica, boolean decisiva) {
        return new EvidenciaDigital(desc, local, d, arquivo).dados(cod, detalhe, laudo, dica, decisiva);
    }

    private static Evidencia tes(LocalDate d, String cod, String desc, String local, String testemunha,
                                 String detalhe, String laudo, String dica, boolean decisiva) {
        return new EvidenciaTestemunhal(desc, local, d, testemunha).dados(cod, detalhe, laudo, dica, decisiva);
    }

    private static Suspeito suspeito(String nome, String profissao, String relacoes, String alibi, String motivo) {
        return new Suspeito(nome, "", "", alibi, profissao, relacoes, motivo);
    }

    private static CasoCriminal base(String codigo, String titulo, String descricao, String local,
                                     LocalDate data, Dificuldade dif, int tema) {
        CasoCriminal c = new CasoCriminal(titulo, descricao, local, data, dif);
        c.setCodigoCatalogo(codigo);
        c.setTema(tema);
        c.setInvestigador(new Investigador("Detetive (você)", "", "", "MAT-001", "Investigação criminal"));
        return c;
    }

    // =====================================================================
    // CASO 1 — FÁCIL
    // =====================================================================
    private static CasoCriminal desaparecimento() {
        LocalDate d = LocalDate.of(2026, 10, 30);
        CasoCriminal c = base("desaparecimento", "O Desaparecimento",
                "A urna com as doações da Feira Beneficente sumiu do coreto do Parque Central durante a madrugada. "
                        + "Quem levou o dinheiro de todos?",
                "Parque Central", d, Dificuldade.FACIL, 2);

        c.adicionarSuspeito(suspeito("Marcos Lima", "Zelador do parque",
                "Conhece cada canto do parque e guarda as chaves.", "Diz que foi para casa às 22h.", "Nenhum aparente")
                .pergunta("Onde você estava durante a madrugada?",
                        "Fui para casa às 22h, depois de trancar o galpão. Não vi mais nada.", null)
                .pergunta("Quem tem a chave do cadeado do coreto?",
                        "Eu tenho uma cópia. Ela nunca saiu do meu chaveiro.", null)
                .reacao("cadeado", "Cortado?! Então não foi aberto com a minha chave. Alguém quis me incriminar... "
                        + "Espere, meu registro de ponto mostra que saí às 22h.", "ponto", false));

        c.adicionarSuspeito(suspeito("Lúcia Prado", "Organizadora da feira",
                "Coordenou a feira e sabia onde a urna ficava.", "Estava em casa.", "Nenhum aparente")
                .pergunta("Quem sabia onde estava a urna?",
                        "Só a equipe: eu, o Marcos e o Bruno, que vendia pipoca ao lado do coreto.", null)
                .pergunta("Alguém tinha problemas de dinheiro?",
                        "Bem... achei isto no chão da feira ontem: uma cobrança vencida no nome do Bruno. Fique com ela.",
                        "nota")
                .reacao("camera", "Esse boné com o desenho de milho... só a barraca de pipoca usa esse uniforme.",
                        null, false));

        c.adicionarSuspeito(suspeito("Bruno Teles", "Vendedor de pipoca",
                "Tem uma barraca ao lado do coreto.", "Diz que fechou a barraca às 22h30 e foi dormir.",
                "Dívida com o fornecedor")
                .pergunta("Onde você estava durante a madrugada?",
                        "Fechei a barraca às 22h30 e fui direto para casa. Dormi como uma pedra.", null)
                .pergunta("A feira rendeu bem para você?",
                        "Foi fraca. Mal deu para pagar o milho do mês...", null)
                .reacao("pegada", "Óleo? Todo mundo pisa em óleo perto de uma barraca de pipoca!", null, false)
                .reacao("camera", "Aquele não sou eu! Está escuro e qualquer um usa boné!", null, true)
                .reacao("sacola", "Eu... posso explicar! Eu ia devolver tudo, juro!", null, true));

        // cenários
        c.adicionarCenario(new Cenario("coreto", "Coreto", "Onde a urna ficava", null, null, "cadeado", "pegada"));
        c.adicionarCenario(new Cenario("portao", "Portão Lateral", "Saída de serviço", null, null, "camera"));
        c.adicionarCenario(new Cenario("barraca", "Barraca de Pipoca", "Cheiro de milho e óleo", "pegada",
                "Nada aponta para a barraca ainda. Procure uma pista que justifique revistá-la.", "sacola"));
        c.adicionarCenario(new Cenario("galpao", "Galpão de Ferramentas", "Território do zelador", null, null, "alicate"));

        // evidências (ordem = caminho sugerido)
        c.adicionarOculta(fis(d, "cadeado", "Cadeado cortado", "Coreto", "Aço",
                "O cadeado da urna foi cortado, não aberto com chave.",
                "Corte limpo, típico de alicate de pressão. Nenhuma chave foi usada.",
                "Examine o coreto, onde a urna ficava.", true));
        c.adicionarOculta(fis(d, "pegada", "Pegada com óleo", "Coreto", "Óleo de fritura",
                "Uma pegada de sola lisa, número 42, brilhando de óleo.",
                "O óleo é de fritura de milho, igual ao usado nas barracas de pipoca.",
                "O coreto ainda esconde pistas.", true));
        c.adicionarOculta(dig(d, "camera", "Câmera do portão lateral", "Portão Lateral", "portao_lateral.mp4",
                "Às 23h58, um homem de boné sai por aqui carregando uma sacola pesada.",
                "O boné tem um desenho de milho: é o uniforme da barraca de pipoca.",
                "Alguém precisa ter saído do parque. Verifique o portão lateral.", true));
        c.adicionarOculta(fis(d, "sacola", "Sacola com moedas da urna", "Barraca de Pipoca", "Moedas",
                "Dentro do barril de milho, uma sacola com moedas carimbadas com o selo da feira.",
                "As moedas têm o selo da Feira Beneficente: pertencem à urna roubada.",
                "A pegada de óleo leva a algum lugar... uma barraca?", true));
        c.adicionarOculta(fis(d, "nota", "Cobrança vencida", "Chão da feira", "Papel",
                "Cobrança de fornecedor em nome de Bruno Teles, vencida há dois meses.",
                "Dívida de R$ 2.300,00, com ameaça de protesto.",
                "Pergunte à Lúcia se alguém tinha problemas de dinheiro.", true));
        c.adicionarOculta(fis(d, "alicate", "Alicate de pressão", "Galpão", "Aço",
                "O alicate do zelador, enferrujado e coberto de teia.",
                "Sem marcas recentes: não foi usado no cadeado.", null, false));
        c.adicionarOculta(dig(d, "ponto", "Registro de ponto do zelador", "Administração do parque", "ponto.csv",
                "Marcos registrou saída às 22h01.",
                "O registro é automático e não pode ser editado manualmente.", null, false));

        c.setSolucao(new Solucao("Bruno Teles",
                "Pagar uma dívida com o fornecedor",
                "Cortou o cadeado com um alicate",
                new String[]{"Vingança contra a organizadora", "Pagar uma dívida com o fornecedor", "Sabotar a feira"},
                new String[]{"Usou a chave do zelador", "Cortou o cadeado com um alicate",
                        "Levou a urna que estava destrancada"},
                "Bruno confessou: endividado com o fornecedor, aproveitou a madrugada, cortou o cadeado com um "
                        + "alicate que levou escondido e saiu pelo portão lateral. As moedas foram devolvidas à feira.",
                6));
        return c;
    }

    // =====================================================================
    // CASO 2 — MÉDIO
    // =====================================================================
    private static CasoCriminal museu() {
        LocalDate d = LocalDate.of(2026, 10, 15);
        CasoCriminal c = base("museu", "O Mistério do Museu",
                "Uma pintura valiosa desapareceu do museu durante uma exposição. "
                        + "Três funcionários estavam presentes no momento do ocorrido.",
                "Museu Municipal", d, Dificuldade.MEDIA, 0);

        c.adicionarSuspeito(suspeito("Carlos Almeida", "Segurança do museu",
                "Trabalha à noite e cuida do sistema de câmeras.", "Estava na entrada do museu.",
                "Problemas financeiros")
                .pergunta("Onde você estava às 22h?",
                        "Na entrada, o tempo todo. Ninguém passou por mim.", null)
                .pergunta("Por que as câmeras ficaram desligadas?",
                        "Câmeras? Devem ter falhado. Esse sistema é velho, acontece.", null)
                .reacao("pegada_quadro", "Muita gente usa bota assim. Isso não prova nada.", null, false)
                .reacao("camera", "Eu... fui só checar o sistema. Nada demais.", null, true)
                .reacao("helena_viu", "Ela deve ter se confundido! Eu mal saí do meu posto.", null, true)
                .reacao("dividas", "Isso é assunto pessoal! Não tem relação com o museu.", null, false));

        c.adicionarSuspeito(suspeito("Helena Duarte", "Responsável pela exposição",
                "Organizou a exposição e guarda a agenda de visitas.", "Ficou até tarde conferindo o catálogo.",
                "Nenhum aparente")
                .pergunta("Quem tinha acesso à sala da exposição?",
                        "Eu, o Roberto e o Carlos, da segurança. As chaves de manutenção das molduras ficam com a segurança.",
                        null)
                .pergunta("Notou algo estranho naquela noite?",
                        "Fiquei até tarde conferindo o catálogo. Na hora, não notei nada estranho.", null)
                .reacao("camera", "Espere... agora que você mostra isso, lembrei: por volta das 22h vi o Carlos "
                        + "subindo para a sala de segurança. Achei estranho, ele devia estar na entrada!",
                        "helena_viu", false));

        c.adicionarSuspeito(suspeito("Roberto Santos", "Restaurador de obras",
                "Trabalha sozinho no ateliê e recebeu propostas de colecionadores.", "Estava sozinho no ateliê.",
                "Nenhum aparente")
                .pergunta("Onde você estava às 22h?",
                        "No ateliê, restaurando outra obra. Sozinho, infelizmente.", null)
                .pergunta("Alguém lhe fez alguma proposta pela pintura?",
                        "Um colecionador ofereceu dinheiro, mas recusei na hora. Há um rascunho da resposta no ateliê.",
                        null)
                .reacao("oferta", "Viu? Eu recusei. Nunca trairia o museu.", null, false)
                .reacao("solvente", "Derramei solvente às 20h e limpei tudo. Nada a ver com a pintura.", null, false));

        c.adicionarCenario(new Cenario("exposicao", "Sala da Exposição", "Cena do crime", null, null,
                "pegada_quadro"));
        c.adicionarCenario(new Cenario("seguranca", "Sala de Segurança", "Monitores e registros", null, null,
                "camera", "escala"));
        c.adicionarCenario(new Cenario("atelie", "Ateliê de Restauro", "Cheiro forte de solvente", null, null,
                "solvente", "oferta"));
        c.adicionarCenario(new Cenario("armarios", "Armários da Equipe", "Pertences dos funcionários", "helena_viu",
                "Você ainda não tem motivo para abrir os armários da equipe.", "chave"));
        c.adicionarCenario(new Cenario("administracao", "Administração", "Papéis e cobranças", "chave",
                "Falta uma pista forte para pedir acesso aos documentos da administração.", "dividas"));

        c.adicionarOculta(fis(d, "pegada_quadro", "Pegada no quadro", "Sala da Exposição", "Sola de bota",
                "Na parede, sob a moldura vazia, uma pegada de bota número 43. A moldura está intacta: "
                        + "foi aberta com chave, sem forçar.",
                "Sola de bota de segurança, modelo fornecido à equipe de vigilância. A fechadura não tem marcas.",
                "Comece pela cena do crime: a Sala da Exposição.", true));
        c.adicionarOculta(dig(d, "camera", "Câmera desligada", "Sala de Segurança", "sistema_cftv.log",
                "O sistema registra um desligamento manual às 22h02 e religamento às 22h41.",
                "O desligamento usou o login 'seg_01', da central de segurança. À noite, só Carlos opera esse login.",
                "Quem cuida das câmeras? Visite a Sala de Segurança.", true));
        c.adicionarOculta(tes(d, "helena_viu", "Depoimento divergente de Helena", "Museu Municipal", "Helena Duarte",
                "Helena viu Carlos subir à sala de segurança por volta das 22h, quando deveria estar na entrada.",
                "O relato bate com o horário do desligamento das câmeras (22h02).",
                "Mostre a câmera desligada à Helena. Ela pode se lembrar de algo.", true));
        c.adicionarOculta(fis(d, "chave", "Chave de manutenção da moldura", "Armário de Carlos", "Metal",
                "No armário de Carlos, uma chave de manutenção das molduras presa com fita vermelha.",
                "A chave abre exatamente a fechadura da moldura. Só existem três cópias: curadoria, supervisão e segurança.",
                "Depois de saber quem subiu à sala de segurança, vasculhe os armários.", true));
        c.adicionarOculta(fis(d, "dividas", "Notificação de dívida", "Administração", "Papel",
                "Cobrança de agiotas em nome de Carlos Almeida, com prazo vencendo na semana do crime.",
                "Dívida de R$ 48.000,00 com juros abusivos. Motivo financeiro claro.",
                "Procure documentos na Administração.", true));
        c.adicionarOculta(dig(d, "escala", "Escala de turno", "Sala de Segurança", "escala.xlsx",
                "Carlos estava de plantão sozinho na noite do crime.",
                "Helena e Roberto não constam na escala de vigilância.", null, false));
        c.adicionarOculta(fis(d, "solvente", "Solvente derramado", "Ateliê de Restauro", "Solvente",
                "Uma mancha de solvente no chão do ateliê, recém-limpa.",
                "Mancha de cerca das 20h, sem relação com o quadro.", null, false));
        c.adicionarOculta(fis(d, "oferta", "Carta de um colecionador", "Ateliê de Restauro", "Papel",
                "Oferta de dinheiro a Roberto pela pintura, datada de uma semana atrás.",
                "No mesmo bloco há um rascunho de resposta recusando a oferta.", null, false));

        c.setSolucao(new Solucao("Carlos Almeida",
                "Pagar dívidas com agiotas",
                "Desligou as câmeras e abriu a moldura com a chave de manutenção",
                new String[]{"Vender a obra a um colecionador", "Pagar dívidas com agiotas",
                        "Vingança contra a direção do museu"},
                new String[]{"Quebrou o vidro da exposição à força",
                        "Desligou as câmeras e abriu a moldura com a chave de manutenção",
                        "Trocou a pintura por uma cópia durante o restauro"},
                "Carlos confessou: afundado em dívidas com agiotas, desligou as câmeras pelo login da segurança, "
                        + "abriu a moldura com a chave de manutenção e levou a pintura. "
                        + "A bota de segurança deixou a pegada que o denunciou.",
                8));
        return c;
    }

    // =====================================================================
    // CASO 3 — DIFÍCIL
    // =====================================================================
    private static CasoCriminal banco() {
        LocalDate d = LocalDate.of(2026, 9, 2);
        CasoCriminal c = base("banco", "O Roubo no Banco",
                "O cofre principal do banco foi esvaziado durante o fim de semana, sem sinais de arrombamento. "
                        + "Quatro funcionários tinham acesso ao prédio. Quem planejou o roubo perfeito?",
                "Banco Central", d, Dificuldade.DIFICIL, 1);

        c.adicionarSuspeito(suspeito("Renato Fagundes", "Gerente da agência",
                "Conhece o código do cofre e tem o escritório mais próximo dele.", "Diz que estava em casa.",
                "Nenhum aparente")
                .pergunta("Onde você estava no fim de semana?",
                        "Em casa... prefiro não dar detalhes. É assunto pessoal.", null)
                .pergunta("Quem conhece o código do cofre?",
                        "Somente eu e a matriz. Ninguém mais deveria saber.", null)
                .reacao("extrato", "É para o tratamento da minha mãe! Tenho todos os recibos do hospital.", null, false));

        c.adicionarSuspeito(suspeito("Clara Mendes", "Caixa",
                "Trabalha no salão de atendimento e conversa com todos.", "Saiu às 19h de sexta.", "Nenhum aparente")
                .pergunta("Quando saiu do banco na sexta?",
                        "Às 19h, como sempre. O ponto registra tudo.", null)
                .pergunta("Algum colega agiu de forma estranha?",
                        "O Davi, do TI, vivia pedindo adiantamento. Uma vez vi o PC dele aberto num site de apostas.",
                        "relato_clara")
                .reacao("bilhete_clara", "Era sobre a festa-surpresa de aniversário do Renato!", null, false));

        c.adicionarSuspeito(suspeito("Otávio Brandão", "Vigilante noturno",
                "Faz a ronda do prédio durante a noite.", "Fazendo rondas.", "Nenhum aparente")
                .pergunta("Percebeu algo durante a ronda?",
                        "Nada. Fiz todas as rondas, uma a cada meia hora.", null)
                .pergunta("Alguém entrou fora do horário?",
                        "Só vi a van da manutenção. Achei que era rotina.", null)
                .reacao("ronda", "Tá bom, cochilei... mas só um pouquinho! Não vi ninguém.", null, true));

        c.adicionarSuspeito(suspeito("Davi Cunha", "Técnico de TI",
                "Cuida dos servidores, do alarme e das câmeras.", "Diz que dormiu em casa.",
                "Dívidas de apostas online")
                .pergunta("O que você fez no fim de semana?",
                        "Dormi. Moro sozinho, não tenho quem confirme.", null)
                .pergunta("Quem pode desativar o alarme?",
                        "Só o suporte de TI: eu e a empresa terceirizada. Mas meu chefe estava viajando.", null)
                .reacao("log_alarme", "Qualquer um do suporte pode ter usado essa credencial.", null, false)
                .reacao("acesso_sala", "Posso ter passado lá para pegar um cabo... esqueci.", null, true)
                .reacao("camera_estac", "Eu... aquela van... não é o que parece! (Davi deixa cair um pendrive.)",
                        "pendrive", true));

        c.adicionarCenario(new Cenario("salao", "Salão de Atendimento", "Balcões e caixas", null, null,
                "bilhete_clara"));
        c.adicionarCenario(new Cenario("cofre", "Sala do Cofre", "O cofre vazio", null, null,
                "cofre_intacto", "log_alarme"));
        c.adicionarCenario(new Cenario("guarita", "Guarita", "Posto do vigilante", null, null, "ronda"));
        c.adicionarCenario(new Cenario("servidores", "Sala de Servidores", "Acesso restrito ao TI", "log_alarme",
                "Você ainda não sabe como o alarme foi mexido. Examine o cofre primeiro.", "acesso_sala"));
        c.adicionarCenario(new Cenario("gerencia", "Escritório da Gerência", "Documentos do gerente",
                "cofre_intacto", "Sem sinal de arrombamento você ainda não tem motivo para investigar a gerência.",
                "extrato"));
        c.adicionarCenario(new Cenario("estacionamento", "Estacionamento", "Câmeras externas", "acesso_sala",
                "Falta saber quem entrou pelos fundos. Descubra isso antes de olhar as câmeras externas.",
                "camera_estac"));

        c.adicionarOculta(fis(d, "cofre_intacto", "Cofre aberto sem arrombamento", "Sala do Cofre", "Aço",
                "A porta está intacta, sem marcas de força ou maçarico. Foi aberta com o código correto.",
                "Abertura legítima do mecanismo: quem entrou conhecia o código.",
                "Comece pelo cofre vazio.", true));
        c.adicionarOculta(dig(d, "log_alarme", "Registro do alarme", "Sala do Cofre", "alarme.log",
                "O alarme foi desativado remotamente às 01h12 de domingo.",
                "Foi usada a credencial de manutenção 'ti_suporte', exclusiva da equipe de TI.",
                "Como o alarme ficou quieto? Examine o cofre com atenção.", true));
        c.adicionarOculta(dig(d, "acesso_sala", "Acesso à sala de servidores", "Sala de Servidores", "acessos.log",
                "A porta dos fundos da sala de servidores foi aberta às 01h05 com a credencial de Davi Cunha.",
                "O registro é automático e inalterável: a credencial é pessoal e intransferível.",
                "Quem mexe no alarme remotamente? Visite a sala dos servidores.", true));
        c.adicionarOculta(dig(d, "camera_estac", "Câmera do estacionamento", "Estacionamento", "estacionamento.mp4",
                "Às 01h40, uma van de manutenção sai do estacionamento pelos fundos.",
                "A van pertence à empresa terceirizada de TI do banco, que Davi usa nos plantões.",
                "Quem entrou pelos fundos pode ter saído de carro. Veja o estacionamento.", true));
        c.adicionarOculta(fis(d, "pendrive", "Pendrive com o código do cofre", "Banco Central", "Plástico",
                "Davi deixou cair um pendrive ao ver a prova. Ele guarda um backup do computador da gerência.",
                "O backup contém o código do cofre, copiado do computador do gerente.",
                "Mostre a câmera do estacionamento ao Davi e veja como ele reage.", true));
        c.adicionarOculta(tes(d, "relato_clara", "Relato de Clara", "Salão de Atendimento", "Clara Mendes",
                "Clara viu Davi com um site de apostas aberto e pedindo adiantamentos.",
                "Indica motivo financeiro. Não prova o crime sozinho, mas liga Davi a um motivo.",
                "Pergunte à Clara se algum colega agiu de forma estranha.", true));
        c.adicionarOculta(fis(d, "bilhete_clara", "Bilhete anônimo", "Salão de Atendimento", "Papel",
                "Um bilhete no balcão da Clara: 'Está preparada? É amanhã.'",
                "A letra é de um colega e o papel é de um bloco de festa. Nada criminoso.", null, false));
        c.adicionarOculta(dig(d, "ronda", "Registro de ronda", "Guarita", "ronda.csv",
                "As rondas das 01h00 e 01h30 não foram registradas.",
                "O vigilante pulou duas rondas, mas o roubo foi feito pelo sistema, não pelo corredor.", null, false));
        c.adicionarOculta(fis(d, "extrato", "Extrato bancário do gerente", "Escritório da Gerência", "Papel",
                "Saques altos feitos por Renato nas últimas semanas.",
                "Os valores foram pagos a um hospital: gastos médicos da mãe do gerente.", null, false));

        c.setSolucao(new Solucao("Davi Cunha",
                "Pagar dívidas de apostas online",
                "Desativou o alarme remotamente e abriu o cofre com o código copiado",
                new String[]{"Financiar o tratamento da mãe", "Pagar dívidas de apostas online",
                        "Vingança por ter sido demitido"},
                new String[]{"Arrombou o cofre com um maçarico", "Rendeu o vigilante e usou a chave do gerente",
                        "Desativou o alarme remotamente e abriu o cofre com o código copiado"},
                "Davi confessou: afundado em dívidas de apostas, copiou o código do cofre do backup da gerência, "
                        + "desativou o alarme remotamente com a credencial de manutenção, esvaziou o cofre e fugiu "
                        + "na van da terceirizada. O pendrive e a câmera do estacionamento o denunciaram.",
                10));
        return c;
    }
}
