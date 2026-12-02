# HideClanBySemi — validação e proteção de combate

[Guia principal em português](../README.md) · [English user guide](../README.en-US.md)

## Conclusão e escopo da evidência

**Implementação migrada e renomeada, compilação aprovada, 186 testes aprovados e inicialização do cliente observada. A validação funcional gráfica/multiplayer não está concluída.**

A referência foi o projeto existente HideClanLula para Minecraft 1.20.2, não uma recriação. Antes das alterações, `gradlew.bat clean test build` passou com **92 testes**. Foram identificados **41 arquivos Java de produção** e três classes de testes. O projeto não possuía `.git`, remote ou licença própria. Foi preservado um backup ZIP local em `.backups/`, incluindo fontes, Wrapper, build, documentação, JAR original e configurações/opções locais disponíveis. Essa pasta é privada e ignorada no versionamento.

A migração anterior estabeleceu 43 arquivos Java de produção e 120 testes. A versão atual, com Ally Attack Protection, tem **49 arquivos Java de produção** e oito classes de testes: preserva os 43 arquivos anteriores e adiciona cinco classes de combate e um Mixin. Há 66 novas execuções de testes, sem remover as 120 anteriores. A contagem de produção segue a convenção anterior, por arquivo Java; não conta separadamente enums, records e classes aninhadas.

Validação realizada em Windows, com JDK 17. Não foi executada compilação em Linux/macOS; scripts e caminhos foram preparados para essas plataformas.

## Ally Attack Protection — implementação atual

Foi adicionada proteção independente dos modos visuais e do Hold to Reveal, mantendo Minecraft 1.20.1, Java 17, versão 1.0.0 e as dependências anteriores. Nenhuma release foi publicada; o envio Git é feito separadamente por solicitação do proprietário, sem automação de publicação.

### Arquitetura e integração

| Componente novo | Responsabilidade |
|---|---|
| `combat/AttackProtectionMode` | NORMAL, BLOCK e PASSTHROUGH |
| `combat/CombatRules` | Decisão de proteger somente CONFIRMED, predicado que preserva os filtros vanilla e orçamento de alcance/obstáculos testável |
| `combat/ProtectionSuspensionManager` | Estado temporário por mundo/perfil, com exigência de soltura após mudança de contexto |
| `combat/CombatTargeting` | Raycast vanilla de blocos e entidades na mira, conferência da seleção original e filtragem de aliados |
| `combat/CombatProtectionManager` | Consulta ao cache/UUID/exceções, integração com controles e escolha entre ataque original e bloqueio |
| `mixin/CombatAttackMixin` | Interceptação exclusiva da chamada de ataque de entidade dentro de `doAttack()Z` |

Classes existentes modificadas: `HideClanBySemiClient`, `ModConfig`, `ConfigValidator`, `KeybindManager`, `HideClanBySemiScreen`, `HideClanBySemiHud`, `NotificationManager` e `DiagnosticManager`. Também foram atualizados a lista de Mixins, os dois recursos de idioma e o teste de empacotamento, que agora exige o novo Mixin sem deixar de exigir os seis originais.

`MinecraftClient.doAttack()Z`, a chamada concreta a `ClientPlayerInteractionManager.attackEntity(PlayerEntity,Entity)` e os algoritmos de `GameRenderer.updateTargetedEntity`/`ProjectileUtil.raycast` foram lidos nas fontes mapeadas de 1.20.1 antes da implementação. Os gates vanilla de cooldown, montaria e item permanecem antes do ponto interceptado. O caminho de blocos, a interação com botão direito, a mira persistente e o método de uso de itens não são interceptados.

- NORMAL/desativado encaminha a chamada original, sem raycast adicional.
- BLOCK não encaminha ataques primários contra CONFIRMED; não tenta outro alvo.
- PASSTHROUGH só refaz a seleção quando o alvo original é CONFIRMED. Usa a mesma direção, filtros vanilla de entidades, bounding boxes/margem originais e limite do primeiro bloco. A sobrevivência continua limitada à interseção de 3 blocos; segmentos/limites criativos preservam as regras vanilla. O broad phase expandido é uma consulta vanilla, sem mutação de hitboxes.
- Não há alvo permitido, câmera diferente do jogador, alcance não suportado, divergência do alvo original ou exceção de raycast: usa BLOCK. Uma falha excepcional gera um único aviso local, evitando logs por clique.
- Exceções, UNKNOWN, PROBABLE e conflitos de identificação seguem o caminho original. A proteção usa CONFIRMED mesmo quando o limiar visual aceita PROBABLE.
- A tecla de suspensão é o sétimo atalho nativo, inicialmente sem atribuição; a opção começa desligada. Menu/foco/mundo/perfil/toggle visual cancelam o estado e exigem uma nova pressão após soltura. O estado é consultado também no ataque, sem depender de um evento isolado.
- A nova seção `combat` pertence a cada perfil, participa de importação/exportação/duplicação e recebe padrões seguros quando ausente/nula/inválida. O formato v1 foi mantido. Os seis atalhos legados continuam migrando sem indexar o novo atalho como uma ação antiga.
- A nona aba preserva cores e componentes, com navegação paginada/rolável em alturas pequenas. Há modo, ativação, notificações, som, HUD, suspensão, acesso a perfis e reset confirmado. O indicador da HUD usa OFF/BLOCK/PASSTHROUGH/suspensão. Notificações e som são limitados a um por segundo por evento.

