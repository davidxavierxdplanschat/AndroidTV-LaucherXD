# Como contribuir com o Launcher XD

Obrigado pelo interesse em ajudar o **Android TV Launcher XD**, o launcher gratuito e sem anúncios criado por David Xavier, pela XD Plans. Toda ajuda é bem-vinda: código, testes em TVs diferentes, relatos de problema, ideias e documentação.

## Antes de começar

- Leia o [README](README.md) para entender o projeto, o estado atual e como ele roda.
- Procure nas [issues](https://github.com/davidxavierxdplanschat/AndroidTV-LaucherXD/issues) se o que você quer fazer já não está sendo discutido.
- Para mudanças grandes, abra uma issue antes e conte a ideia. Assim ninguém trabalha à toa.

## Como rodar e testar

Você precisa de:

- JDK 17
- Android SDK Platform 35, Build-Tools 35.0.0 e Platform-Tools
- Uma Android TV (ou emulador de TV) com Android TV 8.0 (API 26) ou superior

Na raiz do repositório:

```bash
export ANDROID_HOME="$HOME/Android/Sdk"
export PATH="$ANDROID_HOME/platform-tools:$PATH"
./gradlew assembleDebug testDebugUnitTest lintDebug
```

O APK de depuração fica em `app/build/outputs/apk/debug/app-debug.apk`. Para instalar numa TV na mesma rede, use a depuração sem fio e o `adb install -r`, como o README detalha.

Antes de enviar sua contribuição, confirme que compila, que os testes passam e que o lint não apontou problema novo. Se testou numa TV de verdade, conte no PR qual modelo e qual versão do Android TV.

## Como enviar sua contribuição

1. Faça um fork do repositório e crie uma branch a partir da `main`, com nome curto e claro (ex.: `fix/foco-grade`, `feat/tema-claro`).
2. Faça a mudança em commits pequenos e focados.
3. Abra um pull request para a `main` explicando o que mudou, por quê e como você testou.
4. Se o PR resolve uma issue, cite o número dela na descrição.

## Padrão de commits

Use mensagens curtas, no imperativo e com prefixo do tipo de mudança:

- `feat:` recurso novo
- `fix:` correção de problema
- `docs:` documentação
- `refactor:` reorganização sem mudar comportamento
- `test:` testes

Exemplo: `fix: manter foco visível ao voltar dos recentes`

## Regras do projeto

- **Respeite direitos autorais.** Nada de conteúdo pirata, listas de IPTV, streams não autorizados, logos de emissoras ou imagens de terceiros sem direito de uso.
- **Sem anúncios e sem rastreamento.** O Launcher XD é gratuito, não exibe anúncios e não pede permissão de internet. Contribuições que mudem isso não serão aceitas.
- **Performance e segurança primeiro.** A tela inicial precisa ser rápida e leve; evite dependências pesadas sem necessidade clara.
- **Navegação só pelo controle remoto.** Tudo precisa funcionar com setas, OK, Voltar e Menu.
- Seja respeitoso nas issues e nos PRs. Discordar da ideia é ótimo; atacar a pessoa, não.

## Licença

Ao contribuir, você concorda que sua contribuição será licenciada sob a [licença MIT](LICENSE) do projeto.
