# AL-SMILEPATCH

Android アプリ「ニコニコ動画」の各動作を良いものに変更するための [Morphe](https://morphe.software) パッチです。

Morphe にソースを追加するには:  
https://morphe.software/add-source?github=AioiLight/AL-SMILEPATCH  

## 免責事項

GPL ライセンスの通り、このプロジェクトの成果物は現状のまま提供され、いかなる正確性、完全性、安全性も保証できません。

また、パッチしたことによって生じた、いかなる損害 (ハードウェア・ソフトウェアの損害、アカウントの BAN や精神的なダメージなども含まれますが、これらに限定されません) に関しても責任を負いません。

※ このプロジェクトは、主に初期の開発にて Vibecoded されています。

## 機能一覧

- Add outline to comments - コメントに縁どりを追加します
- Adjustable max display comments - 画面に表示されるコメントの最大表示数を調整できるようにします
- Enable background play and PiP - ピクチャーインピクチャーをバックグラウンドで使えるようにします
- Force PiP mode - ホーム画面に戻った時などに、ピクチャーインピクチャーにします
- Hide Shorts section - 「ショート」を表示しないようにします
- Long press for 2x speed - 再生画面を長押ししたとき、倍速で再生するようにします
- Optimize comment rendering - 【試験的機能】コメントの描画処理の負荷を下げるような最適化を行います
- Show toast on startup - 起動時にトーストを表示して、パッチが当たっていることを確認できるようにします
- Smooth comment rendering - 流れるコメントの滑らかさを向上させます
- Swipe to fullscreen - 再生画面を上にスワイプして横画面にしたり、下にスワイプして縦画面に戻ったりできるようにします
- True black dark theme - ダークモードを真っ黒にします (有機 EL ディスプレイ向け)
- Use dynamic color accent - アクセントカラーとして端末のダイナミックカラー (Material You) を使用します

他にもあるかも……？

## 既知の問題

- 現時点では、「root 権限マウントモード」でのみの動作を確認しています。Firebase App Check による検証があるため、非 root 環境だとログイン周りに問題があります

## ビルド方法

```bash
./gradlew buildAndroid
# for Windows
.\gradlew.bat buildAndroid
```
