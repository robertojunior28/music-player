# Testes e verificação

Execute `./gradlew.bat :core:test` no Windows para testar busca, formatação de duração e movimentação de itens, sem o SDK Android. Com o SDK configurado, execute também `./gradlew.bat :app:lintDebug :app:assembleDebug`.

Antes de distribuir, instale o APK e verifique em aparelhos ou emuladores com versões diferentes do Android:

1. Permissão concedida, negada, revogada e concedida novamente.
2. Biblioteca vazia, arquivos adicionados ou removidos e atualização manual.
3. Músicas com metadados ausentes, arquivos inacessíveis e formatos diferentes.
4. Navegação e busca por música, pasta, artista e álbum.
5. Favoritos, criação, renomeação, organização e exclusão de playlists sem excluir arquivos.
6. Reprodução, pausa, troca de faixa, fila, repetição, aleatório, interrupções e saída para fones.
7. Reprodução com a tela desligada, controles da notificação, reabertura e encerramento do app.
8. Tema claro e escuro, tamanhos de texto ampliados e leitor de tela.
9. Instalação e atualização do APK assinado sem perda de dados.

Verificação manual realizada em emulador Android 15: instalação, abertura, recusa e concessão de permissão de áudio, indexação de arquivo OGG, reprodução e reprodução em segundo plano. Também foram executados os testes do módulo `core`, a compilação do APK debug e o Android Lint. O Lint passou sem erros, com avisos de dependências e outras recomendações.

Na versão `1.0.1-beta.2`, o posicionamento do cabeçalho e do player e o contraste das barras do sistema foram verificados no emulador Android 15, em temas claro e escuro, com navegação por gestos e por três botões.

Na versão `1.0.2-beta.3`, foram testadas em emulador Android 15 pastas com nomes finais iguais, o destaque da faixa atual e o retorno à origem por pasta, artista e playlist, inclusive ao reabrir a tela durante a reprodução. As regras para mudança de faixa e remoção de playlists também têm testes no módulo `core`.

Ainda não há testes instrumentados nem execução em aparelho físico. Os testes do módulo `core` não verificam o comportamento do sistema Android; os demais itens desta lista continuam pendentes de validação.