package it.playwords.game;

import android.app.Activity;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import java.io.File;

/** Crea o modifica un giocatore: nome + foto dal telefono. */
public class PlayerActivity extends Activity {

    public static final String EXTRA_PLAYER = "player";
    private static final int REQ_PHOTO = 7;

    private PlayerStore store;
    private Player player;
    private boolean isNew;
    private EditText name;
    private ImageView avatar;
    private String newPhotoPath;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);
        store = new PlayerStore(this);

        name = findViewById(R.id.name);
        avatar = findViewById(R.id.avatar);
        Button save = findViewById(R.id.btnSave);

        String id = getIntent().getStringExtra(EXTRA_PLAYER);
        player = id != null ? store.get(id) : null;
        isNew = player == null;
        if (isNew) {
            player = new Player();
        } else {
            ((android.widget.TextView) findViewById(R.id.title)).setText("Modifica giocatore");
            save.setText("Salva");
            name.setText(player.name);
        }
        refreshAvatar();

        name.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (newPhotoPath == null && player.photoPath == null) refreshAvatar();
            }
        });

        avatar.setOnClickListener(v -> pickPhoto());
        findViewById(R.id.btnPhoto).setOnClickListener(v -> pickPhoto());
        save.setOnClickListener(v -> save());
    }

    private void refreshAvatar() {
        String path = newPhotoPath != null ? newPhotoPath : player.photoPath;
        if (path != null && new File(path).exists()) {
            avatar.setImageBitmap(BitmapFactory.decodeFile(path));
        } else {
            avatar.setImageBitmap(ImageUtil.initialAvatar(name.getText().toString().trim()));
        }
    }

    private void pickPhoto() {
        Intent i = new Intent(Intent.ACTION_GET_CONTENT);
        i.setType("image/*");
        i.addCategory(Intent.CATEGORY_OPENABLE);
        try {
            startActivityForResult(Intent.createChooser(i, "Scegli una foto"), REQ_PHOTO);
        } catch (Exception e) {
            Toast.makeText(this, "Nessuna app per scegliere le foto", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQ_PHOTO || resultCode != RESULT_OK || data == null) return;
        Uri uri = data.getData();
        if (uri == null) return;
        File dest = store.newPhotoFile();
        new Thread(() -> {
            try {
                ImageUtil.saveAvatar(getApplicationContext(), uri, dest);
                runOnUiThread(() -> {
                    if (newPhotoPath != null) new File(newPhotoPath).delete();
                    newPhotoPath = dest.getAbsolutePath();
                    refreshAvatar();
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this,
                        "Non riesco a leggere questa immagine", Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void save() {
        String n = name.getText().toString().trim();
        if (n.isEmpty()) {
            name.setError("Scrivi un nome");
            return;
        }
        player.name = n;
        if (newPhotoPath != null) {
            if (player.photoPath != null) new File(player.photoPath).delete();
            player.photoPath = newPhotoPath;
            newPhotoPath = null;
        }
        store.save(player);
        if (isNew) {
            Intent i = new Intent(this, HomeActivity.class);
            i.putExtra(HomeActivity.EXTRA_PLAYER, player.id);
            startActivity(i);
        }
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // foto scelta ma non salvata: la eliminiamo
        if (newPhotoPath != null && isFinishing()) new File(newPhotoPath).delete();
    }
}
