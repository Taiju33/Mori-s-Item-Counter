# Mori's Item Counter

[English](README.en.md) | **日本語**

メインハンドに持っているアイテムの総所持数を表示する、Minecraft Forge用のクライアントModです。建築中のブロック残量や、素材収集中の所持数を確認できます。

![石129個を2スタックと余り1個で表示する日本語HUD](docs/verification/hud-ja-jp.png)

## 対応環境

| 項目 | バージョン |
| --- | --- |
| Minecraft Java Edition | 1.21.11 |
| Minecraft Forge | 61.2.4でビルド・動作確認済み |
| Java | 21 |

クライアントに導入します。サーバーへの導入は不要です。このプロジェクトはForge用で、Fabric版は含まれていません。

## 機能

- メインハンドに持っているアイテムを取得します。
- インベントリ内の同じアイテムを集計します。
- アイコンとアイテム名を表示し、カスタム名も反映します。
- 総所持数を表示します。
- 総数を満スタック数と余りに換算します。
- 毎描画フレームで最新のクライアントインベントリから更新します。
- メインハンドが素手の場合は自動的に非表示にします。
- 日本語と英語に対応します。
- 変更可能なキーで表示を切り替え、再起動後も表示状態を維持します。

## ダウンロード・導入方法

**[GitHub ReleasesからJARファイルをダウンロード](https://github.com/Taiju33/Mori-s-Item-Counter/releases/latest)**

Modを利用する場合は、公開済みのJARファイルをダウンロードしてMinecraftに導入するだけで使用できます。リポジトリのクローンやビルドは不要です。

1. Minecraft 1.21.11にForge 61.2.4を導入します。
2. [GitHub Releases](https://github.com/Taiju33/Mori-s-Item-Counter/releases/latest)を開き、Minecraft 1.21.11に対応するリリースの**Assets**を展開します。
3. Assets内の`.jar`ファイルをダウンロードします。バージョン1.0.0の場合は`moris_item_counter-1.0.0.jar`です。
4. ダウンロードしたJARを、Forgeで使用するMinecraft環境の`mods`フォルダーにコピーします。
5. Forgeの起動構成でMinecraftを起動し、ワールドに入ります。アイテムを持つとカウンターが表示され、**Iキー**で表示を切り替えられます。

導入に使用するのは**Assets**内の`.jar`ファイルです。GitHubが表示する**Source code (zip)**・**Source code (tar.gz)**は開発用のソース一式です。ダウンロードしたJARは解凍せず、そのまま`mods`に配置してください。

## 使い方

アイテムをメインハンドに持つと、画面左上にカウンターを表示します。**Iキー**で表示・非表示を切り替えます。

キーは「**設定 → 操作設定 → キー割り当て → Mori's Item Counter → アイテムカウンターの表示切替**」から変更できます。

表示例（石130個、最大スタック数64の場合）:

```text
石
合計: 130個
2スタック + 2個
```

HUDはMinecraftの言語設定に従います。日本語・英語の翻訳を含み、その他の言語ではModの表示文言が英語にフォールバックします。

表示状態は`config/moris_item_counter-client.toml`の`hudVisible`に保存します。画面を開いている間、F1によるHUD非表示中、観戦中、死亡中もカウンターを非表示にします。チャット入力中にIキーを押しても表示状態は切り替わりません。

## スクリーンショット

![Mori's Item Counterで石129個を表示したゲーム内画面](Screenshots/Item-Counter.png)

## 集計ルール

| 項目 | 動作 |
| --- | --- |
| 集計するスロット | ホットバー、メインインベントリ、オフハンド、装備欄 |
| 同一アイテムの判定 | 同じアイテムIDを合算し、カスタム名・耐久値・エンチャントの違いは区別しません |
| 集計しない内容 | チェスト、エンダーチェスト、シュルカーボックスやバンドルの中身、クラフト欄、カーソルで持ち上げたアイテム |
| スタック表示 | 手持ちアイテムの最大スタック数を使った満スタック数と余りで、使用中のスロット数ではありません |
| 最大スタック数の違い | 16個スタック、スタック不可のアイテムにも対応します |
| 更新 | クライアントの最新インベントリを使用します。サーバー接続時はインベントリの同期内容に従います |

メインハンドのアイテムもインベントリに含まれるため、二重加算しません。収納アイテム自体は集計できますが、その中身は調べません。

## 開発者向け: ビルド・起動

Modの改修やソースからのビルドを行う場合は、Java 21を用意し、プロジェクトのルートフォルダーで実行してください。

Windows / PowerShell:

```powershell
.\gradlew.bat build
.\gradlew.bat runClient
```

macOS / Linux / Bash:

```bash
bash ./gradlew build
bash ./gradlew runClient
```

生成ファイル: `build/libs/moris_item_counter-1.0.0.jar`

`build`には集計の自動テストも含まれます。Windowsでテストだけを実行する場合:

```powershell
.\gradlew.bat verifyItemCounter
```

macOS・Linuxでは`bash ./gradlew verifyItemCounter`を使用してください。

実際のMinecraftインベントリを使い、二重加算防止、別アイテムの除外、オフハンド・装備欄、カスタム名・耐久値の違い、内容変更、素手、最大スタック数64・16・1、満杯のインベントリを検証します。

### ダウンロード用JARの公開

プロジェクトをビルドし、生成した`build/libs/moris_item_counter-1.0.0.jar`を[GitHub Release](https://github.com/Taiju33/Mori-s-Item-Counter/releases)の添付ファイルとして追加して、リリースを公開します。リリースノートには対応するMinecraft・Forgeのバージョンを記載してください。上記のダウンロードリンクは最新の公開済みリリースを指すため、利用者がダウンロードできるようJARを添付する必要があります。

## プロジェクト構成

```text
src/
├── main/
│   ├── java/com/mori/itemcounter/
│   │   ├── ItemCounterClient.java
│   │   ├── ItemCounterConfig.java
│   │   ├── hud/ItemCounterHud.java
│   │   └── service/ItemCountService.java
│   └── resources/
│       ├── META-INF/mods.toml
│       ├── pack.mcmeta
│       └── assets/moris_item_counter/
│           ├── icon.png
│           └── lang/
│               ├── en_us.json
│               └── ja_jp.json
└── test/java/com/mori/itemcounter/service/
    └── ItemCountServiceChecks.java
```

## 動作確認

2026年12月11日に、開発用クライアントのシングルプレイで確認しました。石130個からドロップ後の129個への更新、オフハンドの集計、素手での非表示、持ち替え、エンダーパール17個の「1スタック＋1個」への換算、日本語・英語表示、I・F1キーによる表示切替、チャット入力、再起動後の表示状態の維持を確認済みです。

詳細とスクリーンショットは[ゲーム内動作確認記録](docs/verification/README.md)を参照してください。マルチプレイ、他Modとの併用、実際のキー再割り当て、GUIスケール変更、死亡・観戦中の動作はゲーム内操作では未検証です。

追加の手動確認手順:

1. 石130個をホットバーとメインインベントリに分けて置き、石を選択します。合計130個・2スタック＋2個になることを確認します。
2. 石を設置・回収・ドロップして総数の更新を確認します。別のアイテムへ持ち替え、名前と総数が切り替わることも確認します。
3. 石をオフハンドへ移して総数が変わらないこと、チェストへ移すと減ることを確認します。
4. エンダーパール17個と剣2本を確認します。名前や耐久値が異なる同種アイテムも合算されることを確認します。
5. 素手・F1・メニュー・死亡・観戦で非表示になり、通常のプレイに戻ると表示されることを確認します。
6. Iキーでの切替、キー再割り当て、再起動後の状態保存を確認します。チャット入力で表示状態が変わらないことも確認します。
7. 言語をEnglish (US)・日本語に切り替え、HUD・キー割り当ての説明・切替メッセージを確認します。
8. GUIスケールとウィンドウサイズを変更し、長いアイテム名が表示可能な幅に収まることを確認します。

## ライセンス

本Modの独自コード・アセットは**All Rights Reserved**です。[LICENSE](LICENSE)を参照してください。Forge MDK由来のファイルには、それぞれのライセンスが適用されます。[LICENSE.txt](LICENSE.txt)を参照してください。
