package com.example.mindspace;

import android.content.Context;
import android.util.AttributeSet;
import android.util.Log;
import android.widget.FrameLayout;
import com.airbnb.lottie.LottieAnimationView;
import com.airbnb.lottie.LottieDrawable;

public class ConfettiView extends FrameLayout {

    public ConfettiView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context context) {
        LottieAnimationView lottieView = new LottieAnimationView(context);
        lottieView.setFailureListener(result -> Log.e("ConfettiView", "Failed to load animation", result));
        lottieView.setAnimationFromUrl("https://assets5.lottiefiles.com/packages/lf20_rov79x8v.json");
        lottieView.setRepeatCount(LottieDrawable.INFINITE);
        lottieView.playAnimation();
        lottieView.setScaleType(LottieAnimationView.ScaleType.CENTER_CROP);
        lottieView.setClickable(false);
        lottieView.setFocusable(false);
        addView(lottieView, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        setClickable(false);
        setFocusable(false);
    }
}
