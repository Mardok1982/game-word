package it.playwords.game;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/** Salva i giocatori in players.json nella cartella privata dell'app. */
public class PlayerStore {

    private final File file;
    private final File photoDir;

    public PlayerStore(Context ctx) {
        file = new File(ctx.getFilesDir(), "players.json");
        photoDir = new File(ctx.getFilesDir(), "foto");
        if (!photoDir.exists()) photoDir.mkdirs();
    }

    public File newPhotoFile() {
        return new File(photoDir, UUID.randomUUID().toString() + ".png");
    }

    public synchronized List<Player> loadAll() {
        List<Player> list = new ArrayList<>();
        if (!file.exists()) return list;
        try (InputStream in = new FileInputStream(file)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int r;
            while ((r = in.read(buf)) != -1) out.write(buf, 0, r);
            JSONArray arr = new JSONArray(new String(out.toByteArray(), StandardCharsets.UTF_8));
            for (int i = 0; i < arr.length(); i++) list.add(Player.fromJson(arr.getJSONObject(i)));
        } catch (IOException | JSONException ignored) {
        }
        return list;
    }

    private synchronized void saveAll(List<Player> list) {
        try {
            JSONArray arr = new JSONArray();
            for (Player p : list) arr.put(p.toJson());
            File tmp = new File(file.getPath() + ".tmp");
            try (OutputStream out = new FileOutputStream(tmp)) {
                out.write(arr.toString().getBytes(StandardCharsets.UTF_8));
            }
            if (!tmp.renameTo(file)) {
                try (OutputStream out = new FileOutputStream(file)) {
                    out.write(arr.toString().getBytes(StandardCharsets.UTF_8));
                }
            }
        } catch (IOException | JSONException ignored) {
        }
    }

    public Player get(String id) {
        for (Player p : loadAll()) if (p.id.equals(id)) return p;
        return null;
    }

    public void save(Player player) {
        if (player.id == null) player.id = UUID.randomUUID().toString();
        List<Player> list = loadAll();
        boolean replaced = false;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).id.equals(player.id)) {
                list.set(i, player);
                replaced = true;
            }
        }
        if (!replaced) list.add(player);
        saveAll(list);
    }

    public void delete(Player player) {
        List<Player> list = loadAll();
        for (int i = list.size() - 1; i >= 0; i--) {
            if (list.get(i).id.equals(player.id)) list.remove(i);
        }
        if (player.photoPath != null) new File(player.photoPath).delete();
        saveAll(list);
    }

    /** Classifica per gioco (vedi PlayerAdapter.MODE_*). */
    public List<Player> ranking(int mode) {
        List<Player> list = loadAll();
        if (mode == PlayerAdapter.MODE_SEARCH) {
            Collections.sort(list, (a, b) -> a.wsDone != b.wsDone ? b.wsDone - a.wsDone : b.wsLevel - a.wsLevel);
        } else if (mode == PlayerAdapter.MODE_QUIZ) {
            Collections.sort(list, (a, b) -> a.quizCorrect != b.quizCorrect
                    ? b.quizCorrect - a.quizCorrect : b.quizLevel - a.quizLevel);
        } else {
            Collections.sort(list, (a, b) -> {
                if (a.bestScore != b.bestScore) return b.bestScore - a.bestScore;
                if (a.wins != b.wins) return b.wins - a.wins;
                return b.bestRound - a.bestRound;
            });
        }
        return list;
    }
}
