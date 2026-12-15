package com.stremio.one;

import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.activity.ComponentActivity;
import androidx.activity.result.ActivityResultLauncher;

public class MainActivity extends ComponentActivity {
    private ActivityResultLauncher<Object> externalPlayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        externalPlayer = registerForActivityResult(new Contracts(2),
                result -> Log.i("StandIn", "External player returned " + result));
        registerForActivityResult(new Contracts(0), r -> { });
        registerForActivityResult(new Contracts(1), r -> { });

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.addView(button("Play HTTPS stream",
                "https://storage.googleapis.com/exoplayer-test-media-0/BigBuckBunny_320x180.mp4", 0));
        root.addView(button("Play local server stream at 1:00",
                "http://127.0.0.1:11470/0123456789abcdef0123456789abcdef01234567/0", 60_000));
        root.addView(player("In-app player (libVLC stub)", false));
        root.addView(player("In-app player (mpv stub)", true));
        setContentView(root);
    }

    private Button player(String text, boolean mpv) {
        Button button = new Button(this);
        button.setText(text);
        button.setOnClickListener(v -> startActivity(new android.content.Intent(this, PlayerActivity.class)
                .setData(Uri.parse("https://storage.googleapis.com/exoplayer-test-media-0/BigBuckBunny_320x180.mp4"))
                .putExtra(PlayerActivity.EXTRA_MPV, mpv)));
        return button;
    }

    private Button button(String text, String url, long positionMs) {
        Button button = new Button(this);
        button.setText(text);
        button.setOnClickListener(v -> externalPlayer.launch(new Contracts.Playback(Uri.parse(url), positionMs)));
        return button;
    }
}