H continua controlando a parte visual; a proteção possui seu próprio ON/OFF. É possível proteger com a visualização desligada, ocultar sem proteger e utilizar ambas. O reset temporário ao alternar H não muda permanentemente a configuração de proteção.

### Limites da proteção

Somente o alvo primário de ataque corpo a corpo no fluxo vanilla é protegido. Não se impede varredura da espada, dano de área, projéteis, explosões ou cálculos do servidor. A animação vanilla do braço pode continuar quando o ataque direto foi bloqueado. Ataques permitidos continuam usando uma única chamada ao método original; não há temporizador, geração de cliques, alteração de cooldown, construção/reescrita de pacotes ou mudança da autoridade do servidor.

O destaque e alvo persistente da mira não são substituídos; PASSTHROUGH seleciona o destino apenas para o ataque em curso. Mods que alterem câmera, seleção de entidades ou o mesmo ponto de ataque podem causar fallback ou conflito de Mixins. Esses mods, Sodium, Iris, Lithium e Mod Menu não foram testados. O recurso só deve ser usado onde as regras do servidor permitirem; não há bypass de restrições ou anticheats.

### Cobertura automatizada nova

As 66 novas execuções incluem os três modos, aliados/inimigos/desconhecidos/prováveis/exceções, conflito produzido pelo detector real, UUID manual, independência dos quatro modos visuais e três de revelação, suspensão e restauração, mudança de modo durante suspensão, foco/menu/mundo/perfil/reset, configurações antigas, validação, persistência, perfis por servidor, importação/exportação, tradução de todos os controles, ausência/múltiplos alvos, filtros vanilla, limites de sobrevivência/criativo, obstáculos e entradas inválidas.

Os testes geométricos usam o `Box.raycast` do Minecraft e as regras de orçamento realmente utilizadas pelo runtime. Não simulam um World multiplayer nem provam comportamento gráfico/autoridade de servidor. A integração de `ProjectileUtil.raycast` com jogadores reais exige o roteiro manual abaixo.

### Cenários de combate para validação manual

**Checks reais desta atualização:** `runClient` iniciou Minecraft 1.20.1 e o novo Mixin sem erro observado. Foi criado um mundo local privado no modo criativo. O atalho H alternou a visualização ON/OFF e foi restaurado para OFF. O comando client-side `/hideclanbysemi` abriu a GUI em inglês; os nove botões de abas estavam visíveis na resolução da janela de teste (856×512, incluindo borda). A aba Combat Protection abriu; foram acionados o botão de ativação, o seletor NORMAL → BLOCK, a rolagem e o indicador da HUD. Ao fechar a GUI, foi observado `HideClanBySemi | OFF` junto de `Combat Protection: BLOCK`. Isso comprova esses controles e a independência do estado exibido, não o bloqueio de dano contra jogadores reais.

O acionamento de Right Shift pela ferramenta não abriu a tela; não foi concluído se houve limitação na injeção da tecla modificadora direita. A abertura pelo comando funcionou. Nenhum remapeamento foi feito. Não foram acionados ataques contra aliados/inimigos, nem validados visualmente PASSTHROUGH, suspensão mantida, português, som, perfis por servidor ou resoluções pequenas. O proprietário solicitou interromper os testes manuais e manter o Minecraft aberto; os cenários abaixo ficam a cargo do teste manual posterior. Os dados desse mundo e suas preferências estão em `run/` e não integram o JAR ou o commit.

| Cenário | Resultado esperado | Status funcional em mundo com jogadores |
|---|---|---|
| NORMAL e aliado na mira | Ataque original | Não testado |
| BLOCK e aliado CONFIRMED | Ataque direto bloqueado | Não testado |
| BLOCK e inimigo/desconhecido | Ataque original | Não testado |
| PASSTHROUGH e aliado isolado | Não atacar o aliado; fallback BLOCK | Não testado |
| PASSTHROUGH, aliado e alvo atrás na mira | Primeiro alvo não protegido dentro dos limites | Não testado |
| Parede entre jogadores | Não selecionar através da parede | Não testado |
| Inimigo fora do alcance ou fora da mira | Não selecionar | Não testado |
| Vários aliados na mesma mira | Ignorar somente CONFIRMED; respeitar o próximo alvo vanilla permitido | Não testado |
| Proteção desativada | Comportamento original | Não testado |
| Suspensão pressionada/solta | Original enquanto suspenso; proteção restaurada ao soltar | Não testado |
| Aliado oculto / Hold to Reveal ativo | Proteção independente | Não testado |
| Exceção ou identificação ambígua | Comportamento original | Não testado |
| Reconexão, troca de mundo/perfil ou foco | Sem suspensão presa; nova pressão necessária | Não testado |

