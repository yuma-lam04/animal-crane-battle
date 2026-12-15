package io.github.yuma_lam04.animalcrane.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;

/** 描画環境を使わずにサーバーを起動する。 */
public class GameServer {
    public static void main(String[] args) throws IOException {
        run(new BufferedReader(new InputStreamReader(System.in)), System.out);
    }

    static void run(BufferedReader input, PrintStream output) throws IOException {
        // 接続受付を実装するまでは、Enter または入力の終了を待つ。
        output.println("サーバーを起動しました。Enter で終了します。");
        input.readLine();
        output.println("サーバーを終了しました。");
    }
}
