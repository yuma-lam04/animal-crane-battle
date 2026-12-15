# どうぶつクレーンバトル

2人がそれぞれクレーンを操作し、動物を巻き上げて得点を競う対戦ゲームです。もう1匹を狙うと重くなり、巻き上げている間に先に掛けた動物が落ちるかもしれません。中央では相手が落とした動物も拾えます。

**現在は開発基盤の段階です。** クライアントの描画、サーバーの単独起動、JUnit テストを確認できます。ネットワーク接続と対戦はまだ実装していません。

## 必要な環境

- JDK 21。PowerShell で `java -version` と `javac -version` の両方が 21 系になることを確認してください。
- 以下のクローン手順には Git が必要です。初回はインターネットに接続してください。同梱の Gradle Wrapper が Gradle を取得します。
- クライアントの起動にはデスクトップと OpenGL の描画環境が必要です。サーバーとテストには描画環境や 3D 素材は不要です。

## ビルドと起動

確認環境は Windows 11、JDK 21 です。以下のコマンドは PowerShell 用です。

### 1. ビルドする

```powershell
git clone https://github.com/yuma-lam04/animal-crane-battle.git
Set-Location animal-crane-battle
.\gradlew.bat clean build
```

すでにクローン済みの場合は `gradlew.bat` のあるフォルダで最後の行から実行してください。`BUILD SUCCESSFUL` と表示されればビルド完了です。

### 2. クライアントを起動する

```powershell
.\gradlew.bat :client:run
```

960 × 540 のウィンドウに「Animal Crane Battle」と「Press Esc to exit」が表示されます。Esc キーまたはウィンドウの閉じるボタンで終了します。

### 3. サーバーを起動する

```powershell
.\gradlew.bat :server:run
```

端末に「サーバーを起動しました。Enter で終了します。」と表示されます。Enter を押すと終了します。現在は標準入力を待つだけなので、クライアントとサーバーはどちらからでも単独で起動できます。

### 4. テスト結果を確認する

```powershell
.\gradlew.bat test --rerun-tasks --console=plain
Invoke-Item .\server\build\reports\tests\test\index.html
```

ビルド時に実行したテストを再実行し、結果をブラウザで開きます。現在のテストは `GameServerTest.stopsAfterFirstEnter()` の1件です。最初の改行でサーバーが終了し、起動・終了メッセージが順番に出ることを確認します。`client` と `common` の `NO-SOURCE` は、まだテストコードがないことを示します。

## 設計資料

| 資料 | 読みどころ |
| --- | --- |
| [ゲーム仕様](docs/specification.md) | 操作方法、捕獲と回収の違い、落下・再捕獲、勝敗 |
| [システム構成](docs/architecture.md) | 3 モジュールの役割と、2人が同じ動物を狙ったときの判定 |
| [通信仕様](docs/protocol.md) | 8 種類の命令と、1P が落としたキリンを 2P が回収する通信例 |
