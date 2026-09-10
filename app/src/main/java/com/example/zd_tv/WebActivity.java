package com.example.zd_tv;

import android.app.Activity;
import android.media.MediaPlayer;
import android.net.http.SslError;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.SslErrorHandler;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;

import java.io.IOException;
import java.net.URLDecoder;

/*
 * Main Activity class that loads {@link MainFragment}.
 */
public class WebActivity extends Activity {

    private static final String TAG = "WebActivity";
    private MediaPlayer mediaPlayer;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_web);


//        ((EditText)findViewById(R.id.ed1)).setText(getIntent().getStringExtra("ed1") + "");
//        ((EditText)findViewById(R.id.ed2)).setText(getIntent().getStringExtra("ed2") + "");

        WebView web_view = findViewById(R.id.web_view);
        web_view.loadUrl("https://scrm-bq.test-chexiu.cn/store/#/screenBoard?sn=" + Build.SERIAL);        //测试环境
//        web_view.loadUrl("https://pc.scrm.beijingauto.com.cn/store/#/screenBoard?sn=" + Build.SERIAL);          //正式环境

        WebSettings wvSettings = web_view.getSettings();


        wvSettings.setAllowFileAccessFromFileURLs(true);
        // setAppCacheEnabled removed in API 33+
        //webview会block页面加载。这是android 4.4以来google对安全机制的提升。
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            wvSettings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        }
        //初始化字体为正常大小
        wvSettings.setTextSize(WebSettings.TextSize.NORMAL);
        wvSettings.setBlockNetworkImage(false); // 是否阻止网络图像
        wvSettings.setBlockNetworkLoads(false); // 是否阻止网络请求
        wvSettings.setJavaScriptEnabled(true); // 是否加载JS
        wvSettings.setJavaScriptCanOpenWindowsAutomatically(true);
        wvSettings.setCacheMode(WebSettings.LOAD_NO_CACHE); //覆盖方式启动缓存
        wvSettings.setUseWideViewPort(true); // 使用广泛视窗
        wvSettings.setLoadWithOverviewMode(true);
        wvSettings.setRenderPriority(WebSettings.RenderPriority.NORMAL); // 渲染优先级
        wvSettings.setDomStorageEnabled(true);
        wvSettings.setBuiltInZoomControls(true);//是否支持缩放
        wvSettings.setSupportZoom(true);
        wvSettings.setDisplayZoomControls(false);//不显示缩放按钮
        wvSettings.setAllowFileAccess(true);
//        wvSettings.setUserAgentString(wvSettings.getUserAgentString() + ";native-android");// 获得浏览器的环境
        wvSettings.setDatabaseEnabled(true);
        String storageDbPath = getCacheDir().getAbsolutePath();
        wvSettings.setDatabasePath(storageDbPath + "/storage_db.db");
        web_view.setVerticalScrollBarEnabled(false); // 取消Vertical ScrollBar显示
        web_view.setHorizontalScrollBarEnabled(false);// 取消Horizontal

        web_view.setWebViewClient(new WebViewClient(){
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {

                String urlTemp = url.replaceAll("\\+", "%2B")
                        .replaceAll("%(?![0-9a-fA-F]{2})", "%25");
                try {
                    urlTemp = URLDecoder.decode(urlTemp, "UTF-8");
                    String json = urlTemp.substring(urlTemp.indexOf(":") + 1);
                    String urlMethod = urlTemp.substring(0, urlTemp.indexOf(":") + 1).trim();
                    urlMethod = urlMethod.toUpperCase();
                    switch (urlMethod) {
                        case "BACK:":
                            finish();
                            return true;

                    }
                }catch (Exception e){

                    view.loadUrl(url);
                    return true;
                }
                view.loadUrl(url);
                return true;
            }

            // 处理SSL证书错误（测试环境证书可能不被旧电视WebView信任）
            @Override
            public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
                Log.w(TAG, "SSL Error: " + error.getPrimaryError());
                handler.proceed();
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                Log.d(TAG, "Page loaded: " + url);
            }
        });

        web_view.addJavascriptInterface(new Object() {
            //保存数据
            @JavascriptInterface
            public void saveWebData(String key, String value) {
                SPUtils.put(WebActivity.this, key + "", value + "");
                SPUtils.put(WebActivity.this,   "webData", key + "");
            }
            //读取数据
            @JavascriptInterface
            public String readWebData(String key) {
                return (String)SPUtils.get(WebActivity.this, key + "",  "");
            }
            //删除数据
            @JavascriptInterface
            public void delWebData(String key) {
                SPUtils.put(WebActivity.this, key + "",  "");
            }

            @JavascriptInterface
            public void backIndexPage(int obj) {
                finish();
            }

            // 播放MP3音频
            @JavascriptInterface
            public void playmp(String type, final String url) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            if (mediaPlayer != null) {
                                mediaPlayer.release();
                                mediaPlayer = null;
                            }
                            mediaPlayer = new MediaPlayer();
                            mediaPlayer.setDataSource(url);
                            mediaPlayer.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                                @Override
                                public void onPrepared(MediaPlayer mp) {
                                    mp.start();
                                }
                            });
                            mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                                @Override
                                public void onCompletion(MediaPlayer mp) {
                                    mp.release();
                                    mediaPlayer = null;
                                }
                            });
                            mediaPlayer.prepareAsync();
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                });
            }

            // 停止播放MP3
            @JavascriptInterface
            public void stopmp() {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (mediaPlayer != null) {
                            if (mediaPlayer.isPlaying()) {
                                mediaPlayer.stop();
                            }
                            mediaPlayer.release();
                            mediaPlayer = null;
                        }
                    }
                });
            }
        }, "android");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
            }
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }


}