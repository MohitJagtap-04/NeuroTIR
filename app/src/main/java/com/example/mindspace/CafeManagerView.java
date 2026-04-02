package com.example.mindspace;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class CafeManagerView extends LinearLayout {
    private int level;
    private BaseGameActivity.GameCallback callback;
    private List<Order> activeOrders = new ArrayList<>();
    private int completedOrders = 0;
    private int targetOrders;
    private Handler handler = new Handler(Looper.getMainLooper());
    private LinearLayout ordersLayout;
    private TextView tvStatus;
    private ProgressBar totalProgress;
    private Random random = new Random();
    private boolean isGameOver = false;

    public CafeManagerView(Context context, int level, BaseGameActivity.GameCallback callback) {
        super(context);
        this.level = level;
        this.callback = callback;
        this.targetOrders = 6 + level;
        setOrientation(VERTICAL);
        setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        setPadding(40, 40, 40, 40);
        init();
    }

    private void init() {
        tvStatus = new TextView(getContext());
        tvStatus.setText("CAFE MANAGER");
        tvStatus.setTextSize(22);
        tvStatus.setTypeface(null, Typeface.BOLD);
        tvStatus.setGravity(Gravity.CENTER);
        tvStatus.setPadding(0, 0, 0, 20);
        addView(tvStatus);

        totalProgress = new ProgressBar(getContext(), null, android.R.attr.progressBarStyleHorizontal);
        totalProgress.setMax(targetOrders);
        totalProgress.setProgress(0);
        LayoutParams progressParams = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        progressParams.setMargins(60, 0, 60, 40);
        addView(totalProgress, progressParams);

        TextView tvHint = new TextView(getContext());
        tvHint.setText("Serve customers before their patience runs out!");
        tvHint.setGravity(Gravity.CENTER);
        tvHint.setPadding(0, 0, 0, 40);
        addView(tvHint);

        ordersLayout = new LinearLayout(getContext());
        ordersLayout.setOrientation(VERTICAL);
        ordersLayout.setGravity(Gravity.CENTER_HORIZONTAL);
        addView(ordersLayout);

        startSpawning();
    }

    private void startSpawning() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (!isGameOver && activeOrders.size() < 4) {
                    createNewOrder();
                }
                if (!isGameOver) {
                    long delay = Math.max(2000, 4500 - (level * 250));
                    handler.postDelayed(this, delay);
                }
            }
        }, 1000);
    }

    private void createNewOrder() {
        Order order = new Order();
        activeOrders.add(order);
        ordersLayout.addView(order.view);
        
        Animation fadeIn = new AlphaAnimation(0, 1);
        fadeIn.setDuration(400);
        order.view.startAnimation(fadeIn);
    }

    private class Order {
        View view;
        String item;
        int timeLeft = 100;
        ProgressBar pb;
        TextView tvItem;
        Button btnServe;

        Order() {
            String[] menu = {"☕ Espresso", "🥛 Latte", "🧁 Muffin", "🍵 Green Tea", "🥪 Sandwich", "🥐 Croissant"};
            item = menu[random.nextInt(menu.length)];
            
            // Inflate manually to avoid layout issues in custom view
            view = LayoutInflater.from(getContext()).inflate(R.layout.item_cafe_order, ordersLayout, false);
            tvItem = view.findViewById(R.id.tvOrderItem);
            tvItem.setText(item);
            pb = view.findViewById(R.id.pbOrderTime);
            btnServe = view.findViewById(R.id.btnServe);
            
            btnServe.setOnClickListener(v -> serveOrder(this));
            startTimer();
        }

        private void startTimer() {
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (isGameOver || !activeOrders.contains(Order.this)) return;
                    
                    timeLeft -= (1 + level / 2);
                    pb.setProgress(timeLeft);
                    
                    if (timeLeft < 30) {
                        tvItem.setTextColor(Color.RED);
                    }

                    if (timeLeft <= 0) {
                        failOrder(Order.this);
                    } else {
                        handler.postDelayed(this, 300);
                    }
                }
            }, 300);
        }
    }

    private void serveOrder(Order order) {
        if (!activeOrders.contains(order)) return;
        
        activeOrders.remove(order);
        ordersLayout.removeView(order.view);
        completedOrders++;
        totalProgress.setProgress(completedOrders);
        tvStatus.setText("Orders Served: " + completedOrders + " / " + targetOrders);

        if (completedOrders >= targetOrders) {
            win();
        }
    }

    private void failOrder(Order order) {
        if (!activeOrders.contains(order)) return;
        
        activeOrders.remove(order);
        ordersLayout.removeView(order.view);
        Toast.makeText(getContext(), "Customer left! Be faster!", Toast.LENGTH_SHORT).show();
        completedOrders = Math.max(0, completedOrders - 1);
        totalProgress.setProgress(completedOrders);
    }

    private void win() {
        isGameOver = true;
        handler.removeCallbacksAndMessages(null);
        tvStatus.setText("Cafe Shift Over!");
        tvStatus.setTextColor(Color.parseColor("#2E7D32"));
        postDelayed(() -> callback.onComplete(100), 1000);
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        isGameOver = true;
        handler.removeCallbacksAndMessages(null);
    }
}
