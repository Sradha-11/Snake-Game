package com.example.snakejava;

import android.content.DialogInterface;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.os.Bundle;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatImageButton;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;

public class MainActivity extends AppCompatActivity implements SurfaceHolder.Callback {

    private final List<SnakePoints> snakePointsList = new ArrayList<>();
    private SurfaceView surfaceView;
    private TextView scoreTV;
    private SurfaceHolder surfaceHolder;
    private String movingPosition = "right";
    private int score = 0;

    private static final int pointSize = 28;
    private static final int defaultTalePoints = 3;
    private static final int snakeColor = Color.YELLOW;
    private static final int snakeMovingSpeed = 800;

    private int positionX, positionY;
    private Timer timer;
    private Canvas canvas = null;
    private Paint pointColor = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        surfaceView = findViewById(R.id.surfaceView);
        scoreTV = findViewById(R.id.scoreTV);

        AppCompatImageButton topBtn = findViewById(R.id.topBtn);
        AppCompatImageButton leftBtn = findViewById(R.id.leftBtn);
        AppCompatImageButton rightBtn = findViewById(R.id.rightBtn);
        AppCompatImageButton bottomBtn = findViewById(R.id.bottomBtn);

        surfaceView.getHolder().addCallback(this);

        topBtn.setOnClickListener(view -> {
            if (!movingPosition.equals("bottom")) {
                movingPosition = "top"; // ✅ Fixed
            }
        });

        leftBtn.setOnClickListener(view -> {
            if (!movingPosition.equals("right")) {
                movingPosition = "left";
            }
        });

        rightBtn.setOnClickListener(view -> {
            if (!movingPosition.equals("left")) {
                movingPosition = "right";
            }
        });

        bottomBtn.setOnClickListener(view -> {
            if (!movingPosition.equals("top")) {
                movingPosition = "bottom";
            }
        });
    }

    @Override
    public void surfaceCreated(@NonNull SurfaceHolder holder) {
        this.surfaceHolder = holder;
        init();
    }

    @Override
    public void surfaceChanged(@NonNull SurfaceHolder holder, int format, int width, int height) {}

    @Override
    public void surfaceDestroyed(@NonNull SurfaceHolder holder) {}

    private void init() {
        snakePointsList.clear();
        scoreTV.setText("0");
        score = 0;
        movingPosition = "right";

        int startPositionX = (pointSize) * defaultTalePoints;
        for (int i = 0; i < defaultTalePoints; i++) {
            SnakePoints snakePoints = new SnakePoints(startPositionX, pointSize);
            snakePointsList.add(snakePoints);
            startPositionX = startPositionX - (pointSize * 2);
        }

        addPoint();
        moveSnake();
    }

    private void addPoint() {
        int surfaceWidth = surfaceView.getWidth() - (pointSize * 2);
        int surfaceHeight = surfaceView.getHeight() - (pointSize * 2);

        int randomXPosition = new Random().nextInt(surfaceWidth / pointSize);
        int randomYPosition = new Random().nextInt(surfaceHeight / pointSize);

        if ((randomXPosition % 2) != 0) randomXPosition++;
        if ((randomYPosition % 2) != 0) randomYPosition++;

        positionX = (pointSize * randomXPosition) + pointSize;
        positionY = (pointSize * randomYPosition) + pointSize;
    }

    private void moveSnake() {
        timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                int headPositionX = snakePointsList.get(0).getPositionX();
                int headPositionY = snakePointsList.get(0).getPositionY();

                if (headPositionX == positionX && headPositionY == positionY) {
                    growSnake();
                    addPoint();
                }

                switch (movingPosition) {
                    case "right":
                        snakePointsList.get(0).setPositionX(headPositionX + (pointSize * 2));
                        break;
                    case "left":
                        snakePointsList.get(0).setPositionX(headPositionX - (pointSize * 2));
                        break;
                    case "top":
                        snakePointsList.get(0).setPositionY(headPositionY - (pointSize * 2));
                        break;
                    case "bottom":
                        snakePointsList.get(0).setPositionY(headPositionY + (pointSize * 2));
                        break;
                }

                if (checkGameOver(snakePointsList.get(0).getPositionX(), snakePointsList.get(0).getPositionY())) {
                    timer.cancel();
                    runOnUiThread(() -> {
                        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
                        builder.setMessage("Your Score = " + score);
                        builder.setTitle("Game Over");
                        builder.setCancelable(false);
                        builder.setPositiveButton("Start Again", (dialog, which) -> init());
                        builder.show();
                    });
                } else {
                    canvas = surfaceHolder.lockCanvas();
                    canvas.drawColor(Color.WHITE, PorterDuff.Mode.CLEAR);

                    int headX = snakePointsList.get(0).getPositionX();
                    int headY = snakePointsList.get(0).getPositionY();
                    canvas.drawCircle(headX, headY, pointSize, createPointColor());

                    canvas.drawCircle(positionX, positionY, pointSize, createPointColor());

                    for (int i = 1; i < snakePointsList.size(); i++) {
                        int tempX = snakePointsList.get(i).getPositionX();
                        int tempY = snakePointsList.get(i).getPositionY();

                        snakePointsList.get(i).setPositionX(headX);
                        snakePointsList.get(i).setPositionY(headY);
                        canvas.drawCircle(snakePointsList.get(i).getPositionX(), snakePointsList.get(i).getPositionY(), pointSize, createPointColor());

                        headX = tempX;
                        headY = tempY;
                    }

                    surfaceHolder.unlockCanvasAndPost(canvas);
                }
            }
        }, 1000 - snakeMovingSpeed, 1000 - snakeMovingSpeed);
    }

    private void growSnake() {
        SnakePoints newPoint = new SnakePoints(0, 0);
        snakePointsList.add(newPoint);
        score++;

        runOnUiThread(() -> scoreTV.setText(String.valueOf(score)));
    }

    private boolean checkGameOver(int headX, int headY) {
        if (headX < 0 || headY < 0 || headX >= surfaceView.getWidth() || headY >= surfaceView.getHeight()) {
            return true;
        }

        for (int i = 1; i < snakePointsList.size(); i++) {
            if (headX == snakePointsList.get(i).getPositionX() &&
                    headY == snakePointsList.get(i).getPositionY()) {
                return true;
            }
        }
        return false;
    }

    private Paint createPointColor() {
        if (pointColor == null) {
            pointColor = new Paint();
            pointColor.setColor(snakeColor);
            pointColor.setStyle(Paint.Style.FILL);
            pointColor.setAntiAlias(true);
        }
        return pointColor;
    }
}
