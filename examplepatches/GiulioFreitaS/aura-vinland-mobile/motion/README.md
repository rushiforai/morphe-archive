# AURA Launch Motion

A animação começa quando a tela principal do Spotify está pronta. Um reflexo dourado atravessa a Home enquanto o mini-player visível sobe alguns pixels. A duração é de 450 ms, com os controles disponíveis durante todo o efeito. A animação roda na abertura pelo ícone, uma vez por processo, e segue a preferência de animações do Android.

## Instalação no Morphe

Compatível com Spotify **9.2.4.2644**, build **148916300** (ARM64), Android 11 ou superior.

1. No Morphe, adicione o arquivo [aura-launch-motion-0.1.0.mpp](https://github.com/GiulioFreitaS/aura-vinland-mobile/releases/download/motion-v0.1.0/aura-launch-motion-0.1.0.mpp) em **Sources → Add → Select patch source files**. Você também pode adicionar [a fonte remota](https://raw.githubusercontent.com/GiulioFreitaS/aura-vinland-mobile/main/patches-bundle.json).
2. Abra **Settings → Advanced** e ative **Expert mode**. Selecione o Spotify e abra o APK ou APKM original compatível.
3. Selecione **AURA launch motion** junto com **Theme colors** da fonte Spicetify, para usar a abertura e o tema Vinland na mesma instalação.
4. Aplique os patches e instale pelo Morphe. Abra o Spotify pelo ícone para ver a animação.

## Build

Use Java 21, o compilador Kotlin 2.3.20, Android SDK Platform 36, Build Tools 36 e [Morphe Desktop 2.4.0](https://github.com/MorpheApp/morphe-desktop/releases/tag/v2.4.0).

```powershell
.\motion\Build.ps1 -JavaHome $jdk -KotlinHome $kotlinc -AndroidJar $androidJar -BuildTools $buildTools -MorpheDesktop $morpheJar
```

O pacote fica em `motion/dist/aura-launch-motion-0.1.0.mpp`.
