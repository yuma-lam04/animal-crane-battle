# システム構成

[README](../README.md) ｜ [ゲーム仕様](specification.md) ｜ [通信仕様](protocol.md)

## 現在の構成

Java 21 の Gradle マルチプロジェクトです。`client` と `server` はそれぞれ `common` に依存し、互いには依存しません。サーバーの起動とテストには jMonkeyEngine や 3D 素材を使いません。

| モジュール | 実装済み | 今後の役割 |
| --- | --- | --- |
| [client](../client/) | [GameClient](../client/src/main/java/io/github/yuma_lam04/animalcrane/client/GameClient.java) が jMonkeyEngine で起動確認画面を表示 | プレイヤーの入力を送り、受信した試合状態を描画 |
| [server](../server/) | [GameServer](../server/src/main/java/io/github/yuma_lam04/animalcrane/server/GameServer.java) が端末の入力を待ち、最初の改行または入力終了で停止 | 接続の受付、試合の更新、捕獲・得点・勝敗の判定と配信 |
| [common](../common/) | 共有パッケージを用意。通信処理は未実装 | [8 種類の命令](protocol.md) と Java のデータを相互変換 |

[GameServerTest](../server/src/test/java/io/github/yuma_lam04/animalcrane/server/GameServerTest.java) は `GameServer.run()` にテスト用の入力と出力先を渡します。端末を操作せずに、最初の改行で終了するか、表示内容と順序が正しいかを確認できます。

## 対戦時の処理の流れ（実装予定）

1試合の状態をサーバーが管理し、2台のクライアントはそれぞれの操作を送り、同じ判定結果を受け取ります。`common` は両端から呼び出す共有コードです。独立したプロセスとして起動するのはサーバーと各クライアントです。

```mermaid
sequenceDiagram
    participant A as 1P
    participant S as サーバー
    participant B as 2P
    S->>A: ASSIGN 1
    S->>B: ASSIGN 2
    S->>A: START 60
    S->>B: START 60
    B->>S: INPUT LOWER DOWN
    Note over S: 2P のフックを下げ、頭部との接触を判定
    S->>A: ANIMAL 7 GIRAFFE 355 415 L HOOKED 2
    S->>B: ANIMAL 7 GIRAFFE 355 415 L HOOKED 2
```

図は 2P が落下中のキリンを拾う場面の抜粋です。秒数と座標は説明用です。途中の通常移動や定期配信は省略しています。

1. **接続**　`GameServer` が接続ごとに `ClientConnection` を用意し、1P・2P を割り当てます。2人がそろったら `GameSession` を開始します。
2. **入力**　クライアントは操作の押下・解放を `ServerConnection` から送ります。`INPUT` にプレイヤー番号は含めず、サーバーが接続元から操作する台車を特定します。
3. **更新**　`GameSession` が一定間隔で試合を進めます。`Crane` は台車の位置、ワイヤーの長さ、揺れ、先端の位置を計算します。`Animal` は個体ごとの位置、頭部の判定範囲、状態、保持者、残り保持時間を管理します。
4. **判定**　`GameSession` が両方のフックと各個体の状態を照合し、捕獲・落下・再捕獲・回収を判定して、残り時間と得点を更新します。
5. **描画**　サーバーは両者に同じ更新を送ります。クライアントはプレイヤー番号と動物 ID を使って表示を更新し、試合終了時は `END` の最終得点と勝者を表示します。

## 同じ動物を2人が狙った場合

捕獲の対象は通常移動中と落下中の個体です。サーバーは動物が落ちるたびに、その個体の直前の保持者と落下開始時刻を記録します。再捕獲の判定は次の更新から始め、[再捕獲禁止時間](specification.md#落下と再捕獲)が過ぎるまで直前の保持者だけを判定から除きます。禁止時間はサーバー側で調整できるようにします。

サーバーは捕獲できるプレイヤーのフックの**先端**と動物の**頭部**を照合し、先に条件が成立した1人を保持者にします。

例えば ID 7 の保持者が 2P に決まれば、両方の画面に `HOOKED 2` を送ります。1P 側でも既存の ID 7 を 2P のフックに移します。保持中の個体を重ねて捕獲することはできません。同じ更新で両方の条件が成立したときの優先規則は [Issue #9](https://github.com/yuma-lam04/animal-crane-battle/issues/9) で決めます。

回収時には、サーバーが対象の個体を取り除き、その保持者の得点を1回だけ更新します。クライアントは `REMOVE` で表示を消し、`STATUS` で得点を更新します。画面外退出でも `REMOVE` を使うため、この命令だけで得点は増やしません。

## 座標の扱い

ゲーム内の判定と通信は左上原点で、右が X の正方向、下が Y の正方向です。`CRANE` のフック座標は捕獲判定に使った先端を表します。クライアントは表示サイズや描画側の座標系に合わせて変換し、モデルの先端がその位置に合うように描きます。
