# Monochrome Icon Patches

Patch universal para [Morphe](https://github.com/MorpheApp) que transforma o ícone
do app em uma versão monocromática preto e branco, no estilo dos ícones temáticos
do Material You: **fundo branco e desenho preto**.

[Adicionar como fonte no Morphe Manager](https://morphe.software/add-source?github=PedroStarkeAlexis/iconswap)

## O que o patch faz

O patch `Monochrome icon` é universal (funciona com qualquer app, sem depender de
pacote ou versão) e mexe apenas nos recursos do APK:

1. Lê o `AndroidManifest.xml` e coleta os ícones do app (`android:icon` e
   `android:roundIcon` da aplicação e das activities/activity-aliases com
   `android.intent.category.LAUNCHER`), resolvendo aliases de recursos em
   `res/values*` (como `<mipmap name="ic_launcher">@mipmap/adaptive</mipmap>`
   usados por apps com recursos ofuscados).
2. Para cada ícone adaptativo (`<adaptive-icon>`), usa a camada `<monochrome>` que
   já existe no app. Se o app não tiver camada monochrome, usa a camada
   `<foreground>` como silhueta.
3. Troca o `<background>` por branco opaco (`@android:color/white`).
4. Cria uma cópia preta do desenho (prefixo `morphe_monochrome_`) e aponta o
   `<foreground>` para ela:
   - vetor (`<vector>`) e bitmap XML: cópia com `android:tint="#FF000000"`;
   - PNG/WebP: wrapper `<bitmap android:src="..." android:tint="#FF000000"/>`;
   - `layer-list`, `shape`, `selector` etc.: cores reescritas para preto e
     referências internas convertidas recursivamente.
5. Mantém o `<monochrome>` original intacto, então quem usa ícones temáticos no
   launcher continua funcionando.

## Limitações

- Só funciona em apps com ícone adaptativo (Android 8+). Apps com apenas ícone
  PNG legado falham com uma mensagem clara (`No adaptive launcher icon ...`).
- Se o launcher estiver com "ícones temáticos" ativado, o Android ainda pode
  tingir o ícone com as cores do papel de parede; fora isso, fica branco e preto.
- O patch vem desmarcado por padrão (`default = false`), como todo patch universal.

## Compilar

Requer apenas JDK 17+ (testado com JDK 21). Não precisa do Android SDK.

```bash
./gradlew buildAndroid
```

O bundle é gerado em `patches/build/libs/patches-1.0.0.mpp`.

## Usar

- **Morphe Desktop / Manager (arquivo local):** carregue o `.mpp` gerado como
  bundle de patches e selecione o patch **Monochrome icon**.
- **Como fonte no Morphe Manager:** publique este repositório no GitHub (o
  workflow de release do template gera o `.mpp` e o `patches-list.json`) e
  adicione a URL do repositório como fonte de patches.

## Testado em

- Fossify Gallery 1.14.3 (19 ícones adaptativos, incluindo activity-aliases de cor)
- NewPipe 0.29.3 (camada monochrome raster, convertida via wrapper `<bitmap>`)
- Google Pixel Health (Thermometer) 1.0.700924790 (recursos ofuscados, variantes
  day/night)
- Google Photos 8.4.0.1038368332 (ícone do manifest apontando para alias em
  `values-v26/mipmaps.xml` e camada monochrome vetorial em `res/drawable`)
- APKs sintéticos: ícone adaptativo sem `<monochrome>`, monochrome em
  `layer-list` com vetor + shape inline, e ícone legado sem ícone adaptativo
  (erro esperado)

## Estrutura

- `patches/src/main/kotlin/app/monochrome/patches/MonochromeIconPatch.kt` — o patch.
- `patches/build.gradle.kts` — nome/descrição do bundle e tarefas de build.

## Licença

GPLv3 (ver `LICENSE`).
