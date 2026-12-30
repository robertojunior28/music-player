# Zabumba Som

Reprodutor Android de arquivos de áudio do próprio aparelho, com navegação por pastas. O projeto está em desenvolvimento: o APK de teste foi compilado e passou por uma verificação inicial no emulador Android 15, mas ainda precisa ser validado em aparelhos físicos.

## Baixar no celular

[Baixar APK de teste](https://github.com/robertojunior28/music-player/releases/download/v1.0.2-beta.3/zabumba-som-debug.apk) ou consultar todas as [versões disponíveis](https://github.com/robertojunior28/music-player/releases). Abra o arquivo baixado no celular para instalá-lo; consulte o [guia de instalação](docs/apk.md) para mais detalhes.

O APK é uma versão de teste, não uma versão final assinada para distribuição. Atualizações geradas em compilações diferentes podem exigir desinstalar a versão anterior, apagando favoritos e playlists locais; os arquivos de música não são apagados.

## Funcionalidades implementadas

- Biblioteca local com busca por título, artista, álbum e pasta.
- Navegação por músicas, pastas identificadas pelo Android, artistas e álbuns.
- Destaque da faixa atual e botão para voltar à pasta, artista, álbum ou playlist de origem.
- Favoritos e playlists locais, incluindo renomeação e organização de faixas.
- Reprodução em segundo plano com Media3, controles de mídia, fila editável, reprodução aleatória e repetição.
- Tema claro ou escuro conforme o sistema.
- Sem anúncios, conta, serviços de streaming ou permissão de acesso à internet.

O aplicativo não inclui músicas e não altera nem exclui os arquivos originais. A disponibilidade de formatos depende dos decodificadores do aparelho. Nem todas as funcionalidades foram verificadas em dispositivo.

## Pré-requisitos

- JDK 17 ou 21.
- Android SDK com plataforma Android 16 (API 36) e ferramentas de build, instalados pelo [Android Studio](https://developer.android.com/studio) ou pelo SDK Manager, após aceitar as licenças do Google.
- Um aparelho Android 8 ou superior ou um emulador para testes.

No Windows, abra o projeto no Android Studio e instale os componentes solicitados. Caso o SDK não seja reconhecido, configure `ANDROID_HOME` ou informe o caminho do SDK em `local.properties`; esse arquivo não deve ser enviado ao Git.

Na pasta do projeto:

```powershell
.\gradlew.bat :core:test
.\gradlew.bat :app:assembleDebug
```

O primeiro comando testa as regras independentes do Android. O segundo gera o APK de teste em `app/build/outputs/apk/debug/app-debug.apk`, quando o SDK e os componentes necessários estiverem disponíveis. Para testes no aparelho, copie o arquivo gerado e siga [o guia de instalação](docs/apk.md).

## Documentação

- [Compilação, assinatura e instalação do APK](docs/apk.md)
- [Arquitetura, privacidade e limitações](docs/arquitetura.md)
- [Testes e verificação](docs/testes.md)
- [Anúncios futuros](docs/anuncios.md)

O identificador do aplicativo é `com.zabumbatech.musicplayer`. O nome Zabumba Som foi escolhido para o projeto; sua disponibilidade como marca não foi verificada.