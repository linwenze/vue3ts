package com.example.zd_tv;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.View;
import android.widget.EditText;


import android.os.Bundle;
import android.widget.TextView;
import android.telephony.TelephonyManager;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;

import androidx.annotation.RequiresApi;
import androidx.core.app.ActivityCompat;

import java.io.File;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;


/*
 * Main Activity class that loads {@link MainFragment}.
 */
public class MainActivity extends Activity {

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        findViewById(R.id.button).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this,WebActivity.class);
                intent.putExtra("ed1",((EditText)findViewById(R.id.ed1)).getText().toString().trim());
                intent.putExtra("ed2",((EditText)findViewById(R.id.ed2)).getText().toString().trim());
                startActivity(intent);
            }
        });

//        String ss = Build.getSerial();

//        ActivityCompat.requestPermissions(MainActivity.this, new String[]{Manifest.permission.READ_PHONE_STATE}, 111);

        getPermission();
//        TelephonyManager telephonyManager = (TelephonyManager)getSystemService(Context.TELEPHONY_SERVICE);
//        String ss = telephonyManager.getDeviceId();
//

        String serial = Build.SERIAL;
        ((EditText)findViewById(R.id.ed1)).setText("sn号："+ Build.SERIAL + "");
        ((EditText)findViewById(R.id.ed2)).setText( "");
    }




    private static int REQUEST_PERMISSION_CODE = 100;

    private static String[] PERMISSIONS_STORAGE = {
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE,

    };

    //获取权限
    private void getPermission() {
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.LOLLIPOP) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, PERMISSIONS_STORAGE, REQUEST_PERMISSION_CODE);
            } else {
                boolean writable = isExternalStorageWritable();
                boolean readable = isExternalStorageReadable();
                Log.e("外部存储读写", "写：" + writable + "-读：" + readable);

                File root = Environment.getExternalStorageDirectory();//取得外部存储根路径
                File[] files = root.listFiles();
                if (files != null) {
                    for (int i = 0; i < files.length; i++) {
                        if (files[i].isDirectory()) {
                            Log.e("文件夹", files[i].toString());
                        }
                    }
                }

            }
        }

    }


    /*检查外部存储是否可写*/
    public boolean isExternalStorageWritable() {
//        String state = Environment.getExternalStorageState();
//        if (Environment.MEDIA_MOUNTED.equals(state)) {
//            return true;
//        }
//        return false;

        int result = ActivityCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE);
        if (result == PackageManager.PERMISSION_GRANTED) {
            return true;
            // 已经被赋予该权限
        } else if (result == PackageManager.PERMISSION_DENIED) {
            // 未被赋予该权限或者被永久拒绝
            return false;
        } else {
            return false;
        }
    }

    /*检查外部存储是否可读*/
    public boolean isExternalStorageReadable() {
//        String state = Environment.getExternalStorageState();
//        if (Environment.MEDIA_MOUNTED.equals(state) ||
//                Environment.MEDIA_MOUNTED_READ_ONLY.equals(state)) {
//            return true;
//        }
//        return false;

        // 调用checkSelfPermission()方法进行权限判断
        int result = ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE);
        if (result == PackageManager.PERMISSION_GRANTED) {
            return true;
            // 已经被赋予该权限
        } else if (result == PackageManager.PERMISSION_DENIED) {
            // 未被赋予该权限或者被永久拒绝
            return false;
        } else {
            return false;
        }
    }
}