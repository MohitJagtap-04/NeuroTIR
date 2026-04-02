package com.example.mindspace;

import android.content.Context;
import android.util.AttributeSet;
import android.util.Log;
import android.widget.FrameLayout;
import com.airbnb.lottie.LottieAnimationView;
import com.airbnb.lottie.LottieDrawable;

/**
 * A wrapper view that uses Lottie to provide animated subtle pastel star effects.
 */
public class StarMotionView extends FrameLayout {

    public StarMotionView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context context) {
        LottieAnimationView lottieView = new LottieAnimationView(context);
        lottieView.setFailureListener(result -> Log.e("StarMotionView", "Failed to load animation", result));
        
        // Using a subtle star field animation
        lottieView.setAnimationFromUrl("https://assets9.lottiefiles.com/packages/lf20_u4yrau.json");
        
        lottieView.setRepeatCount(LottieDrawable.INFINITE);
        lottieView.playAnimation();
        
        // Ensure it fills the entire background
        lottieView.setScaleType(LottieAnimationView.ScaleType.CENTER_CROP);
        
        // Prevent intercepting touch events
        lottieView.setClickable(false);
        lottieView.setFocusable(false);
        
        addView(lottieView, new LayoutParams(
                LayoutParams.MATCH_PARENT, 
                LayoutParams.MATCH_PARENT));
                
        setClickable(false);
        setFocusable(false);
    }
}
