package com.sp.force11.StaticPages;

import android.content.Context;
import android.util.Log;
import android.webkit.JavascriptInterface;

public class CheckoutBridge {

    private Context context;

    public CheckoutBridge(Context context) {
        this.context = context;
    }

    @JavascriptInterface
    public void sendAnalyticsData(String data) {
        Log.d("Razorpay Analytics", data);
        // Handle analytics data (e.g., send to your analytics platform)
    }
}

