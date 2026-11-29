# BrunoOS v0.1.0

Primeira versão experimental do BrunoOS: um launcher Android independente.

## O que já funciona
- Tela inicial escura com identidade BrunoOS.
- Lista de aplicativos que podem ser iniciados.
- Toque para abrir aplicativos.
- Foco visual para navegação por teclado/controle remoto.
- Declaração das categorias HOME e LEANBACK_LAUNCHER.

## Requisitos de compilação
- Android SDK 35
- JDK 17
- Gradle 8.9 ou compatível
- Android Gradle Plugin 8.7.3
- Kotlin 2.0.21

## Abrir no ambiente Android
1. Extraia o ZIP.
2. Abra a pasta BrunoOS como projeto Gradle.
3. Aguarde a sincronização e instalação das dependências.
4. Execute o módulo `app` em um dispositivo Android ou gere um APK debug.

## Testar no celular
Instale o APK debug gerado. Abra BrunoOS pela lista de aplicativos.
Para testar como tela inicial, pressione Home e escolha BrunoOS se o Android oferecer essa opção.
Você pode voltar ao launcher original nas configurações de aplicativos padrão.

## Observações
- Esta versão não substitui o Android nem altera firmware/bootloader.
- A lista de apps depende do que o Android permite consultar.
- Alguns apps de TV podem não estar instalados no celular e vice-versa.
- A aparência e navegação serão refinadas após o primeiro teste.
- O projetor ainda precisa ser identificado antes de qualquer instalação nele.


## Gerar APK automaticamente pelo GitHub (usando celular)
1. Crie um repositório novo no GitHub chamado `BrunoOS`.
2. Envie o conteúdo desta pasta para o repositório, mantendo a pasta `.github/workflows/android.yml`.
3. Abra a aba **Actions** do repositório.
4. Se aparecer uma solicitação para habilitar Actions, confirme.
5. Abra a execução **Build BrunoOS APK** e aguarde ficar verde.
6. Entre na execução concluída, abra **Artifacts** e baixe `BrunoOS-debug-apk`.
7. Extraia o ZIP do artifact; dentro estará `app-debug.apk`.

O APK gerado é de depuração (debug), adequado para testes pessoais. Não é uma versão assinada para publicação na Play Store.
