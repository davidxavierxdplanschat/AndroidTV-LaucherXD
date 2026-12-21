![Android TV Launcher XD](docs/banner-launcher-xd.webp)

# Android TV Launcher XD

Launcher para **Android TV** criado por **David Xavier**, pela **XD Plans**.

## Sobre o projeto

O Launcher XD é uma tela inicial própria para Android TV: rápida, profissional e navegável só pelo controle remoto, com a identidade da XD Plans (fundo escuro e vermelho). Nasceu para rodar na Artemis, a Philips 4K Android TV do David, e evoluir como produto.

## Tecnologia

- **Kotlin** como linguagem principal do aplicativo Android
- **Jetpack Compose for TV** (`tv-material` / `tv-foundation`) para a interface feita para TV e controle remoto
- A base do David e da XD Plans é **JavaScript, sempre JavaScript**: anos de sites, lojas virtuais, aplicativos e sistemas com React, Next.js, TypeScript e Node.js. Este projeto leva essa mesma obsessão por performance e segurança para dentro da TV, falando a linguagem nativa dela.

## Quem é David Xavier

David Xavier é o criador da **XD Plans**, que desenvolve sites profissionais, lojas virtuais, aplicativos e sistemas sob medida para clientes de São Paulo e Grande SP. Começou em tecnologia aos nove anos, por curiosidade; foi técnico em informática aos 14, professor aos 18 e, aos 19, fundou a empresa que construiu o site da Suzuki Motos do Brasil. Hoje, com mais de dez anos de programação, constrói produtos próprios e para clientes com um princípio simples: **o código e o conteúdo pertencem ao cliente**.

- Site: https://www.xdplans.com.br
- Portfólio: https://david-xavier-portfolio.vercel.app

## Estado atual

A versão 1.0 de depuração foi compilada, instalada e aberta na Artemis (Philips 4K). O Android confirmou a tela inicial em primeiro plano. Na Artemis, o Android exibiu a confirmação para definir o Launcher XD como app de início. A escolha final cabe ao usuário.

- Quando o XD ainda não é a tela inicial padrão, o app pergunta se você deseja defini-lo. “Agora não” ou Voltar no convite guarda a preferência localmente e suspende novos convites automáticos. Em Configurações → Tela inicial padrão, consulte o estado e escolha Definir para tentar novamente.
- O app usa RoleManager com ROLE_HOME a partir do Android 10, quando disponível. Se o pedido não puder ser aberto, tenta os ajustes de tela inicial e de apps padrão. Se nenhuma tela abrir, exibe um aviso. Ao voltar, verifica a escolha real sem repetir o pedido imediatamente.
- Relógio de 24 horas, data em português e saudação por horário.
- Grade em ordem alfabética com favoritos primeiro. O PackageManager consulta entradas de TV e convencionais, uma por pacote, priorizando a de TV. Serviços sem tela de abertura e o próprio Launcher XD ficam fora da grade.
- Use as setas para navegar, OK para abrir e OK longo ou Menu para alternar favoritos. O foco recebe borda e ampliação.
- Buscar apps abre o teclado da TV. A busca ignora acentos e maiúsculas.
- A tela Cinema XD usa banners dos aplicativos instalados, com ícone e nome como alternativa. A primeira linha mostra favoritos ou, até você escolher o primeiro, cinco aplicativos. Abra **Todos os apps** para acessar a grade completa.
- A linha de recentes mostra até quatro aplicativos e reserva espaço para Todos os apps. Ocultar recentes preserva o histórico. Favoritos, histórico e preferências ficam no dispositivo.
- Configurações alterna a linha de recentes e o destaque vermelho XD ou azul e dá acesso aos ajustes do Android TV.
- Há uma inicial de reserva para ícones indisponíveis e mensagens para lista vazia e falha de abertura.

O mínimo é Android TV 8.0 (API 26), para usar java.time diretamente. O app declara consultas específicas no manifesto e dispensa QUERY_ALL_PACKAGES, acesso à internet e permissão de estatísticas de uso.

### Primeira abertura e atalhos

Primeiro, escolha o Launcher XD como tela inicial. Depois, em **Início e atalhos**, confira para onde o Android encaminha HOME. Em alguns modelos, o sistema registra a escolha do XD, mas continua abrindo o Google TV Home.

- **Abrir XD após o Google TV Home** solicita a abertura do XD quando o serviço detecta a tela inicial do Google TV. Isso inclui a abertura manual dessa tela. O Google TV pode aparecer brevemente. Ao ligar a TV, o recurso depende de o serviço já estar ativo e de a TV abrir a tela inicial. Retomar HDMI ou outro app não aciona essa opção.
- **Atalho extra no botão vermelho** abre a grade do XD e substitui a função original da tecla colorida. As outras teclas continuam disponíveis. Com o atalho ativo, o XD exibe uma dica temporária uma vez por instalação e mantém o lembrete no rodapé.

