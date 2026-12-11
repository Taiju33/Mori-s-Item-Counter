# Mori's Item Counter

メインハンドに持っているアイテムの総所持数を画面左上にリアルタイム表示する、クライアント用Modです。
建築中のブロック残量や、素材収集中の所持数を確認できます。

## 対応環境

- Minecraft Java Edition **1.21.11**
- Minecraft Forge **61.2.4**（ビルド対象）
- Java **21**

既存のForge MDKを使用しています。Fabric版ではないため、`fabric.mod.json`は使用しません。
クライアントだけに導入します。サーバーへの導入は不要です。

## 使い方

1. アイテムをメインハンドに持つと、アイコン・アイテム名・総所持数・スタック換算数を表示します。
2. **Iキー**で表示を切り替えます。「設定 → 操作設定 → キー割り当て → Mori's Item Counter」から変更できます。
3. Minecraftの言語設定に応じて日本語・英語を切り替えます。他の言語では英語にフォールバックします。

表示例（石を130個所持、最大スタック数64の場合）:

```text
石
合計: 130個
2スタック + 2個
```

- 集計対象: ホットバー9枠、メインインベントリ27枠、オフハンド、装備欄。手持ち分を二重加算しません。
- 同じアイテムIDを合算します。名前・耐久値・エンチャントなどの違いは区別しません。
- チェスト、エンダーチェスト、シュルカーボックスやバンドルの中身、クラフト欄、カーソルで持ち上げたアイテムは対象外です。
- スタック表示は満スタック数と余りの換算です。実際に使用中のスロット数ではありません。16個スタック・スタック不可のアイテムにも対応します。
- 毎描画フレームでクライアントの最新インベントリを読み取ります。マルチプレイではサーバーから同期された内容を表示します。
- 素手、F1によるHUD非表示、画面を開いている間、死亡時、観戦中は非表示になります。
- 表示状態は `config/moris_item_counter-client.toml` の `hudVisible` に保存され、再起動後も維持されます。

## ビルド・起動（Windows / PowerShell）

```powershell
.\gradlew.bat build
.\gradlew.bat runClient
```

生成ファイル: `build/libs/moris_item_counter-1.0.0.jar`
Forgeを導入したMinecraft環境の `mods` フォルダーにコピーして起動します。

`build`には集計の自動テストも含まれます。個別に実行する場合は `.\gradlew.bat verifyItemCounter` を使用してください。
実際のMinecraftインベントリを使い、二重加算防止、別アイテムの除外、オフハンド、装備、名前・耐久値の違い、内容変更、素手、最大スタック数64・16・1、満杯のインベントリを検証します。
HUDの見た目やキー操作については、以下のゲーム内確認手順で確認してください。

## 構成

```text
src/main/
├── java/com/mori/itemcounter/
│   ├── ItemCounterClient.java
│   ├── ItemCounterConfig.java
│   ├── hud/ItemCounterHud.java
│   └── service/ItemCountService.java
└── resources/
    ├── META-INF/mods.toml
    ├── pack.mcmeta
    └── assets/moris_item_counter/
        ├── icon.png
        └── lang/
            ├── en_us.json
            └── ja_jp.json
```

## ゲーム内確認手順

2026-12-11に開発用クライアントで実行確認を行いました。結果と未検証の範囲、英語・日本語のスクリーンショットは[ゲーム内動作確認記録](docs/verification/README.md)を参照してください。

1. 石をホットバーに64個、別のホットバー枠に64個、メインインベントリに2個置き、石を選択します。合計130個・2スタック+2個になることを確認します。
2. 石を設置・回収・ドロップし、総数が追従することを確認します。別のアイテムへ持ち替え、名前と総数が切り替わることを確認します。
3. 石の一部をオフハンドへ移し、総数が変わらないことを確認します。チェストへ移した場合は減ることを確認します。
4. エンダーパール17個で1スタック+1個、剣2本で2スタック+0個になることを確認します。名前や耐久値が異なる同種アイテムも合算されることを確認します。
5. 素手・F1・観戦・死亡・メニュー表示で非表示になり、通常のプレイに戻ると表示されることを確認します。
6. Iキーで表示を切り替え、キー再割り当て・再起動後の状態保存も確認します。チャット入力中にIを打っても切り替わらないことを確認します。
7. 言語設定を日本語／English (US)に変更し、HUD・操作設定・切替メッセージが翻訳されることを確認します。
8. GUIスケールとウィンドウサイズを変更し、長いアイテム名が画面幅に収まることを確認します。

## English

A client-only Forge mod that shows the name, total inventory count, and stack equivalents of the item in your main hand. Press **I** to toggle the HUD; rebind it in Controls. Includes English and Japanese translations. Counts the hotbar, main inventory, offhand, and equipment by item ID, without counting nested containers. Requires Minecraft 1.21.11, Forge 61.2.4, and Java 21.

## ライセンス

本Modのコード・独自アセットは All Rights Reserved（`LICENSE`）。Forge MDK由来のライセンスは `LICENSE.txt` を参照してください。
