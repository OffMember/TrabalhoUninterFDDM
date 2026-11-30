# Roteiro de testes no Android — v1.1

Os cenários abaixo são **pendentes de execução no emulador ou celular**. Registre os resultados reais; não reutilize prints da versão anterior. Se algum cenário falhar, copie o erro ou envie o print do Android Studio.

| Cenário | Resultado esperado | Resultado observado |
|---|---|---|
| Abrir o aplicativo | Logo animada e Home monocromática | Pendente |
| Iniciar | Tela de criação, três classes | Pendente |
| Salvar nome vazio | Erro vermelho; não avança | Pendente |
| Criar Rafael ou Ayla | Registro salvo, fade para preto | Pendente |
| Introdução | Digitação letra por letra e cliques de teclado; Continuar só no fim | Pendente |
| Voltar durante introdução | Não pula para o desafio | Pendente |
| Primeiro desafio, escolha correta | XP 50, nível 1 | Pendente |
| Voltar para Home | Personagem e XP 50 exibidos | Pendente |
| Fechar completamente (forçar parada nas configurações Android), reabrir | Home com mesmo nome/classe e XP 50; Continuar leva ao segundo desafio | Pendente |
| Segundo desafio, escolha correta | XP 125, nível 1 | Pendente |
| Terceiro desafio, escolha correta | XP 225, nível 2; fade e epílogo digitado | Pendente |
| Continuar após epílogo | Obrigado por jogar, Fim do capítulo 1 | Pendente |
| Voltar para Home | Progresso final preservado | Pendente |
| Escolher Iniciar com personagem salvo e cancelar | Personagem anterior preservado | Pendente |
| Errar em cada um dos três desafios em jornadas distintas | Derrota vermelha e mensagem correspondente; Home sem personagem; novo personagem obrigatório | Pendente |
| Extra | Mensagem do autor digitada; retorno à Home | Pendente |
| Sair | Trepidação, vermelho, traço e desativação; sistema Android continua funcional | Pendente |
| Ícone de launcher | Logo fornecida, com tratamento de forma dependente do launcher | Pendente |
| Tela pequena | Scroll disponível; todos os botões acessíveis | Pendente |

## Evidências para o relatório UNINTER

Salve capturas reais da Home, criação de personagem, validação inválida, introdução terminada, desafio, derrota, Home antes e depois da reabertura (mesmo personagem/XP), epílogo, final e Extra. No emulador, use o botão de câmera (Take Screenshot) na barra de ferramentas, ou o atalho de captura de tela do Windows. Armazene as imagens em `docs/evidencias/` com nomes descritivos. Não use o wireframe como captura real. Atualize as 12 seções do relatório institucional, a identificação, as dificuldades reais, os testes observados, o link do GitHub e a declaração de assistência de IA. Publique somente após conferir o README e a compilação. O APK não é exigido no roteiro da disciplina.

## Solução de problemas

Se a sincronização falhar, verifique se o SDK 35 está instalado, se o JDK 17 está disponível, se a internet está funcionando e se o wrapper foi preparado. Não altere versões antes de ler a mensagem de erro. Em caso de conflito com a instalação v1.0, o identificador do aplicativo é o mesmo e o versionCode subiu para 2. A chave de persistência é nova; o progresso antigo não é importado.