As duas opções começam desligadas. Para usar uma delas, marque Sim, escolha **Abrir Acessibilidade** e ative **Launcher XD · Início e atalhos** em Serviços. Volte e conclua. Você pode mudar as escolhas em Configurações → Início e atalhos ou em Configuração no próprio serviço. Para revogar o acesso, desative o serviço na TV.

Conforme a opção escolhida, o serviço recebe mudanças de janela do pacote do Google TV ou eventos de teclas. Ele verifica a atividade de início e a tecla PROG_RED sem ler o conteúdo das janelas, gravar eventos ou enviar dados. O launcher não exibe anúncios.

## Como rodar

### Compilar no Kubuntu

1. Instale o JDK com `sudo apt update && sudo apt install openjdk-17-jdk`. Abra a raiz do repositório no Android Studio e escolha JDK 17 em Settings → Build Tools → Gradle → Gradle JDK.
2. Em SDK Manager, instale Android SDK Platform 35, Build-Tools 35.0.0 e Platform-Tools. Sincronize o projeto. O Gradle Wrapper já vem no repositório.
3. Na raiz, execute os comandos abaixo. Ajuste o caminho se o SDK estiver em outra pasta.

```bash
export ANDROID_HOME="$HOME/Android/Sdk"
export PATH="$ANDROID_HOME/platform-tools:$PATH"
./gradlew assembleDebug testDebugUnitTest lintDebug
```

O APK fica em `app/build/outputs/apk/debug/app-debug.apk`. Para atualizar com `-r`, mantenha a mesma chave de depuração. Se a assinatura mudar, reinstalar após desinstalar remove as preferências locais.

### Instalar na Artemis por Wi-Fi

Com PC e TV na mesma rede, abra Sobre na TV e pressione OK sete vezes em Número da versão ou Compilação para liberar as opções do desenvolvedor. Ative Depuração sem fio e abra Parear dispositivo com código. Os nomes dos menus variam conforme o firmware.

```bash
IP=192.168.15.2
read -p "Porta de pareamento exibida na TV: " PAIR
adb pair "$IP:$PAIR"
# Digite o código quando solicitado. Confira a conexão automática.
adb devices -l
```

Se a Philips aparecer como `device`, use o identificador da primeira coluna, inclusive se terminar em `._adb-tls-connect._tcp`. Se não aparecer, volte à tela principal de Depuração sem fio e use a porta de **conexão** exibida ali.

```bash
read -p "Porta de conexão: " PORT
adb connect "$IP:$PORT"
adb devices -l
```

Escolha apenas a linha da Philips com estado `device`.

```bash
read -p "Identificador da TV: " TV
adb -s "$TV" install -r app/build/outputs/apk/debug/app-debug.apk
adb -s "$TV" shell am start -W -n br.com.xdplans.launcher/.MainActivity
adb -s "$TV" shell dumpsys activity activities | grep -E 'topResumedActivity|mResumedActivity'
```

Confira se aparece `br.com.xdplans.launcher/.MainActivity`. Navegue até a última linha, favorite e desfavorite, busque com o teclado, abra um app e volte. Confira recentes, destaque e persistência após reabrir. Desative a depuração sem fio ao terminar.

### Definir como tela inicial

Escolha “Sim, deixar como padrão” no convite ou use Configurações → Tela inicial padrão → Definir no Launcher XD. Confirme no Android e pressione o botão de início do controle para testar. Se aparecer o seletor, escolha Launcher XD e Sempre. Outra opção, quando disponível, é Configurações → Apps → Apps padrão → App de início. Para reverter, desligue a opção de abertura após o Google TV Home e escolha o launcher original no mesmo menu. Alguns firmwares Philips bloqueiam a troca. Nesse caso, abra o Launcher XD pela lista de apps e mantenha o launcher de fábrica habilitado.

## Contribua com o projeto

O Launcher XD é código aberto e gratuito, e a ajuda de outros programadores é muito bem-vinda para dar continuidade ao projeto: código, testes em TVs diferentes, relatos de problema e ideias.

- Leia o [guia de contribuição](CONTRIBUTING.md) para saber como rodar, testar e enviar sua melhoria.
- Veja o projeto apresentado na área de aplicativos gratuitos da XD Plans: https://www.xdplans.com.br/apps-gratuitos/launcher-xd
- Licença: [MIT](LICENSE)

---

Feito por David Xavier · XD Plans
