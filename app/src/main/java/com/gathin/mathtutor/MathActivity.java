package com.gathin.mathtutor;

import android.app.Activity;
import android.os.Bundle;
import android.view.KeyEvent;

/**
 * Main Leanback TV Activity for Math Genius (Math Kangaroo Grade 2).
 */
public final class MathActivity extends Activity {

    private MathPanel panel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        panel = new MathPanel(this);
        setContentView(panel);
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (panel != null && panel.dispatchKeyEvent(event)) {
            return true;
        }
        return super.dispatchKeyEvent(event);
    }

    @Override
    protected void onDestroy() {
        if (panel != null) {
            panel.releaseResources();
        }
        super.onDestroy();
    }
}
