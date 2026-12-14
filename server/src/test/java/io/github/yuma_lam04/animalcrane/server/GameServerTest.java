package io.github.yuma_lam04.animalcrane.server;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.util.List;
import org.junit.jupiter.api.Test;

class GameServerTest {
    @Test
    void stopsAfterFirstEnter() throws IOException {
        // 端末での Enter を改行で再現し、次の行を読み込まずに終了することを確かめる。
        BufferedReader input = new BufferedReader(new StringReader("\n次の行\n"));
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        GameServer.run(input, new PrintStream(output));

        assertEquals("次の行", input.readLine());
        assertEquals(List.of("サーバーを起動しました。Enter で終了します。", "サーバーを終了しました。"),
                output.toString().lines().toList());
    }
}
