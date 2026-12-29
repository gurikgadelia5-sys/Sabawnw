package com.liquidglass.igmod;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;

public class DummyActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TextView tv = new TextView(this);
        tv.setText("Модуль активен.\nВключи его в LSPosed для com.instagram.android и перезапусти Instagram.");
        tv.setPadding(40, 100, 40, 40);
        tv.setTextSize(16);
        setContentView(tv);
    }
}