## Identidade e dependências efetivas

| Item | Versão / valor |
|---|---|
| Nome oficial / projeto Gradle | HideClanBySemi |
| Repositório GitHub | [Semi7708s/HideClansBySemi](https://github.com/Semi7708s/HideClansBySemi) |
| Mod ID | `hideclanbysemi` |
| Pacote raiz | `dev.hideclanbysemi` |
| Versão do mod | 1.0.0 |
| Minecraft | **1.20.1**, exatamente |
| Java | 17; bytecode major 61 confirmado no JAR |
| Fabric Loader | 0.15.11; mínimo declarado e versão usada na validação |
| Fabric API | 0.92.2+1.20.1 |
| Fabric Loom | 1.6.12 |
| Yarn Mappings | 1.20.1+build.10, v2 |
| Gradle Wrapper | 8.7 |
| SpongePowered Mixin | 0.8.5, distribuição Fabric `0.13.3+mixin.0.8.5`, fornecida pelo Loader |
| MixinExtras | 0.3.5, transitivo do Loader; nenhuma API nova dessa biblioteca foi utilizada |
| Gson | 2.10, fornecido pelo Minecraft |
| SLF4J API | 2.0.1, fornecido pelo Minecraft, para logs locais de migração |
| JUnit Jupiter | 5.10.2, somente testes |
| Ambiente | Exclusivamente client-side |

As versões Fabric API e Yarn foram verificadas no [Maven oficial do Fabric](https://maven.fabricmc.net/). As assinaturas foram consultadas na [documentação Yarn específica de 1.20.1](https://maven.fabricmc.net/docs/yarn-1.20.1%2Bbuild.10/) e confirmadas por `javap` no JAR mapeado. `genSources` foi executado para consultar o código mapeado do Minecraft. Loader, Loom e Wrapper foram conservados nas versões já utilizadas, depois recompilados e executados com o novo alvo.

Gson passou de 2.10.1, fornecido pelo Minecraft anterior, para 2.10, fornecido por 1.20.1. Não foi incluído um segundo Gson no mod. Não foram adicionadas dependências obrigatórias de outros mods, serviços remotos, CI ou publicação.

## Alterações técnicas

| Área | Diferença / solução |
|---|---|
| Minecraft/API/mappings | Dependências substituídas por 1.20.1, Fabric API 0.92.2+1.20.1 e Yarn 1.20.1+build.10; versões centralizadas em `gradle.properties` |
| Skins no TAB | 1.20.2 usa `PlayerListEntry.getSkinTextures(): SkinTextures`; 1.20.1 usa `getSkinTexture(): Identifier`. O Mixin de observação e o cache foram adaptados para `Identifier` |
| Cabeças na lista | O desenho passa o `Identifier` diretamente ao DrawContext, mantendo posição, dimensões e sobreposição da cabeça. A GUI continua sem iniciar pedidos de skins |
| Rolagem | `Element.mouseScrolled(double,double,double,double)` em 1.20.2 corresponde à assinatura de três argumentos em 1.20.1. O mesmo cálculo de rolagem foi preservado |
| Player/Living renderers | Assinaturas concretas de `render`, `renderLabelIfPresent`, `getRenderLayer` e invocação de `FeatureRenderer.render` verificadas. As regras, cancelamentos e redirecionamento foram mantidos |
| Armaduras e itens | Assinaturas de `HeldItemFeatureRenderer.renderItem` e `PlayerHeldItemFeatureRenderer.renderItem` confirmadas; interceptação dos dois preservada, inclusive o caminho específico da luneta |
| Sombras e fogo | Assinaturas reais de `EntityRenderDispatcher.renderShadow` e `renderFire` confirmadas; filtros seletivos mantidos |
| Transparência | Mesmo wrapper de VertexConsumer, multiplicação de alfa e conversão de buffers de entidades/itens suportados para RenderLayer translúcido. Não foi substituída por ocultação |
| RenderLayer | `MultiPhase.getPhases`, campo `texture` e `TextureBase.getId` confirmados; access widener preservado, renomeado e remapeado para intermediary |
| DrawContext/MatrixStack/HUD | APIs usadas continuam disponíveis; desenho, cores, espaçamentos, escala, editor e prioridades preservados |
| Eventos e detecção | Eventos de tick/ciclo/HUD/comandos e handlers `onTeam`, `onPlayerList`, `onPlayerRemove` verificados para a versão alvo |
| Scoreboard/TAB/texto | APIs de equipe, prefixo, sufixo e texto utilizadas pela detecção continuam disponíveis; nenhuma regra de confiança foi relaxada |
| Controles e som | Estado nativo, mouse, persistência, conflitos e polling mantidos. `UI_BUTTON_CLICK` continua uma RegistryEntry nesta versão; o acesso `.value()` foi preservado |
| Configurações | Formato JSON v1 mantido; migração por cópia antes do ProfileManager, sem transformação de dados de usuários |
| Artefato | Nome definido nas tarefas Loom; `build` inclui `sha256`, sem renomeação manual do JAR; tarefas de arquivo configuradas sem timestamps variáveis e com ordem reproduzível |

### Mixins

Os seis arquivos de Mixin anteriores foram preservados no novo pacote:

- `PlayerRendererMixin`: cancelamento HIDDEN, provider transparente e filtro de nametags.
- `LivingRendererMixin`: controle do modelo e dos FeatureRenderers no CUSTOM/NAMETAG_ONLY.
- `HeldItemMixin`: itens/escudos nas implementações base e específica do jogador.
- `DispatcherMixin`: sombras e fogo associados à entidade.
- `DetectionUpdatesMixin`: somente invalidação do cache ao final dos handlers relevantes; não altera pacotes.
- `PlayerListEntryMixin`: único alvo de Mixin com método alterado por diferença de API, de `getSkinTextures` para `getSkinTexture`.
- `CombatAttackMixin`, adicionado nesta etapa: redireciona somente a chamada a `ClientPlayerInteractionManager.attackEntity(PlayerEntity, Entity)` dentro de `MinecraftClient.doAttack()Z`, mantendo os checks vanilla anteriores e a continuação do método.

As assinaturas de renderização mantêm os descritores necessários de 1.20.1. A inicialização e a entrada em mundo local não exibiram erro de aplicação de Mixin; renderização e ataque com múltiplos jogadores ainda não foram exercitados. Isso é validação parcial da integração, não prova de todas as camadas em combate.

## Renomeação e inventário de arquivos

Pacotes/imports, classes com marca, namespaces, títulos, HUD, notificações, diagnóstico, traduções, categoria/IDs de teclas, comandos, grupo e nome Gradle, metadados e artefatos foram atualizados. Identificadores de terceiros e avisos do Gradle Wrapper não foram alterados.

| Tipo | Arquivos / caminhos |
|---|---|
| Criados | `src/main/java/dev/hideclanbysemi/config/LegacyConfigMigration.java`, `src/main/java/dev/hideclanbysemi/keybind/LegacyKeybindings.java` |
| Criados | `src/test/java/dev/hideclanbysemi/LegacyMigrationTest.java`, `src/test/java/dev/hideclanbysemi/IdentityResourcesTest.java` |
| Criados | `README.pt-BR.md`, `.gitattributes` |
| Build modificado | `build.gradle`, `gradle.properties`, `settings.gradle` |
| Higiene modificada | `.gitignore`; diretórios pessoais/build/cache ignorados, sem ignorar o pacote Java `config` |
| Documentação reescrita | `README.md`, `docs/VALIDATION.md` |
| Fontes migradas | Todos os 41 arquivos originais de `src/main/java/dev/hideclanlula/` para `src/main/java/dev/hideclanbysemi/` |
| Classes com nome alterado | `HideClanLulaClient` → `HideClanBySemiClient`, `HideClanLulaScreen` → `HideClanBySemiScreen`, `HideClanLulaHud` → `HideClanBySemiHud` |
| Testes migrados | `DetectionTest.java`, `PersistenceTest.java`, `VisibilityTest.java` para `dev.hideclanbysemi`, preservando os 92 comportamentos testados |
| Recursos migrados | `assets/hideclanlula/lang/{en_us,pt_br}.json` → `assets/hideclanbysemi/lang/{en_us,pt_br}.json` |
| Metadados modificados | `src/main/resources/fabric.mod.json` |
| Recursos renomeados | `hideclanlula.mixins.json` e `hideclanlula.accesswidener` → `hideclanbysemi.mixins.json` e `hideclanbysemi.accesswidener` |
| Wrapper preservado | `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`, `gradle-wrapper.properties`; distribuição permanece 8.7; finais de linha de `gradlew.bat` normalizados para CRLF |
| Remoções | Caminhos antigos de fontes/recursos foram substituídos pelos novos; nenhuma funcionalidade ou classe original foi eliminada |

Inventário dos arquivos de produção atuais, relativo a `src/main/java/dev/hideclanbysemi/`:

| Pacote | Classes/arquivos |
|---|---|
| `client` | HideClanBySemiClient |
| `combat` | AttackProtectionMode, CombatRules, ProtectionSuspensionManager, CombatTargeting, CombatProtectionManager |
| `command` | ClientCommands |
| `config` | ConfigManager, ConfigValidator, ModConfig, **LegacyConfigMigration** |
| `detection` | ClanDetectionManager, DetectionCache, DetectionConfidence, DetectionEngine, DetectionResult, ManualAllyManager, PlayerSnapshot |
| `detection.strategy` | NametagDetector, PatternDetector, ScoreboardDetector, TabListDetector |
| `diagnostic` | DiagnosticManager |
| `gui.components` | ValueSlider |
| `gui.screen` | DiagnosticScreen, HideClanBySemiScreen, HudEditorScreen, PanelScreen, PlayerManagementScreen |
| `hud` | HideClanBySemiHud |
| `keybind` | KeybindManager, **LegacyKeybindings** |
| `mixin` | DetectionUpdatesMixin, DispatcherMixin, HeldItemMixin, LivingRendererMixin, PlayerListEntryMixin, PlayerRendererMixin, CombatAttackMixin |
| `notification` | NotificationManager |
| `profile` | ProfileManager |
| `rendering` | AlphaVertexConsumer, RenderManager, RenderMode, TransparentProvider, VisibilityController |
| `reveal` | RevealMode, TemporaryRevealManager |
| `util` | LocalSkinCache |

### Referências antigas intencionais

A busca por variações do nome anterior encontrou somente os usos permitidos na versão atual:

1. `LegacyConfigMigration.LEGACY_ID` para localizar a pasta antiga e registrar sua origem.
2. `LegacyKeybindings` para ler os IDs nativos anteriores.
3. Alias local `/hideclanlula`, redirecionando para a árvore de `/hideclanbysemi`.
4. Fixtures/testes que verificam migração e ausência dos recursos antigos.
5. Seções de transição, comparação histórica e diagnóstico de versões na documentação.

Não há pacote Java ou diretório de assets com o namespace antigo no JAR distribuível. A pasta física de trabalho permanece com o nome anterior por solicitação do proprietário; não é uma dependência do código.

## Migração de configurações

O auxiliar copia arquivos regulares sem alterar bytes, usa staging e publica somente uma árvore completa. Não sobrescreve uma configuração nova existente, inclusive diretório vazio ou destino já criado. Não mescla perfis, para não sobrescrever associações e decisões novas. O formato v1 não exige conversão estrutural.

Dados preservados: seções gerais, modos/opacidade, detecção/tag/regex/listas ignoradas, aliados/exceções/UUIDs, HUD e cores, distância/proximidade, revelação, notificações, opções avançadas, nomes/IDs dos perfis e associações a servidores. Arquivos auxiliares, importações e exportações também são copiados. Configurações corrompidas permanecem na origem e são recuperadas pelo carregador normal no destino, com backup. Falhas são capturadas e registradas sem abortar a inicialização.

Os atalhos são tratados separadamente, usando `options.txt`. Entradas novas vencem individualmente. Há backup nativo sem sobrescrita; teclas suportadas são aplicadas no evento de cliente iniciado, seguidas da gravação nativa. Não é registrado um segundo conjunto de atalhos antigos.

**Evidência de execução real:** no cliente de desenvolvimento 1.20.1, o log registrou `HideClanBySemi migrated 2 legacy files; 0 JSON files need normal recovery. Originals preserved.` O índice e o perfil legado disponíveis foram copiados. Os dois arquivos originais foram comparados byte a byte com o backup pré-migração e permaneceram idênticos. O marcador novo confirmou `files: 2` e `invalidJson: 0`. Isso valida esse caso real de migração; perfis personalizados e casos de falha adicionais foram exercitados nos testes unitários. Não houve teste manual de atalhos personalizados reais na janela.

## Testes automatizados e compilação

A referência inicial foi validada por `test` antes das alterações. A atualização passou por `test build` e pelo build final incremental com JDK 17, preservando o Minecraft aberto conforme solicitado. O comando completo de reprodução é:

```bat
gradlew.bat clean test build --console=plain
```

Resultado: **BUILD SUCCESSFUL**. Compilação Java, recursos, testes, access widener, JAR, remapeamento Loom, fontes e SHA-256 passaram.

| Classe JUnit | Execuções | Aprovadas | Falhas/erros | Ignoradas |
|---|---:|---:|---:|---:|
| DetectionTest, preservada | 43 | 43 | 0 | 0 |
| PersistenceTest, preservada | 22 | 22 | 0 | 0 |
| VisibilityTest, preservada | 27 | 27 | 0 | 0 |
| LegacyMigrationTest, nova | 19 | 19 | 0 | 0 |
| IdentityResourcesTest, nova | 9 | 9 | 0 | 0 |
| CombatProtectionTest, nova | 32 | 32 | 0 | 0 |
| ProtectionSuspensionTest, nova | 12 | 12 | 0 | 0 |
| CombatRaycastTest, nova | 22 | 22 | 0 | 0 |
| **Total** | **186** | **186** | **0** | **0** |

**92 originais + 28 da migração + 66 de proteção de combate = 186 execuções.** Casos parametrizados contam individualmente. Nenhum teste original foi removido, desabilitado ou teve seu comportamento esperado relaxado.

Os novos testes cobrem: ausência de legado; cópia integral das seções; preservação de bytes/UUIDs/perfis/associações; prioridade de diretório novo vazio, preenchido ou arquivo; não repetição; JSON e índice corrompidos; arquivos auxiliares; origem inválida; falha sem árvore parcial; seis atalhos antigos; backup nativo; prioridade individual de teclas novas; mouse; tecla sem atribuição; linhas inválidas; backup existente; metadados, entrypoint, sete Mixins (incluindo os seis originais), recursos, paridade de traduções, oito abas originais e modos, além da nona aba de combate em teste adicional, novos IDs e ausência do namespace antigo.

Os testes antigos continuam cobrindo formatos/normalização/ranks, estratégia/confiança/conflitos, UUIDs/exceções, cache, persistência/perfis/validação, ativação, prioridades, distância/proximidade, revelação, soltura, perda de foco, menus, desativação, desconexão e troca de mundo na lógica desacoplada. Esses resultados não equivalem a simulação de combate ou validação gráfica.

Relatório detalhado gerado localmente: `build/reports/tests/test/index.html`. XMLs: `build/test-results/test/`.

## Inicialização do cliente e logs

Foi executado `gradlew.bat runClient`. O log registrou:

- Minecraft **1.20.1**, Fabric Loader **0.15.11** e Fabric API **0.92.2+1.20.1**.
- Mod **hideclanbysemi 1.0.0**, Java **17**, Mixin **0.8.5** e compatibilidade Java 17.
- Migração local dos dois arquivos legados.
- Registro do renderizador Indigo, inicialização LWJGL **3.3.1**, recursos/atlases e engine de áudio.
- Janela de desenvolvimento identificada como **Minecraft 1.20.1** pela ferramenta de controle do computador.

Não foram observados erros de Mixin, dependência incompatível, namespace do mod ausente ou crash durante essa inicialização. Houve avisos de sons vanilla de goat horn ausentes e sampler `Sampler2` do shader vanilla `rendertype_entity_translucent_emissive`; esses avisos também haviam aparecido na referência anterior. Não são tratados como prova de correção de transparência ou feedback sonoro.

Na migração anterior a ferramenta recusou controlar a janela Java com **`Computer Use was not approved to use java`**; naquela etapa houve somente observação da inicialização. Nesta atualização o controle ficou disponível e foram realizados os checks locais descritos abaixo. Por solicitação do proprietário, os testes manuais foram encerrados e o cliente de desenvolvimento permaneceu aberto. Não é declarado encerramento normal de `runClient`, nem validação completa de combate multiplayer.

## Matriz de validação

| Funcionalidade | Status | Método de validação | Observações |
|---|---|---|---|
| Compilação/remapeamento 1.20.1/Java 17 | Aprovado | Wrapper, Loom e inspeção de major 61 | Não equivale a validação visual |
| Metadados/novo namespace/recursos | Aprovado | Testes e inspeção do JAR final | Assets, entrypoint, refmap, access widener e idiomas presentes |
| Identificação conservadora e conflitos | Aprovado | Regressão unitária | Integração com dados reais de vários servidores não testada |
| Aliados, UUIDs e exceções | Aprovado | Testes unitários de identificação/persistência/migração | Cadastro pela GUI não testado |
| Cache e invalidação em jogo | Parcialmente validado | Testes de cache, compilação e assinaturas dos handlers | Eventos reais de servidor pendentes |
| NORMAL/HIDDEN/TRANSPARENT/CUSTOM | Parcialmente validado | Regras unitárias, APIs verificadas e inicialização | Desenho dos jogadores/equipamentos não testado visualmente |
| Alfa, buffers e camadas seletivas | Parcialmente validado | Provider preservado e APIs/Mixins verificados | Sem screenshots, teste de shader ou múltiplos jogadores |
| Distância/proximidade | Parcialmente validado | Regras e fronteiras em testes | Medição visual em mundo pendente |
| Hold to Reveal e restauração | Parcialmente validado | Testes de prioridade e máquina de estados | Segurar/soltar no combate, foco e mouse reais pendentes |
| GUI com nove abas/identidade | Parcialmente validado | Inspeção real em inglês, abertura por comando e clique na nova aba | Nove botões visíveis; escalas/resoluções adicionais e português em jogo pendentes |
| Pesquisa/filtros/seleção múltipla | Não testado | Implementação preservada e compilada | Interação real pendente |
| Skins locais | Parcialmente validado | API/Mixin adaptados e verificados | Cabeças renderizadas sem novas requisições precisam de inspeção |
| Atalhos nativos e migração | Parcialmente validado | 19 testes de migração incluem casos nativos; código de registro preservado | Aplicação e conflitos reais na GUI pendentes |
| Configuração/perfis v1 | Aprovado | Testes de persistência/perfis/migração | Fluxo GUI e troca real entre servidores pendentes |
| Migração de configuração antiga | Aprovado | Testes de dados/falhas e caso real de dois arquivos com comparação de bytes | Novos diretórios sempre prevalecem, sem mesclagem |
| HUD e editor | Parcialmente validado | HUD real e indicador BLOCK observados com visual OFF | Editor, outros estados e escalas pendentes |
| Notificações e som de eventos | Não testado | Implementação preservada; engine de áudio iniciou | Eventos específicos não acionados |
| Comandos e alias antigo | Parcialmente validado | `/hideclanbysemi` abriu a GUI no mundo local | Demais comandos e alias pendentes |
| Diagnóstico/área de transferência | Não testado | Implementação preservada e compilada | Fluxo real e conteúdo copiado pendentes |
| Traduções PT-BR/EN-US | Parcialmente validado | Paridade de chaves e ausência de valores vazios testadas | Renderização/leitura no jogo pendentes |
| Inicialização do cliente | Aprovado | Log real, janela e entrada em mundo local | Sem teste multiplayer |
| Linux/macOS | Não testado | Inspeção de scripts, LF/CRLF e caminhos portáveis | Build real nesses sistemas pendente |
| Desempenho com muitos jogadores | Não testado | Preservação das estratégias de cache | Nenhum benchmark de CPU/RAM/FPS realizado |
| Sodium/Iris/Lithium/Mod Menu | Não testado | Nenhum desses mods instalado no teste | Sem dependência ou compatibilidade confirmada |
| Integridade do distribuível | Aprovado | Leitura das entradas, metadados e SHA-256 | Nenhum caminho pessoal, teste ou configuração de jogador no JAR |

## Comparação funcional

| Recurso | HideClanLula — 1.20.2 | HideClanBySemi — 1.20.1 | Situação |
|---|---|---|---|
| Detecção híbrida, tags/regex, confiança e conflitos | Implementados e cobertos por testes | Mesmas regras e limiar conservador | Preservados; servidores reais pendentes |
| Aliados/exceções/UUIDs/cache | Implementados | Mesmos dados e regras, com migração de diretório | Preservados e testados na lógica |
| Quatro modos e camadas | Implementados, sem validação visual completa | Mesmo desenho/interceptações, APIs confirmadas | Preservados; gráficos pendentes |
| Transparência | Provider com limites de pipelines | Mesmo provider e alfa configurável | Preservada, não convertida em ocultação; validação visual pendente |
| FULL/TRANSPARENT/NAMETAG_ONLY | Implementados | Mesma sobrescrita, tecla mantida e prioridades | Preservados; lógica aprovada, interação real pendente |
| Distância e proximidade | Implementadas | Mesmas fronteiras e prioridades | Preservadas; lógica aprovada |
| GUI/abas/listas/seleção | Implementadas | Mesmo layout/cores/componentes; nona aba e rolagem adaptada | Nova aba inspecionada em inglês; demais fluxos pendentes |
| Cabeças locais | Cache de SkinTextures | Cache de Identifier observado no getter vanilla | Adaptado sem adicionar requisições |
| Atalhos, conflitos e mouse | Sistema nativo | Mesmos recursos, IDs novos e leitura dos antigos | Preservados/adaptados; interação real pendente |
| HUD, som e notificações | Implementados | Controles preservados e indicador de combate adicionado | HUD BLOCK observado; eventos restantes pendentes |
| Perfis/importação/exportação | Implementados em JSON v1 | Mesmo formato e fluxos; migração segura anterior ao carregamento | Preservados e testados na lógica |
| Comandos | `/hideclanlula` | `/hideclanbysemi` e alias antigo | Preservados/adaptados; execução em jogo pendente |
| Diagnóstico/traduções | Implementados | Nome/versão atuais, PT-BR e EN-US preservados | Recursos testados; uso visual pendente |
| Automação externa/telemetria/servidor | Ausentes | Continuam ausentes | Nenhuma integração adicionada |

## Artefato distribuível

| Propriedade | Resultado verificado |
|---|---|
| Arquivo | `build/libs/HideClanBySemi-1.0.0-mc1.20.1.jar` |
| Tamanho | **141859 bytes** |
| SHA-256 | `cd1e126de0f5d582cc1e5ee45304d966f4ec418cfe2391f977ddf9ff6d4281dd` |
| Arquivo de checksum | `build/libs/HideClanBySemi-1.0.0-mc1.20.1.jar.sha256` |
| Nome interno / ID / versão | HideClanBySemi / hideclanbysemi / 1.0.0 |
| Minecraft / ambiente internos | 1.20.1 / client |
| Dependências declaradas | Loader `>=0.15.11`, API `>=0.92.2+1.20.1`, Java `>=17`, Minecraft exato |
| Entrypoint | `dev.hideclanbysemi.client.HideClanBySemiClient` |
| Mixins/refmap | `hideclanbysemi.mixins.json` e `HideClanBySemi-refmap.json`, ambos presentes |
| Access widener | `hideclanbysemi.accesswidener`, namespace final intermediary |
| Traduções | `assets/hideclanbysemi/lang/en_us.json` e `pt_br.json`, presentes |
| Leitura de integridade | 74 entradas de arquivo lidas integralmente, sem erro de descompressão |
| Conteúdo pessoal/obsoleto | Zero caminhos de configuração/opções/logs pessoais, testes, assets antigos ou classes do pacote antigo |

O hash calculado foi comparado com o arquivo gerado pelo build e coincidiu. O JAR de fontes tem sufixo `-sources.jar` e não é o distribuível. Não foram expostos caminhos pessoais na documentação pública, nem encontradas credenciais no código e nos arquivos de build inspecionados.

## Documentação e preparação para publicação

- `README.md` é o guia principal em português brasileiro; `README.pt-BR.md` mantém a mesma versão para preservar os links anteriores. `README.en-US.md` contém a versão completa em inglês. Os guias apresentam requisitos, instalação iniciante para três sistemas, atualização, migração, primeiro uso, todas as abas e recursos, comandos reais, limites, troubleshooting, compilação, downloads futuros, SHA-256 e licença pendente.
- Links oficiais do Launcher, Fabric Installer, Fabric API e Adoptium foram abertos e verificados. Links entre os documentos e recursos internos foram revisados. Não foi inventado um endereço de GitHub ou release.
- `.gitignore` exclui build/cache, execução local, configurações pessoais, logs, crash reports, backups, arquivos temporários, IDEs e padrões de credenciais, preservando fontes, recursos e Wrapper.
- `.gitattributes` estabelece LF para o wrapper POSIX/fontes e CRLF para o wrapper Windows. Os READMEs explicam `chmod +x gradlew` e o registro futuro do bit executável no Git quando criado no Windows.
- Na etapa de migração não houve publicação. Posteriormente, por solicitação do proprietário, o projeto foi preparado para envio ao remote `https://github.com/Semi7708s/HideClansBySemi.git`. Releases, Jenkins/GitHub Actions e automação de publicação continuam ausentes.
- A licença continua **pendente de decisão do proprietário**. Não foi adicionada licença ou atribuição de autoria, e não é declarado status open source.

## Roteiro manual pendente

1. Iniciar Fabric 1.20.1 com as versões indicadas e somente o mod/API. Entrar em mundo local e depois em servidor privado permitido.
2. Abrir a GUI com Right Shift; navegar pelas nove abas, rolar, editar campos, sliders e botões. Repetir em resoluções/escalas diferentes, PT-BR e EN-US.
3. Cadastrar jogadores reais: aliado manual, exceção e desconhecido. Conferir UUID, seleção múltipla, pesquisa/filtros/ordenação e razões no diagnóstico.
4. Testar scoreboard/TAB/nametags de servidores reais, ranks ignorados, tag manual, ambiguidades e confiança. Confirmar que desconhecidos/adversários permanecem visíveis.
5. Conferir NORMAL/HIDDEN/TRANSPARENT/CUSTOM com modelo, skin, armaduras/cabeça, itens, escudos, capa, elytra, nametag, sombra, flechas, fogo e outras camadas suportadas.
6. Conferir opacidade e brilho de equipamentos encantados; verificar limites de pipelines sem presumir alfa uniforme. Confirmar hitboxes/colisões/combate inalterados.
7. Manter/soltar Left Alt enquanto se movimenta e combate nos três modos de revelação. Alterar o modo principal durante a revelação e conferir restauração.
8. Testar perda de foco, chat/menus, desconexão, reconexão e troca de mundo/dimensão com a tecla mantida. Verificar ausência de estado preso.
9. Remapear teclado/mouse, remover atribuições, gerar conflitos e conferir persistência e bloqueio durante digitação. Exercitar uma migração real com teclas antigas personalizadas e novas coexistentes.
10. Conferir distância, proximidade parcial/total, fronteiras, prioridade da revelação e espectador.
11. Testar criação/renomeação/duplicação/exclusão de perfis, importação/exportação e seleção real em servidores diferentes. Conferir reinício e autoativação opcional.
12. Arrastar e personalizar a HUD; conferir contadores, F1, filtros, notificações e sons de eventos. Copiar o diagnóstico e verificar seu conteúdo.
13. Testar os comandos novos e o alias antigo na sessão de cliente, sem enviar comandos ao servidor.
14. Medir CPU/RAM/FPS com dezenas/centenas de jogadores antes de declarar ausência de regressão de desempenho mensurada.
15. Testar Sodium, Iris, Lithium e Mod Menu individualmente e depois em conjunto; registrar versões/resultados antes de declarar compatibilidade.
16. Executar o build em Linux/macOS e verificar o bit executável do wrapper no repositório.

## Como reproduzir a validação automatizada

Windows, JDK 17:

```bat
gradlew.bat clean test build
gradlew.bat runClient
```

Linux/macOS, comandos preparados mas não executados nesta validação:

```bash
chmod +x gradlew
./gradlew clean test build
./gradlew runClient
```

Para testar a migração manualmente, utilize uma instalação de teste com cópias de `config/hideclanlula/` e, quando necessário, `options.txt`. Guarde backups e confira a inexistência do diretório novo antes do caso de primeira migração. Execute outro caso com um diretório novo já existente para confirmar sua prioridade. Não use dados pessoais sem backup.

As limitações anteriores de partículas sem origem segura, shaders/pipelines e identificação dependente do servidor continuam válidas. As limitações novas de transição são a prioridade integral do diretório novo, a ausência de mesclagem e a necessidade de entradas antigas ainda disponíveis para recuperar teclas. Não há erro de compilação ou teste pendente; aprovação funcional completa, compatibilidade com mods opcionais, licença e publicação continuam pendentes.
