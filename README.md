# HideClanBySemi

[Português (Brasil)](README.md) · [English (US)](README.en-US.md) · [Relatório de validação](docs/VALIDATION.md)

![Versão 1.0.0](https://img.shields.io/badge/version-1.0.0-39c6ad)
![Minecraft 1.20.1](https://img.shields.io/badge/Minecraft-1.20.1-62b748)
![Fabric](https://img.shields.io/badge/loader-Fabric-ccaa88)
![Java 17](https://img.shields.io/badge/Java-17-orange)

**Controle a visibilidade de aliados e reduza a poluição visual durante batalhas de clãs.** HideClanBySemi é um mod Fabric exclusivamente de cliente para Minecraft Java Edition **1.20.1**, versão **1.0.0**. Combina identificação conservadora de aliados, listas manuais, quatro modos de renderização, revelação temporária e proteção opcional contra ataques a aliados.

Não exige instalação no servidor nem plugin de clãs. Altera a renderização local sem remover entidades, alterar hitboxes/colisões, modificar pacotes de rede, automatizar combate ou adicionar telemetria e serviços remotos. Utilize somente onde as regras do servidor permitirem.

**Repositório:** [Semi7708s/HideClansBySemi](https://github.com/Semi7708s/HideClansBySemi). A publicação de uma release instalável está pendente. Consulte [Downloads](#downloads-e-tipos-de-versão) antes de procurar uma versão publicada.

## Requisitos para jogar

| Componente | Requisito / recomendação |
|---|---|
| Edição e versão | Minecraft **Java Edition 1.20.1**, exatamente |
| Mod loader | Fabric Loader **0.15.11**, mínimo declarado e versão testada recomendada; versões inferiores não foram avaliadas |
| Biblioteca obrigatória | Fabric API **0.92.2+1.20.1**, utilizada nesta compilação |
| Ambiente Java | **Java 17**; um runtime compatível fornecido pelo launcher é suficiente |
| Lado de instalação | Somente cliente; nenhum componente no servidor |
| Outros mods obrigatórios | Nenhum |
| Mods opcionais | Nenhum necessário. Sodium, Iris, Lithium e Mod Menu não foram validados |

Você **não** precisa de JDK, Gradle, Loom, Yarn ou JUnit para jogar. Os requisitos de desenvolvimento aparecem separadamente abaixo. Uma Fabric API destinada a outra versão do Minecraft não substitui a indicada.

Downloads oficiais: [Minecraft Launcher](https://www.minecraft.net/download), [Fabric Installer](https://fabricmc.net/use/installer/), [Fabric API](https://modrinth.com/mod/fabric-api) e [Java 17 / Adoptium](https://adoptium.net/). Na página do Java, selecione a versão 17 caso precise instalar um runtime separadamente.

## Instalação para iniciantes

1. Abra o Minecraft Launcher. Em **Minecraft: Java Edition → Instalações → Nova instalação**, selecione a versão **1.20.1**. Execute uma vez e feche o jogo.
2. Baixe o [Fabric Installer](https://fabricmc.net/use/installer/). Escolha **Client**, Minecraft **1.20.1** e Loader **0.15.11**. Confira o diretório do jogo e instale o perfil do launcher. O instalador pode precisar de uma instalação separada de Java caso não consiga usar o runtime fornecido pelo launcher.
3. Baixe a Fabric API **0.92.2+1.20.1** na [página oficial do projeto](https://modrinth.com/mod/fabric-api). Filtre por Minecraft 1.20.1 e confira a versão completa do arquivo.
4. Quando o HideClanBySemi for publicado, baixe **`HideClanBySemi-1.0.0-mc1.20.1.jar`** na [página de Releases do projeto](https://github.com/Semi7708s/HideClansBySemi/releases). A publicação da release está pendente; ainda não há um arquivo de release disponível. Para uma compilação local do código, utilize o JAR gerado em `build/libs/`.
5. Localize a pasta `mods` no diretório do jogo. Crie uma pasta chamada `mods` se ela não existir.
6. Coloque os dois arquivos JAR nessa pasta. **Não os extraia.** Remova o **JAR antigo do HideClanLula**, se houver; não carregue os dois mods juntos. Preserve a pasta de configurações antiga para a migração.
7. Selecione a instalação **Fabric 1.20.1** no launcher e inicie o jogo.
8. Entre em um mundo e pressione **Right Shift**. A tela do HideClanBySemi deverá abrir. A tela nativa de controles também apresenta a categoria **HideClanBySemi**. Se não carregar, procure o Mod ID `hideclanbysemi` em `logs/latest.log`.

Pastas padrão:

| Plataforma | Pasta de mods |
|---|---|
| Windows | `%appdata%\.minecraft\mods` |
| Linux | `~/.minecraft/mods` |
| macOS | `~/Library/Application Support/minecraft/mods` |

Launchers alternativos e instalações separadas podem utilizar outros diretórios. Use a pasta daquela instalação, que pode ser diferente dos caminhos acima.

```text
.minecraft/
└── mods/
    ├── fabric-api-0.92.2+1.20.1.jar
    └── HideClanBySemi-1.0.0-mc1.20.1.jar
```

Não há nada para instalar no servidor, e Gradle não é necessário para jogar.

## Atualização do HideClanLula

Esta versão altera tanto o nome (**HideClanLula → HideClanBySemi**) quanto o Minecraft de destino (**1.20.2 → 1.20.1**). Instale um perfil Fabric 1.20.1 e a Fabric API correspondente; não reutilize o JAR da API para 1.20.2.

1. Feche o Minecraft e faça backup de `config/hideclanlula/`, de `config/hideclanbysemi/` se existir e de `options.txt` no diretório do jogo.
2. Remova o JAR antigo de `mods`; mantenha as configurações antigas. Adicione o novo mod e a Fabric API correta.
3. Inicie a nova instalação Fabric. Se ela usar outro diretório, copie antes `config/hideclanlula/` da instalação antiga para a pasta `config/` da nova. A migração enxerga somente os arquivos da instalação atual.
4. Revise o perfil ativo, os aliados, as exceções, a HUD e os controles antes de ativar o mod.

### Comportamento efetivo da migração

- Executa antes do carregamento normal de perfis. Se **`config/hideclanbysemi` já existir, mesmo vazia, ela prevalece integralmente**. Não há mesclagem nem sobrescrita automática.
- Se o diretório novo estiver ausente e `config/hideclanlula/` existir, copia seus arquivos regulares para uma área temporária e depois move o diretório completo para o destino, sem substituir um destino existente.
- Preserva o formato JSON v1 e todos os dados dos perfis: configurações gerais, aliados, exceções, UUIDs, tags, regex, associações de servidores, modos visuais, distância, revelação, HUD, notificações e opções avançadas. Os dados são copiados como bytes; nomes dentro de perfis do usuário não são reescritos.
- Nunca exclui ou modifica o diretório antigo. Um marcador `.legacy-migration-v1.json` registra a cópia concluída. A existência do diretório novo evita repetições desnecessárias.
- Também copia JSON corrompido, preservando seus bytes; o carregador normal recupera arquivos ativos inválidos com padrões e mantém cópias `.invalid-<instante>` no diretório novo. Os originais antigos continuam intactos. Tipos de arquivo não suportados e links simbólicos causam falha segura, em vez de copiar conteúdo externo ao diretório antigo.
- Registra localmente quantidades de arquivos copiados, JSONs inválidos e falhas. Uma falha não interrompe a inicialização do Minecraft. Uma cópia temporária incompleta não é disponibilizada como configuração migrada.

### Atalhos nativos

Os seis atalhos anteriores `key.hideclanlula.*` presentes em `options.txt` da instalação atual são lidos quando os novos atalhos são registrados. Cada entrada existente `key.hideclanbysemi.*` prevalece, inclusive uma tecla explicitamente sem atribuição. As teclas e botões antigos suportados são aplicados após a inicialização do cliente e salvos pelo sistema nativo de opções do Minecraft.

Antes da migração é criado **`options.txt.hideclanbysemi-legacy.bak`** ao lado de `options.txt`; um backup existente nunca é substituído. Nomes de teclas inválidos ou não suportados são ignorados. Os atalhos só podem ser recuperados se as entradas antigas ainda estiverem disponíveis quando o novo mod iniciar. Entre instâncias separadas, use um arquivo nativo de opções com backup somente se desejar transferir também as demais preferências do Minecraft; caso contrário, remapeie pela GUI.

Se a migração falhar, feche o jogo, consulte `logs/latest.log` e preserve backups dos dois diretórios. Para tentar novamente a partir do diretório antigo, mova o diretório novo para outro local **depois de fazer backup** e reinicie com o antigo disponível. Isso troca a configuração escolhida, sem mesclar alterações mais recentes. Não descarte a pasta antiga nem edite JSON para opções disponíveis pela interface.

## Primeiro uso e interface

O mod inicia **desativado**, no modo **HIDDEN**. A ativação automática ao conectar começa desligada. Utilize um mundo/servidor privado de teste com um companheiro antes de uma batalha.

1. Pressione **Right Shift** dentro de um mundo. A interface escura preserva organização, cores de destaque, nove abas, painéis com rolagem, sliders, campos, tooltips e botões de estado da versão anterior.
2. Em **Detecção**, revise as fontes habilitadas. Para uma correspondência automática conservadora, informe o identificador real do próprio clã em **Tag manual do próprio clã**. Se faltarem evidências, utilize aliados manuais.
3. Em **Jogadores → Gerenciar jogadores e listas**, informe um nickname real e use **Adicionar nickname como aliado**, ou selecione jogadores online e use **Adicionar selecionados como aliados**. Há pesquisa, filtros, ordenação e seleção múltipla. Os cadastros offline podem ser gerenciados no final da lista.
4. Use **Nunca ocultar selecionados** ou **Nunca ocultar este nickname** para exceções. Elas prevalecem sobre todas as regras automáticas e os aliados manuais.
5. Ative em **Geral → Ativar HideClanBySemi**, ou pressione **H**. Use **J** para alternar modos.
6. Mantenha **Left Alt** pressionado para revelar aliados elegíveis temporariamente; solte para restaurar o modo principal atual.
7. Em **Atalhos**, clique em uma associação e pressione uma tecla ou botão do mouse. **Esc/Backspace** remove a atribuição; `⚠` indica conflito nativo. A categoria também aparece nos controles do Minecraft. Chat e telas abertas impedem a execução dos atalhos do mod.
8. Em **Visual**, personalize os elementos do CUSTOM e a aparência da HUD; **Editar posição da HUD** abre o editor com arraste.
9. Em **Perfis**, informe um nome, crie/duplique um perfil e use **Associar ao servidor atual** para selecioná-lo automaticamente nas próximas conexões.
10. Há restauração de padrões para o perfil atual, HUD, revelação e teclas. Restaurações destrutivas e exclusões exigem confirmação.

As alterações são salvas automaticamente. Role o painel principal para acessar outras opções. Passe o cursor sobre rótulos cortados e linhas de jogadores para ler o texto completo ou o motivo da classificação.

| Aba | Controles disponíveis |
|---|---|
| Geral | Ativação, modo, opacidade, distância/proximidade, contadores, tag e perfil ativo |
| Detecção | Identificação automática, fontes individuais, tag, confiança, sensibilidade, regex, textos ignorados e atualização |
| Jogadores | Lista online, cabeças observadas localmente, pesquisa, filtros, ordenação, seleção múltipla e listas salvas |
| Visual | Elementos do CUSTOM, HUD opcional, cores, escala, opacidade, posição e editor com arraste |
| Revelação | Ativação, modos de revelação, opacidade, atalho, indicador na HUD, som e padrões |
| Proteção de combate | NORMAL/BLOCK/PASSTHROUGH, suspensão, notificações, som, HUD, perfis e padrões |
| Atalhos | Sete associações nativas, remoção, mouse, conflitos e padrões |
| Perfis | Criar, selecionar, renomear, duplicar, excluir, associar a servidores e importar/exportar JSON |
| Avançado | Intervalo, eventos/canal de notificação, som, conexão, diagnóstico, cache, animação, espectador e padrões |

## Identificação de aliados

A detecção utiliza somente informações já disponíveis ao Minecraft: IDs e decorações das equipes do scoreboard, nomes formatados no TAB e nametags disponíveis. Remove códigos de formatação/caracteres invisíveis, normaliza Unicode NFKC e procura tags fora do nickname real da conta. Jogadores sem equipe não se tornam automaticamente companheiros. Cor isolada nunca é evidência.

Os formatos incluem `[ABC] Jogador`, `(ABC) Jogador`, `{ABC} Jogador`, `ABC » Jogador`, `ABC | Jogador`, `ABC - Jogador`, `Jogador [ABC]` e `Jogador (ABC)`.

| Confiança | Significado |
|---|---|
| CONFIRMED | Aliado manual ou tag correspondente à referência configurada pelo usuário; STRICT também exige equipe compartilhada para confirmar por tag |
| PROBABLE | Tag correspondente à descoberta automática ou mesma equipe em BALANCED/PERMISSIVE |
| UNKNOWN | Informação ausente, conflitante, ambígua ou insuficiente; não significa inimigo |

O limiar padrão é **CONFIRMED**. TAB, nametags e decorações de equipe podem derivar dos mesmos dados do servidor; portanto, correspondências **não são somadas como votos independentes**. Tags conflitantes ou múltiplos candidatos mantêm o jogador visível, a menos que o usuário o cadastre explicitamente como aliado. Exceções manuais sempre prevalecem. UUIDs são os identificadores principais; nicknames cadastrados offline são resolvidos para UUID quando o jogador aparece online.

STRICT ignora evidência baseada somente em equipe. BALANCED reconhece os formatos delimitados. PERMISSIVE também aceita um prefixo simples, como `ABC Jogador`, mantendo as mesmas proteções de confiança e conflito. Tags comuns de rank/VIP/equipe administrativa são ignoradas por padrão, sem diferenciar maiúsculas mesmo quando a comparação de clãs diferencia. Personalize tags e prefixos/sufixos ignorados com listas separadas por vírgulas.

A regex personalizada usa o grupo de captura 1 para a tag e é compilada uma vez por atualização. Por estabilidade, aceita um subconjunto restrito de regex Java: **sem repetição, alternativas, lookarounds ou referências a grupos**. Exemplo: `<([A-Z][A-Z][A-Z])>`. Expressões inválidas exibem aviso e não são executadas. O texto analisado possui limite. Se o servidor não expuser informação útil de clã, use aliados manuais; o mod não inventa associações.

## Ally Attack Protection — proteção de combate

A nona aba, **Proteção de combate**, adiciona proteção opcional ao alvo direto de ataques corpo a corpo manuais. Ela possui ativação própria: é possível manter aliados visíveis e protegidos, ocultá-los sem proteção, usar ambos ou desligar ambos. **H e o botão Geral controlam a parte visual; para desligar a proteção, use a própria aba.** A revelação temporária não muda a proteção.

| Modo | Comportamento |
|---|---|
| NORMAL | Comportamento original, mesmo com a opção de proteção habilitada. Não filtra nem bloqueia o alvo |
| BLOCK | Não executa o ataque direto contra um aliado CONFIRMED. Não escolhe outro alvo |
| PASSTHROUGH | Quando o alvo original é um aliado CONFIRMED, refaz a seleção somente para aquele ataque, ignorando aliados confirmados. Permite atingir a primeira entidade não protegida na mesma mira, antes de qualquer bloco e dentro do alcance vanilla |

A classificação reutiliza o cache atual por UUID, incluindo tags, equipes, TAB, nametags, regex e aliados manuais. **Somente CONFIRMED é protegido**, mesmo que o limiar visual aceite PROBABLE. Prováveis, desconhecidos, identificação ambígua e exceções mantêm o comportamento original; exceções não são ignoradas pelo PASSTHROUGH.

Para configurar:

1. Abra **Proteção de combate**, ative **Ativar proteção contra ataques** e escolha BLOCK ou PASSTHROUGH.
2. Se desejar, habilite notificações, som e **Exibir indicador na HUD**. Todos começam desligados; os avisos e sons são limitados a um por segundo por evento. Notificações visuais também respeitam a configuração global e o canal escolhido.
3. Para usar **Suspensão temporária (manter tecla)**, habilite a opção e atribua uma tecla ou botão do mouse. Por padrão, a função está desativada e o atalho não possui atribuição.
4. Mantenha a tecla para suspender apenas a proteção; solte para restaurar o modo principal de proteção atual. Alterar o modo durante a suspensão não perde a nova configuração. Essa tecla é independente do Left Alt de revelação.
5. Abrir menus/chat, perder foco, desconectar, mudar de mundo/perfil ou alternar a ativação visual cancela a suspensão. Se a tecla ainda estiver pressionada, solte e pressione novamente para suspender no novo contexto.
6. Use **Configurar por servidor → Perfis** para criar/duplicar e associar perfis. Cada perfil possui seu próprio estado, modo, notificações, som, indicador e opção de suspensão; a tecla física continua global, no sistema nativo do Minecraft.
7. **Restaurar proteção e atalho padrão?** solicita confirmação e restaura proteção desligada, modo NORMAL, suspensão/feedback/HUD desligados e atalho sem atribuição.

O indicador usa a HUD existente e mostra **OFF**, **BLOCK**, **PASSTHROUGH** ou **TEMPORARIAMENTE DESATIVADA**. OFF também representa o modo NORMAL. Os filtros da HUD continuam valendo; “somente quando ativo” considera a parte visual ou a proteção habilitada. O diagnóstico inclui o modo de combate e o estado de suspensão.

### Alcance, obstáculos e limites

PASSTHROUGH utiliza o raycast de blocos e `ProjectileUtil.raycast` da versão 1.20.1, com a mesma direção e os mesmos filtros/bounding boxes de seleção vanilla. O volume ampliado de busca é o broad phase vanilla, **não uma expansão das hitboxes**. A distância do primeiro bloco limita a escolha, e o limite de entidades de sobrevivência continua em 3 blocos, medidos até a interseção vanilla. No criativo, são preservados os limites vanilla de segmento e bloqueio por blocos, sem acrescentar alcance.

A seleção original é conferida antes da filtragem. Se a câmera não for o jogador local, o alcance divergir dos limites suportados, o alvo original não corresponder à seleção conferida, ocorrer falha no raycast ou não houver alvo permitido, o resultado é **BLOCK**, sem escolher um alvo alternativo por outro método. A primeira falha excepcional é registrada uma vez no log; avisos de bloqueio continuam limitados.

A filtragem só ocorre na chamada de ataque manual do Minecraft. **O destaque/alvo persistente da mira, o uso de itens e as interações com blocos não são trocados**. Um ataque bloqueado ainda pode mostrar a animação vanilla do braço. Ataques permitidos passam uma única vez pelo método original; não são criados cliques, ataques periódicos, ajustes de cooldown ou pacotes personalizados.

Isso protege somente o **alvo primário de ataques corpo a corpo**. Não impede dano de varredura da espada calculado no servidor, explosões, dano em área ou projéteis. Não oferece proteção contra caminhos de ataque próprios de outros mods que não usem o fluxo interceptado. O servidor continua decidindo se aceita o ataque; não há garantia universal em multiplayer. Use BLOCK se o PASSTHROUGH não for permitido pelas regras do servidor.

Sodium, Iris, Lithium, Mod Menu e mods que alterem câmera, seleção de entidades ou combate **não foram testados** com essa função. Mods que substituam o mesmo ponto de ataque podem conflitar com o Mixin; desativar a opção não remove um Mixin já carregado. Não há mecanismo para contornar restrições ou anticheats.

Configurações antigas continuam válidas: a seção adicional `combat` usa padrões seguros quando ausente/inválida, mantendo o formato v1 e a versão do mod 1.0.0. Importação, exportação, duplicação e seleção por servidor incluem essa seção automaticamente.

**Problemas comuns:** se não bloquear, confira o modo BLOCK/PASSTHROUGH, a opção habilitada, CONFIRMED, exceções e suspensão. Se PASSTHROUGH apenas bloquear, confira alcance, parede, câmera/mods de seleção e se há uma entidade não protegida na direção exata da mira. Se a HUD não aparecer, confira a HUD principal, F1 e os filtros. Após troca de foco/perfil/mundo, solte e pressione novamente a tecla de suspensão.

## Modos de renderização e distância

| Modo | Comportamento e exemplo |
|---|---|
| NORMAL | Renderização vanilla de todos; útil durante a configuração |
| HIDDEN | Suprime modelo, camadas, equipamentos, nametags, sombras e fogo associado dos aliados elegíveis; útil em batalhas lotadas |
| TRANSPARENT | Aplica alfa de **5% a 90%** por buffers translúcidos suportados de entidades/itens; útil para manter silhuetas |
| CUSTOM | Seleciona elementos que permanecem visíveis; por exemplo, manter nametags e ocultar equipamentos e modelo |

Em **Visual**, **ON significa manter visível no CUSTOM**. Os controles abrangem modelo, armadura/equipamento da cabeça, itens nas mãos, escudos, capa, elytra, nametag, sombra, flechas presas e outras camadas/fogo suportados. A segunda camada da skin compartilha o desenho vanilla e acompanha o controle do modelo. Outras camadas incluem orelhas, ferrões presos, elementos nos ombros e efeitos suportados desenhados na cadeia vanilla de recursos.

O jogador local nunca é ocultado. Desconhecidos e jogadores abaixo do limiar mantêm renderização normal. Nenhuma entidade é removida e as hitboxes vanilla de depuração não são alteradas. Nametags continuam respeitando as regras vanilla; não são adicionadas novas informações através de paredes.

**Limite de distância** e **zona de proximidade** começam desativados. OFF no limite significa distância ilimitada. Quando habilitado, o máximo afeta aliados na fronteira ou dentro dela. O raio de proximidade é inclusivo e pode manter visibilidade total ou parcial, usando a opacidade principal para a opção parcial.

Prioridade: mod desativado/jogador local/espectador excluído pela configuração/exceção/confiança insuficiente → modo NORMAL → revelação temporária → proximidade → distância máxima → modo principal. A revelação prevalece sobre as duas regras de distância.

## Revelação temporária — Hold to Reveal

Mantenha a tecla configurada pressionada, por padrão **Left Alt**, para revelar temporariamente aliados elegíveis. Solte para restaurar o **modo principal atual**, inclusive se ele tiver sido alterado durante a revelação. A operação não modifica nem recalcula a identificação ou a ativação permanente.

| Modo de revelação | Efeito |
|---|---|
| FULL | Padrão; restaura a renderização vanilla completa, incluindo equipamentos e nametags normalmente visíveis |
| TRANSPARENT | Usa opacidade independente de revelação, inicialmente **50%** |
| NAMETAG_ONLY | Mantém somente nametags permitidas normalmente pelo Minecraft |

A aba dedicada configura ativação, tecla, modo, opacidade, indicador na HUD, som opcional de início/fim e padrões. O slider de opacidade fica desabilitado quando não se aplica. Desative **Ativar revelação temporária** para desligar completamente a função. Ela só produz efeito com o mod ativo e modo principal diferente de NORMAL.

O estado atual da tecla registrada é consultado, com verificação nativa adicional contra eventos de soltura perdidos. Abrir menu/chat, perder foco, desconectar, trocar de mundo ou desativar o mod encerra a sobrescrita. A renderização também verifica soltura, foco e telas. A movimentação não é interrompida. As notificações de revelação começam desligadas para evitar poluição no chat a cada uso.

## Atalhos padrão

| Tecla | Funcionalidade |
|---|---|
| Right Shift | Abrir interface gráfica |
| H | Ativar ou desativar a parte visual |
| J | Alternar modo principal |
| Left Alt, manter pressionada | Revelar aliados temporariamente |
| Sem atribuição | Atualizar identificação |
| Sem atribuição | Alternar HUD |
| Sem atribuição, manter pressionada | Suspender proteção de combate (opcional) |

Todos os sete atalhos são configuráveis. Use **Atalhos** ou **Opções → Controles → HideClanBySemi** no Minecraft. Remova ou remapeie conflitos nos controles dos mods envolvidos; o aviso não resolve o conflito sozinho. O arquivo nativo `options.txt` continua sendo a fonte principal dos atalhos.

## HUD e feedback local

A HUD opcional pode exibir nome/estado ON-OFF, modo, tag, quantidade de aliados elegíveis, jogadores carregados afetados, perfil e revelação. Cada informação é independente. Altere posição, arraste no editor, configure escala/opacidade/cores do texto e fundo, habilite fundo/borda e limite a exibição ao estado ativo ou à revelação. F1 oculta a HUD normal. Cores hexadecimais definem RGB; a opacidade da HUD define o alfa final.

O contador de afetados inclui TRANSPARENT/CUSTOM, não apenas ocultação completa, e considera somente entidades carregadas no cliente. A detecção pode incluir outros jogadores online presentes no TAB.

As opções avançadas oferecem notificação discreta na tela, chat **local** ou nenhuma notificação visual, com controles por evento e som opcional. Os eventos incluem ativação/desativação, modo, tag descoberta, falta de informações, perfil e início/fim da revelação. Há limitação de repetições. Nenhuma mensagem ou comando é enviado ao servidor.

## Configurações e perfis

Todos os caminhos abaixo são relativos ao diretório da instalação do jogo:

```text
config/hideclanbysemi/
├── config.json                   # versão do formato, perfil ativo e associações
├── profiles/
│   ├── default.json
│   └── <profile-id>.json          # dados independentes do perfil
├── .legacy-migration-v1.json      # somente após migração antiga bem-sucedida
├── export.json                   # criado pela ação Exportar
└── import.json                   # fornecido pelo usuário para Importar
```

Cada perfil possui detecção, listas, visualização, distância, revelação, proteção de combate, HUD, notificações e preferências avançadas. A associação utiliza o endereço exato da conexão em minúsculas, incluindo a porta quando presente. `singleplayer` representa mundos locais. A seleção ocorre na conexão, não a cada troca de dimensão.

**Exportar para config/hideclanbysemi/export.json** grava o perfil atual. Faça backup de uma exportação anterior antes de exportar novamente. Para importar um perfil exportado, coloque-o em `config/hideclanbysemi/import.json` e selecione a ação Importar; ela cria um perfil novo. Não há seletor externo de arquivos. O perfil padrão é protegido contra exclusão. Configure pela GUI em vez de editar JSON.

As configurações usam JSON v1, validação, limites de valores, arquivos temporários, flush e substituição atômica quando suportada. Arquivos ativos inválidos/de formato futuro são copiados como `.invalid-<instante>` antes da recuperação. Erros de gravação aparecem na interface. Para backups manuais, feche o jogo e copie o diretório completo e o `options.txt` nativo.

A ativação é um estado da sessão: uma nova sessão começa desativada. É necessário habilitar explicitamente **Ativar automaticamente ao conectar**, que começa desligado. **Desativar ao desconectar** começa ligado.

## Comandos client-side

A GUI é a interface principal. Todos os comandos abaixo são registrados localmente pelo Fabric. Os argumentos/exemplos são nicknames/tags ilustrativos, não dados pré-cadastrados.

| Comando / sintaxe | Argumentos | Descrição | Exemplo |
|---|---|---|---|
| `/hideclanbysemi` | Nenhum | Abrir configurações | `/hideclanbysemi` |
| `/hideclanbysemi toggle` | Nenhum | Alternar ativação | `/hideclanbysemi toggle` |
| `/hideclanbysemi add <player>` | Nickname real | Adicionar aliado manual, usando UUID se online | `/hideclanbysemi add Teammate` |
| `/hideclanbysemi remove <player>` | Nickname real | Remover aliado manual | `/hideclanbysemi remove Teammate` |
| `/hideclanbysemi exclude <player>` | Nickname real | Nunca ocultar esse jogador | `/hideclanbysemi exclude Teammate` |
| `/hideclanbysemi list` | Nenhum | Exibir aliados salvos localmente | `/hideclanbysemi list` |
| `/hideclanbysemi refresh` | Nenhum | Invalidar detecção para atualização | `/hideclanbysemi refresh` |
| `/hideclanbysemi tag <tag>` | Tag; aceita string entre aspas | Definir referência do próprio clã | `/hideclanbysemi tag ABC` |
| `/hideclanbysemi mode <mode>` | `normal`, `hidden`, `transparent`, `custom` | Selecionar modo principal | `/hideclanbysemi mode hidden` |
| `/hideclanbysemi hud` | Nenhum | Alternar HUD | `/hideclanbysemi hud` |
| `/hideclanbysemi debug` | Nenhum | Abrir diagnóstico | `/hideclanbysemi debug` |
| `/hideclanlula …` | Mesmos subcomandos/argumentos | Alias local antigo da nova árvore de comandos | `/hideclanlula toggle` |

Use a GUI para remover exceções. É necessário ativar **Modo de diagnóstico** para exibir os detalhes; `debug` abre a tela sem ativar o modo silenciosamente.

## Diagnóstico e desempenho

O diagnóstico começa desligado. Mostra servidor/perfil atual, tag/equipe/decorações/TAB local, fontes habilitadas, resultados/motivos/confiança por jogador, quantidades analisadas/em cache, horário, revelação, conflitos de teclas, regex inválida e distâncias contraditórias. **Copiar diagnóstico** copia o relatório exibido, incluindo nomes de jogadores e endereço do servidor, sem credenciais ou tokens de autenticação.

A detecção executa na thread do cliente em intervalo configurável, por padrão **20 ticks**, e é invalidada por atualizações de equipes/TAB/lista de jogadores e mudanças de configuração. Regex é compilada fora da renderização. O desenho consulta cache por UUID, sem I/O de arquivos, regex ou varredura completa do TAB por frame. Contadores da HUD atualizam por tick/detecção. Troca de mundo/desconexão limpa caches. A GUI reutiliza somente skins já solicitadas pelo vanilla; não inicia requisições adicionais. Não é declarado benchmark de FPS.

## Compatibilidade e limitações conhecidas

| Categoria | Situação |
|---|---|
| Destino | Cliente Fabric, Minecraft Java **1.20.1**, Java 17 |
| Compilação/testes | Resultados medidos em [VALIDATION.md](docs/VALIDATION.md) |
| GUI, renderização multiplayer, combate e alfa visual | Exigem as verificações manuais da matriz de validação; compilação não as valida |
| Sodium, Iris, Lithium e Mod Menu | Não testados; não obrigatórios; nenhuma integração confirmada |
| Forge / NeoForge / outras versões do Minecraft | Nenhum artefato ou validação de compatibilidade fornecido |
| Diferença conhecida de versão | O JAR anterior para Minecraft 1.20.2 não é o artefato para 1.20.1 |
| Mods antigo e novo juntos | Instalação não suportada; remova o JAR antigo |

A identificação automática depende integralmente dos dados normalmente expostos pelo servidor. Pode permanecer UNKNOWN/PROBABLE quando faltarem informações. Equipes usadas para ranks podem induzir sugestões incorretas, por isso o limiar padrão continua conservador.

A transparência aplica-se aos buffers vanilla suportados de entidades/itens. Nametags, sombras, brilho de encantamento e outros formatos de vértices mantêm tratamento vanilla; não há garantia de alfa uniforme em todos os shaders/pipelines de terceiros. Recursos desenhados fora das cadeias interceptadas podem exigir trabalho específico de compatibilidade. NORMAL e HIDDEN continuam prioritários para estabilidade; TRANSPARENT não foi substituído por HIDDEN.

Partículas gerais/de poção, projéteis em voo e efeitos sem origem seguramente identificável não são filtrados. Não existem opções fictícias para esses recursos. Os idiomas são PT-BR e EN-US, selecionados pelo idioma do Minecraft; o mod não altera essa preferência global.

## Solução de problemas

| Sintoma | O que conferir |
|---|---|
| Minecraft não inicia / dependência ausente | Use Minecraft 1.20.1, Loader 0.15.11, API 0.92.2+1.20.1 e Java 17. Leia a primeira exceção relevante do log |
| Fabric API ou Loader incorretos | Confira versões completas dos JARs e perfil do launcher. API para 1.20.2 é incompatível com este destino |
| Java incorreto | Confira o runtime da instalação; Java 17 compatível fornecido pelo launcher é suficiente |
| Mod não carregado | Confira a pasta `mods` da instância e a entrada `hideclanbysemi` no log; não instale o JAR de fontes/desenvolvimento |
| GUI não abre | Entre em um mundo; confira Right Shift nos controles nativos. Tente `/hideclanbysemi` |
| Conflitos de teclas | Remapeie ou remova as associações conflitantes; consulte os avisos `⚠` |
| Detecção automática falha | Consulte os dados reais de TAB/equipe/nametag no diagnóstico. Configure sua tag real ou cadastre aliados |
| Sugestões incorretas | Mantenha CONFIRMED, revise exceções, ignore ranks do servidor ou desabilite a fonte inadequada |
| Aliados continuam visíveis | Ative o mod, selecione modo de ocultação e confira confiança, exceções, proximidade, distância, espectador e revelação pressionada |
| Transparência incorreta | Teste HIDDEN/NORMAL e reproduza sem shaders/outros mods visuais; registre as versões exatas |
| Revelação não funciona | Confira ativação, modo principal diferente de NORMAL, função habilitada, foco, menus fechados, aliados elegíveis e conflitos |
| Configuração corrompida | Preserve originais e backups `.invalid-*`. Use restaurações pela GUI quando possível; faça backup antes de mover arquivos danificados |
| Configuração antiga não migrou | Confira diretório da instalação, pasta antiga, log da migração e existência prévia de qualquer diretório novo |
| Dois mods instalados / conflitos | Remova o JAR antigo, use dependências corretas e teste sem mods opcionais, adicionando-os novamente um por vez |

Encontre `logs/latest.log`, `crash-reports/` e `config/hideclanbysemi/` no diretório da instalação ativa. Antes de compartilhar logs publicamente, remova dados pessoais, endereços privados de servidores, credenciais e tokens. Não envie pastas completas de configurações pessoais sem necessidade.

## Desenvolvimento e estrutura

| Componente de desenvolvimento | Versão |
|---|---|
| JDK | 17 |
| Gradle Wrapper | 8.7 |
| Fabric Loom | 1.6.12 |
| Yarn Mappings | 1.20.1+build.10, v2 |
| Fabric Loader / API | 0.15.11 / 0.92.2+1.20.1 |
| SpongePowered Mixin | 0.8.5, distribuição Fabric 0.13.3, fornecido pelo Loader |
| Gson | 2.10, fornecido pelo Minecraft |
| SLF4J API | 2.0.1, fornecido pelo Minecraft; logs locais de migração |
| JUnit Jupiter | 5.10.2, somente testes |

Use **JDK 17** e configure `JAVA_HOME` se necessário. A compilação não depende de arquivos privados da máquina, do diretório `.tools` ou de JARs locais. O Wrapper baixa Gradle/dependências no primeiro uso; essas conexões pertencem à ferramenta de build, não ao mod em execução.

Windows:

```bat
gradlew.bat clean test build
gradlew.bat test
gradlew.bat runClient
```

Linux/macOS:

```bash
chmod +x gradlew
./gradlew clean test build
./gradlew test
./gradlew runClient
```

O Wrapper POSIX utiliza LF e o Windows utiliza CRLF por meio de `.gitattributes`. O bit executável do `gradlew` é registrado no Git; em cópias locais sem metadados Git, use `chmod +x gradlew`, pois NTFS isoladamente não registra a permissão POSIX. A validação no Windows não representa execução comprovada em Linux/macOS.

A compilação gera:

- **Instalável, remapeado pelo Loom:** `build/libs/HideClanBySemi-1.0.0-mc1.20.1.jar`.
- **SHA-256:** mesmo nome seguido de `.sha256`, produzido pela tarefa `sha256` incluída em `build`.
- **Fontes:** `build/libs/HideClanBySemi-1.0.0-mc1.20.1-sources.jar`; não é instalável como mod.
- **JARs de desenvolvimento:** podem aparecer em subdiretórios de build; não os distribua como release.
- **Relatório HTML do JUnit:** `build/reports/tests/test/index.html`.

`dev.hideclanbysemi` contém `client`, `config`, `profile`, `combat`, `detection`/`detection.strategy`, `rendering`, `reveal`, `gui.components`/`gui.screen`, `hud`, `keybind`, `command`, `notification`, `diagnostic`, `mixin` e `util`. As regras de negócio continuam separadas da integração com o Minecraft. As versões principais ficam em `gradle.properties`; o projeto Gradle chama-se **HideClanBySemi**. Testes e fixtures não integram o JAR instalável. O repositório remoto é [Semi7708s/HideClansBySemi](https://github.com/Semi7708s/HideClansBySemi). Não há CI, Jenkins, automação de releases ou serviço de publicação configurado.

Referências técnicas oficiais: [artefato Fabric API](https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/0.92.2%2B1.20.1/), [artefato Yarn](https://maven.fabricmc.net/net/fabricmc/yarn/1.20.1%2Bbuild.10/) e [assinaturas Yarn 1.20.1](https://maven.fabricmc.net/docs/yarn-1.20.1%2Bbuild.10/). Resultados reais, alterações de API e verificações pendentes estão em [VALIDATION.md](docs/VALIDATION.md).

## Downloads e tipos de versão

A publicação no GitHub Releases está pendente. Acompanhe a [página de Releases](https://github.com/Semi7708s/HideClansBySemi/releases) do repositório [HideClansBySemi](https://github.com/Semi7708s/HideClansBySemi). Quando uma versão for publicada, confira **Minecraft 1.20.1**, **Fabric** e o nome completo do artefato antes de baixar.

- **Stable Releases:** versões explicitamente publicadas como estáveis após a validação declarada.
- **Pre-releases:** versões experimentais, com limitações descritas nas notas da versão.
- **Development Builds:** artefatos locais/em desenvolvimento; compilar com sucesso não os torna versões estáveis validadas.

`1.0.0` é a versão do projeto; isoladamente, não representa publicação pública nem validação funcional completa dentro do jogo.

## Integridade dos downloads

O SHA-256 permite detectar diferenças entre os bytes baixados e o arquivo publicado pelo proprietário. Compare o hash calculado completo com o arquivo `.sha256` da mesma release. Hash correspondente verifica bytes, mas não a identidade do publicador se ambos os arquivos vierem de fonte não confiável.

PowerShell:

```powershell
Get-FileHash .\HideClanBySemi-1.0.0-mc1.20.1.jar -Algorithm SHA256
```

Linux:

```bash
sha256sum HideClanBySemi-1.0.0-mc1.20.1.jar
```

macOS:

```bash
shasum -a 256 HideClanBySemi-1.0.0-mc1.20.1.jar
```

## Licença e créditos

**A licença do projeto ainda não foi escolhida.** Não é declarada concessão de licença ou condição de projeto open source. O proprietário deve decidir a licença antes da distribuição pública. Os avisos existentes do Gradle Wrapper e os identificadores/atribuições de terceiros foram preservados; as dependências mantêm suas respectivas licenças. Não foram inventados ou adicionados autores, colaboradores ou organizações aos créditos do projeto.
