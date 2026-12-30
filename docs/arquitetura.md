# Arquitetura e privacidade

O módulo `core` contém regras Kotlin sem dependência do Android. O módulo `app` consulta o MediaStore, apresenta a interface em Compose e se conecta a um `MediaSessionService` com ExoPlayer. Favoritos e playlists são armazenados nas preferências privadas do aplicativo.

O acesso ao áudio usa `READ_MEDIA_AUDIO` no Android 13 ou superior e `READ_EXTERNAL_STORAGE` nas versões anteriores suportadas. A permissão é solicitada quando o usuário escolhe conceder acesso. Os nomes de pastas vêm do índice de mídia do Android; a visibilidade pode variar de acordo com a versão e com o armazenamento do aparelho.

A lista exibe o nome final da pasta e seu contexto imediato, adicionando níveis anteriores quando necessário para distinguir caminhos iguais. A origem da fila é guardada localmente e a faixa atual é destacada nas listas. Ao reabrir a tela enquanto o serviço de reprodução está ativo, o aplicativo retorna à origem; o botão "Ver origem" permite voltar a ela manualmente.

O aplicativo não declara permissão de internet, não inclui SDK de publicidade e não envia a biblioteca para um servidor. Preferências e playlists ficam no aparelho e são removidas ao desinstalar o aplicativo; a cópia automática pelo Android está desativada.

## Limitações e trabalho pendente

- O APK de teste foi compilado e teve abertura, permissão e reprodução verificadas em um emulador Android 15; ainda faltam testes em aparelhos físicos e de todas as funcionalidades.
- A seleção de pastas pelo seletor do sistema, incluindo pastas não indexadas pelo MediaStore, ainda não foi implementada.
- A fila e a posição não são restauradas após encerramento do processo. O temporizador de sono também ainda não está disponível.
- As capas de álbuns não são exibidas atualmente.
- Este documento descreve a intenção do código atual e não substitui a revisão de privacidade antes de distribuir uma versão real.