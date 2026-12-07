# InstaTube Patches

Patches para usar com o [Morphe](https://morphe.software) que transformam a aba **Shorts** do YouTube em **Instagram Reels**. É só tocar **3 vezes** na aba Shorts.

<p align="center">
  <img src="docs/fase1/1-reels-dentro-do-youtube.png" width="260" alt="Reels do Instagram dentro do YouTube">
  <img src="docs/fase1/4-volta-ao-shorts.png" width="260" alt="De volta ao Shorts do YouTube">
</p>

## O que faz

- **3 toques rápidos na aba Shorts** ligam ou desligam o modo Instagram. Os ícones trocam com uma animação e o celular vibra.
- No **modo Instagram**, as abas da barra do YouTube viram o Instagram:
  - **Início** → feed do Instagram
  - **Shorts** → **Reels**
  - **Inscrições** → **Conversas** (DMs)
  - **Você** → o seu perfil do Instagram
- **Criar** e **Notificações** continuam sendo do YouTube.
- **Duplo toque** num Reel curte o vídeo.
- O modo fica salvo: o app abre direto no feed do Instagram se você deixou nesse modo.
- No **modo Shorts**, o YouTube funciona exatamente como sempre.

O Instagram roda numa versão web (WebView) dentro do YouTube. O login é feito por você nessa tela; o patch não guarda nem manipula senha nenhuma.

## Como instalar

Você precisa do **Morphe Manager** e do **MicroG-RE** (o mesmo que o Morphe já pede para o login do Google).

1. No Morphe Manager, vá em **Fontes → + → Remoto** e cole:
   ```
   github.com/Vasconcelos39/InstaTube
   ```
2. Ligue o **modo Expert**: **Configurações → Expert mode**.
   - Isso é necessário porque o InstaTube precisa ser aplicado **junto** com os patches do Morphe (principalmente o de MicroG). No modo simples o Manager usa uma fonte só e o app não instala.
3. **Aplicativos → YouTube** → versão **21.30.216** (baixe o **APK**, não o "bundle").
4. Na lista de patches, deixe ligados os da aba **Morphe Patches** (como você já usa) e o **"InstaTube: Reels no lugar do Shorts"** na aba **InstaTube Patches**.
5. Toque em **Patch**. No aviso de fontes misturadas, escolha **Continuar mesmo assim** e depois **Instalar**.

As próximas versões aparecem no próprio Manager, como atualização da fonte.

## Limitações conhecidas

- É o **site** do Instagram, não o app. Algumas coisas não existem lá ou funcionam diferente; por exemplo, enviar fotos pelas Conversas ainda não funciona dentro do YouTube.
- O patch é feito para o **YouTube 21.30.216**. Em outras versões os pontos de encaixe podem mudar.
- Se o Instagram mudar o site, a parte visual (esconder a barra e o cabeçalho deles, o duplo toque) pode precisar de ajuste.

## Como funciona (para quem quer mexer)

- `patches/`: o patch, que se engancha na barra inferior do YouTube (`PivotBar`).
  - Avisa a extensão quando cada aba é criada.
  - No modo Instagram, engole o toque nas abas que viram Instagram.
- `extensions/extension/`: o código Java que roda dentro do YouTube.
  - O overlay com os WebViews do Instagram.
  - Os 3 toques, os ícones e a animação.
- `spike/`: o app de teste da Fase 0. O script que esconde a interface do Instagram fica em `spike/app/src/main/assets/instagram-chrome.js` e vira código Java com `node scripts/gerar-script-instagram.js`.
- Compilar: `./gradlew build buildAndroid`. Precisa de um token do GitHub com `read:packages` em `~/.gradle/gradle.properties` (`gpr.user` / `gpr.key`). O `buildAndroid` é o que gera o `.mpp` que o Manager do celular aceita.

## Licença e créditos

GPLv3 (ver [LICENSE](LICENSE) e [NOTICE](NOTICE)).

Os fingerprints da barra inferior foram adaptados do [Morphe Patches](https://github.com/MorpheApp/morphe-patches), que por sua vez vem do [ReVanced](https://github.com/ReVanced/revanced-patches). Este projeto é **compatível com o Morphe**, mas não é feito nem endossado pelo projeto Morphe, pelo YouTube/Google ou pelo Instagram/Meta.
