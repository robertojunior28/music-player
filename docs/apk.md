# Gerar e instalar o APK

## APK de teste

1. Instale o Android Studio e, pelo SDK Manager, a plataforma Android 16/API 36 e as ferramentas de build. Leia e aceite as licenças aplicáveis diretamente no instalador.
2. Abra este projeto no Android Studio e aguarde a sincronização do Gradle.
3. Execute `./gradlew.bat :app:assembleDebug` no Windows ou `bash ./gradlew :app:assembleDebug` no Linux/macOS.
4. Localize `app/build/outputs/apk/debug/app-debug.apk`.
5. Transfira o arquivo ao celular por um meio confiável e abra-o. Quando solicitado, autorize a instalação de aplicativos desconhecidos apenas para o aplicativo usado para abrir o arquivo. Após instalar, desative novamente essa permissão.
6. Abra o Zabumba Som e conceda o acesso a arquivos de áudio para listar as músicas.

O APK debug usa uma chave de teste criada localmente. Ele serve para desenvolvimento e não deve ser tratado como versão final de distribuição. A instalação poderá ser avaliada pelo Play Protect; não é necessário desativá-lo.

## APK para distribuição

1. No Android Studio, selecione **Build > Generate Signed Bundle / APK > APK**.
2. Crie ou selecione uma chave de assinatura de produção e guarde o arquivo de chave, a senha e uma cópia de segurança em local seguro, fora do repositório. Não envie senhas para o assistente nem armazene a chave no Git.
3. Selecione a variante `release` e conclua a geração. A localização do APK aparecerá no Android Studio.
4. Verifique a assinatura com a ferramenta `apksigner` do Android SDK e teste a instalação e a reprodução em aparelhos reais antes de distribuí-lo.
5. Use o mesmo identificador e uma assinatura compatível em todas as atualizações. Um APK assinado com outra chave geralmente não atualiza a versão existente; desinstalar pode apagar os favoritos e playlists locais.

Gerar um APK não exige publicar na Play Store. Dependendo do canal de distribuição, da região e do aparelho, poderão existir regras de verificação de desenvolvedor Android. Consulte a [documentação oficial](https://developer.android.com/developer-verification/).

## Publicação opcional na Play Store

Caso decida usar a loja no futuro, confirme os requisitos vigentes, prepare o Android App Bundle assinado, configure a conta e as declarações de conteúdo, privacidade e segurança de dados, crie as imagens da loja e faça os testes exigidos antes de enviar para análise. Algumas contas pessoais precisam de teste fechado com participantes por um período mínimo. Veja [os requisitos de teste do Google](https://support.google.com/googleplay/android-developer/answer/14151465).