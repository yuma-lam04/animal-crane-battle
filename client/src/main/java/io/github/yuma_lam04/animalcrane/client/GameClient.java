package io.github.yuma_lam04.animalcrane.client;

import com.jme3.app.SimpleApplication;
import com.jme3.font.BitmapText;
import com.jme3.math.ColorRGBA;
import com.jme3.system.AppSettings;

/** どうぶつクレーンバトルの描画ウィンドウを起動する。 */
public class GameClient extends SimpleApplication {
    public static void main(String[] args) {
        // 初回も設定ダイアログを挟まず、同じサイズで起動する。
        AppSettings settings = new AppSettings(true);
        settings.setTitle("どうぶつクレーンバトル");
        settings.setResolution(960, 540);
        settings.setFrameRate(60);
        settings.setAudioRenderer(null);

        GameClient client = new GameClient();
        client.setSettings(settings);
        client.setShowSettings(false);
        client.start();
    }

    @Override
    public void simpleInitApp() {
        // 固定視点のため、標準のカメラ操作を無効にする。Esc での終了は残す。
        flyCam.setEnabled(false);
        setDisplayFps(false);
        setDisplayStatView(false);
        viewPort.setBackgroundColor(new ColorRGBA(0.02f, 0.08f, 0.12f, 1f));

        // 自作素材の導入前でも描画を確認できるように標準フォントを使う。
        showCenteredText("Animal Crane Battle", 44, 315, ColorRGBA.White);
        showCenteredText("Press Esc to exit", 20, 245, new ColorRGBA(0.4f, 0.9f, 0.8f, 1f));
    }

    private void showCenteredText(String text, int size, int top, ColorRGBA color) {
        BitmapText label = new BitmapText(guiFont);
        label.setText(text);
        label.setSize(size);
        label.setColor(color);
        label.setLocalTranslation((cam.getWidth() - label.getLineWidth()) / 2f, top, 0);
        guiNode.attachChild(label);
    }
}
