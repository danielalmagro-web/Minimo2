package es.examrush.android;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.InputStream;
import java.net.URL;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BadgesActivity extends AppCompatActivity {
    private LinearLayout rows;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        userId = getIntent().getStringExtra("USER_ID");
        if (userId == null || userId.isEmpty()) {
            userId = "xxxxxx";
        }

        LinearLayout page = Ui.page(this);
        page.addView(Ui.text(this, "Mis Insignias"));

        var back = Ui.button(this, "Volver");
        page.addView(back);
        back.setOnClickListener(v -> finish());

        ScrollView scroll = new ScrollView(this);
        rows = new LinearLayout(this);
        rows.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(rows, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        page.addView(scroll);
        setContentView(page);

        loadBadges();
    }

    private void loadBadges() {
        rows.addView(Ui.text(this, "Cargando insignias…"));
        ApiProgress.enqueue(this, ApiClient.api().getBadges(userId), new Callback<List<Badge>>() {
            @Override
            public void onResponse(Call<List<Badge>> call, Response<List<Badge>> response) {
                rows.removeAllViews();
                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(BadgesActivity.this, Ui.errorMessage(response), Toast.LENGTH_LONG).show();
                    return;
                }
                if (response.body().isEmpty()) {
                    rows.addView(Ui.text(BadgesActivity.this, "Todavía no tienes insignias."));
                    return;
                }
                for (Badge badge : response.body()) {
                    LinearLayout row = new LinearLayout(BadgesActivity.this);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    row.setGravity(Gravity.CENTER_VERTICAL);
                    row.setPadding(0, 16, 0, 16);

                    ImageView img = new ImageView(BadgesActivity.this);
                    LinearLayout.LayoutParams imgParams = new LinearLayout.LayoutParams(120, 120);
                    imgParams.setMarginEnd(24);
                    img.setLayoutParams(imgParams);
                    img.setScaleType(ImageView.ScaleType.CENTER_CROP);

                    if (badge.getAvatar() != null && !badge.getAvatar().isEmpty()) {
                        cargarImagen(badge.getAvatar(), img);
                    }

                    row.addView(img);
                    row.addView(Ui.text(BadgesActivity.this, badge.getName()));
                    rows.addView(row);
                }
            }

            @Override
            public void onFailure(Call<List<Badge>> call, Throwable t) {
                rows.removeAllViews();
                Toast.makeText(BadgesActivity.this, "No se pudo conectar con la API.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void cargarImagen(String urlString, ImageView imageView) {
        new Thread(() -> {
            try {
                InputStream in = new URL(urlString).openStream();
                Bitmap bitmap = BitmapFactory.decodeStream(in);
                runOnUiThread(() -> imageView.setImageBitmap(bitmap));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
}