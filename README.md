# Nova Meridiana — v1.1

**Sobreviva • Capítulo I** — RPG narrativo offline para Android. Projeto de Fundamentos do Desenvolvimento Mobile (UNINTER). História e símbolo fornecidos por Rafael Carvalho (@Offmember); assistência de IA na implementação e na revisão. A autoria e a utilização da IA devem ser declaradas no relatório real, conforme o roteiro da disciplina.

## Abrir e executar no Android Studio

1. Extraia o ZIP em uma pasta nova, mantendo a versão 1.0 como backup.
2. No Android Studio, use **File > Open** e selecione a pasta `NovaMeridiana` (não o ZIP nem a subpasta `app`).
3. Aguarde o Gradle Sync. São mantidos AGP 8.7.3, Kotlin 2.0.21, Gradle 8.9, Compose BOM 2024.10.01, SDK 35, JDK 17, minSdk 24 e targetSdk 34. A biblioteca de animação Compose da mesma BOM foi explicitada.
4. Se o Android Studio pedir o wrapper, execute `PREPARAR_PROJETO.bat` (Windows) ou, no terminal aberto na pasta do projeto, `powershell -ExecutionPolicy Bypass -File .\tools\setup-gradle.ps1`. O script baixa os três arquivos oficiais do wrapper 8.9; requer internet. Alternativamente, copie `gradlew`, `gradlew.bat` e `gradle/wrapper/gradle-wrapper.jar` da instalação funcional da v1.0, se existirem e forem da mesma versão. O ZIP inclui as configurações, mas não esses três arquivos oficiais (download indisponível no ambiente de geração).
5. Selecione a configuração `app` e o dispositivo virtual que já funciona. Clique em Run. Use **Settings > Build, Execution, Deployment > Build Tools > Gradle** para verificar o JDK apenas se houver erro.
6. Depois da sincronização, execute no terminal ` .\gradlew.bat assembleDebug testDebugUnitTest` (Windows, sem o espaço inicial) para compilar e rodar os testes JUnit.

## Fluxo

- Entrada animada com o símbolo enviado pelo autor; Home com Iniciar, Extra e Sair. Se houver personagem salvo, também aparece Continuar (ou Ver final).
- Criação de personagem: nome de 2 a 20 caracteres e classe Guerreiro, Mago ou Arqueiro. Campo inválido gera mensagem vermelha.
- Introdução em tela preta, com texto progressivo, som de teclado sintetizado e link que aparece apenas ao fim. O botão voltar do Android não pula a introdução.
- Três desafios com três alternativas cada. Uma escolha errada encerra a jornada, remove o personagem salvo e apresenta uma tela de derrota. É possível iniciar outra jornada a partir da Home.
- A escolha correta aumenta o XP (50, 125 e 225 acumulados). O nível permanece 1 até os três acertos; no final passa a 2. Sem moedas ou contador de missões.
- A última resposta correta conduz ao epílogo digitado e à tela de conclusão.
- Extra apresenta a mensagem fornecida pelo autor. O botão Sair é um easter egg: treme, muda para vermelho, recebe um corte e fica desabilitado durante a sessão. O Android continua permitindo sair normalmente pelo sistema.
- Rodapé centralizado: Ajudante: GPT 6-2 · v1.1. Paleta monocromática, com vermelho para erros, amarelo na vitória e azul-claro para XP.

## Persistência

SharedPreferences, arquivo privado `nova_meridiana`, chave `hero_v2`. Salva nome, classe, progresso e estado das duas narrativas. XP e nível são derivados do progresso. A escrita é confirmada com `commit()` antes de atualizar a interface. A campanha 1.1 não importa o progresso incompatível da v1.0 (`hero_v1`); a nova jornada começa do zero. O botão Home preserva o personagem enquanto a derrota remove o registro da nova campanha.

## Arquivos principais

- `MainActivity.kt`: interface Compose, estados, navegação, animações e áudio.
- `Game.kt`: regras e narrativa, validação, XP e serialização.
- `HeroStore.kt`: persistência Android.
- `app/src/main/res`: logo transparente, ícone de launcher e som original sintetizado.
- `GameTest.kt` e `tools/LogicChecks.kt`: testes da lógica.
- `docs/`: roteiro de testes manuais, wireframes atualizados e registro dos testes locais.

## Verificação

Os 26 testes independentes Kotlin/JVM foram executados e passaram nesta versão (ver `docs/testes-kotlin.txt`). Os testes Gradle/JUnit, a compilação completa Android, a reprodução do som, a aparência e a execução no emulador ainda precisam ser verificados. O ambiente de geração não dispõe do SDK Android, Gradle nem acesso ao download do wrapper. Não há capturas simuladas apresentadas como evidência de execução.

O relatório acadêmico anterior e as capturas v1.0 não devem ser usados como evidência da versão 1.1. Atualize o relatório após executar `docs/PASSO_A_PASSO.md`. O roteiro limita projetos que promovam violência: esta versão retrata uma situação fictícia e não gráfica de sobrevivência; a adequação temática cabe ao professor. Não apresenta instruções reais de combate.
