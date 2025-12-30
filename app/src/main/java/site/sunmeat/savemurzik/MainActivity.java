package site.sunmeat.savemurzik;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private int lives = 9;
    private volatile boolean isCatAlive = true;
    private volatile boolean isFoodReady = false;
    private volatile boolean isCooking = false;

    private TextView tvStatus, tvLog;
    private Button btnFeed;
    private LinearLayout deathLayout, winLayout, gameLayout;

    private final String[] catThoughts = {
            "Мурзик дивиться голодними очима...",
            "Мурзик почав гризти тапок...",
            "Мурзик точить кігті об диван...",
            "Мурзик планує помсту...",
            "Мурзик бачить світло в кінці тунелю...",
            "Ти чуєш тихе шипіння..."
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvStatus = findViewById(R.id.tvStatus);
        tvLog = findViewById(R.id.tvLog);
        btnFeed = findViewById(R.id.btnFeed);
        deathLayout = findViewById(R.id.deathLayout);
        winLayout = findViewById(R.id.winLayout);
        gameLayout = findViewById(R.id.gameLayout);

        startHungerThread();

        btnFeed.setOnClickListener(v -> {
            if (!isCooking && isCatAlive) {
                startCookingThread();
            }
        });
    }

    private void startHungerThread() {
        new Thread(() -> {
            while (isCatAlive && !isFoodReady) {
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                if (isFoodReady) break;

                lives--;
                Log.d("MURZIK", "МЯЯЯЯУ!!!");

                runOnUiThread(() -> {
                    if (lives > 0) {
                        tvStatus.setText("Життів: " + lives + "\nМЯЯЯЯУ!!!");
                    } else {
                        gameOver();
                    }
                });

                if (lives <= 0) {
                    isCatAlive = false;
                }
            }
        }).start();
    }

    private void startCookingThread() {
        isCooking = true;
        runOnUiThread(() -> {
            btnFeed.setEnabled(false);
            btnFeed.setText("Готуємо... (почекай)");
        });

        new Thread(() -> {
            int cookingTime = 25;
            Random random = new Random();

            for (int i = 0; i < cookingTime; i++) {
                if (!isCatAlive) return;

                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                // Виводимо рандомні думки
                String randomThought = catThoughts[random.nextInt(catThoughts.length)];
                final int timeLeft = cookingTime - i;

                runOnUiThread(() -> {
                    tvLog.setText(randomThought + "\nЗалишилось: " + timeLeft + " сек");
                });
            }

            if (isCatAlive) {
                isFoodReady = true;
                runOnUiThread(this::gameWin);
            }

        }).start();
    }

    private void gameOver() {
        isCatAlive = false;
        deathLayout.setVisibility(View.VISIBLE);
        gameLayout.setVisibility(View.GONE);
    }

    private void gameWin() {
        winLayout.setVisibility(View.VISIBLE);
        gameLayout.setVisibility(View.GONE);
    }
}