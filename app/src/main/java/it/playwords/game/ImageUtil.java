package it.playwords.game;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;
import android.media.ExifInterface;
import android.net.Uri;
import android.widget.ImageView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/** Carica una foto scelta dal telefono e la trasforma in un avatar rotondo. */
public final class ImageUtil {

    private static final int SIZE = 320;

    private ImageUtil() {
    }

    public static void saveAvatar(Context ctx, Uri uri, File dest) throws IOException {
        // 1) dimensioni originali
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inJustDecodeBounds = true;
        try (InputStream in = ctx.getContentResolver().openInputStream(uri)) {
            BitmapFactory.decodeStream(in, null, o);
        }
        int sample = 1;
        while (o.outWidth / (sample * 2) >= SIZE && o.outHeight / (sample * 2) >= SIZE) sample *= 2;

        // 2) immagine ridotta
        BitmapFactory.Options o2 = new BitmapFactory.Options();
        o2.inSampleSize = sample;
        Bitmap src;
        try (InputStream in = ctx.getContentResolver().openInputStream(uri)) {
            src = BitmapFactory.decodeStream(in, null, o2);
        }
        if (src == null) throw new IOException("Immagine non leggibile");

        // 3) rotazione secondo i dati EXIF delle foto
        int rotation = 0;
        try (InputStream in = ctx.getContentResolver().openInputStream(uri)) {
            if (in != null) {
                int or = new ExifInterface(in).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
                if (or == ExifInterface.ORIENTATION_ROTATE_90) rotation = 90;
                else if (or == ExifInterface.ORIENTATION_ROTATE_180) rotation = 180;
                else if (or == ExifInterface.ORIENTATION_ROTATE_270) rotation = 270;
            }
        } catch (Exception ignored) {
        }
        if (rotation != 0) {
            Matrix m = new Matrix();
            m.postRotate(rotation);
            Bitmap r = Bitmap.createBitmap(src, 0, 0, src.getWidth(), src.getHeight(), m, true);
            if (r != src) src.recycle();
            src = r;
        }

        // 4) ritaglio quadrato centrale + cerchio con bordo bianco
        int side = Math.min(src.getWidth(), src.getHeight());
        Rect from = new Rect((src.getWidth() - side) / 2, (src.getHeight() - side) / 2,
                (src.getWidth() + side) / 2, (src.getHeight() + side) / 2);
        Bitmap out = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        c.drawCircle(SIZE / 2f, SIZE / 2f, SIZE / 2f, p);
        p.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
        c.drawBitmap(src, from, new RectF(0, 0, SIZE, SIZE), p);
        Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
        ring.setStyle(Paint.Style.STROKE);
        ring.setStrokeWidth(SIZE * 0.04f);
        ring.setColor(Color.WHITE);
        c.drawCircle(SIZE / 2f, SIZE / 2f, SIZE / 2f - SIZE * 0.02f, ring);
        src.recycle();

        try (OutputStream os = new FileOutputStream(dest)) {
            out.compress(Bitmap.CompressFormat.PNG, 100, os);
        }
        out.recycle();
    }

    /** Mostra l'avatar del giocatore, o un'icona con l'iniziale se non c'è la foto. */
    public static void showAvatar(ImageView view, Player p) {
        if (p.photoPath != null && new File(p.photoPath).exists()) {
            Bitmap b = BitmapFactory.decodeFile(p.photoPath);
            if (b != null) {
                view.setImageBitmap(b);
                return;
            }
        }
        view.setImageBitmap(initialAvatar(p.name));
    }

    public static Bitmap initialAvatar(String name) {
        int[] colors = {0xFFEF5350, 0xFFAB47BC, 0xFF5C6BC0, 0xFF29B6F6, 0xFF26A69A,
                0xFF9CCC65, 0xFFFFA726, 0xFF8D6E63};
        int col = colors[Math.abs(name.hashCode()) % colors.length];
        Bitmap b = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(col);
        c.drawCircle(SIZE / 2f, SIZE / 2f, SIZE / 2f, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(SIZE * 0.04f);
        p.setColor(Color.WHITE);
        c.drawCircle(SIZE / 2f, SIZE / 2f, SIZE / 2f - SIZE * 0.02f, p);
        p.setStyle(Paint.Style.FILL);
        p.setTextSize(SIZE * 0.5f);
        p.setTextAlign(Paint.Align.CENTER);
        p.setFakeBoldText(true);
        String ch = name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase();
        c.drawText(ch, SIZE / 2f, SIZE / 2f - (p.descent() + p.ascent()) / 2, p);
        return b;
    }
}
