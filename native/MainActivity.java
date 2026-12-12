package com.smarttechnology.cafecards;

import android.os.Bundle;
import android.webkit.WebView;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(NativePrintPlugin.class);
        registerPlugin(NetInfoPlugin.class);
        registerPlugin(SaveFilePlugin.class);
        super.onCreate(savedInstanceState);
        // قفل منفذ فحص الواجهة عن بعد (chrome://inspect عبر USB) حتى لو
        // كانت هذه نسخة تجريبية (debug)، عشان محدش يقدر يفتح الكود وهو شغال.
        WebView.setWebContentsDebuggingEnabled(false);
    }
}
