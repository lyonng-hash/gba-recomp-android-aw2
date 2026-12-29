package com.omarchy.gbarecomp;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.HashMap;
import java.util.Map;

public class GbaMainActivity extends Activity {
    // GBA 10 keys: A, B, L, R, START, SELECT, UP, DOWN, LEFT, RIGHT
    private final String[] gbaKeyNames = {"A", "B", "L", "R", "START", "SELECT", "UP", "DOWN", "LEFT", "RIGHT"};
    private final int[] defaultKeyCodes = {
        KeyEvent.KEYCODE_BUTTON_A, // A
        KeyEvent.KEYCODE_BUTTON_B, // B
        KeyEvent.KEYCODE_BUTTON_L1, // L
        KeyEvent.KEYCODE_BUTTON_R1, // R
        KeyEvent.KEYCODE_BUTTON_START, // START
        KeyEvent.KEYCODE_BUTTON_SELECT, // SELECT
        KeyEvent.KEYCODE_DPAD_UP, // UP
        KeyEvent.KEYCODE_DPAD_DOWN, // DOWN
        KeyEvent.KEYCODE_DPAD_LEFT, // LEFT
        KeyEvent.KEYCODE_DPAD_RIGHT // RIGHT
    };

    private Map<Integer, Integer> keyMapping = new HashMap<>();
    private SharedPreferences prefs;
    private boolean isMappingMode = false;
    private int mappingGbaKeyIndex = -1;
    private TextView mappingStatusText;

    static {
        System.loadLibrary("main");
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("GbaKeyMappings", Context.MODE_PRIVATE);
        loadMappings();

        // Root layout
        LinearLayout rootLayout = new LinearLayout(this);
        rootLayout.setOrientation(LinearLayout.VERTICAL);

        // Top bar for Remap and Screen 240x240 info
        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setPadding(10, 10, 10, 10);

        Button btnRemap = new Button(this);
        btnRemap.setText("手柄按键映射 (Gamepad Remap)");
        btnRemap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showRemapDialog();
            }
        });
        topBar.addView(btnRemap);

        TextView infoText = new TextView(this);
        infoText.setText(" | 240x240 无黑边模式 | API 14 兼容");
        infoText.setPadding(10, 15, 0, 0);
        topBar.addView(infoText);

        rootLayout.addView(topBar);

        // Mapping status indicator
        mappingStatusText = new TextView(this);
        mappingStatusText.setText("当前状态: 正在运行原生重编译游戏逻辑 (API 14)");
        mappingStatusText.setPadding(15, 10, 15, 10);
        rootLayout.addView(mappingStatusText);

        // Game Surface / View placeholder (SDL SurfaceView integration)
        View gameView = new View(this) {
            @Override
            public boolean onKeyDown(int keyCode, KeyEvent event) {
                int gbaKey = getMappedGbaKey(keyCode);
                if (gbaKey != -1) {
                    nativeSendKey(gbaKey, true);
                    return true;
                }
                return super.onKeyDown(keyCode, event);
            }

            @Override
            public boolean onKeyUp(int keyCode, KeyEvent event) {
                int gbaKey = getMappedGbaKey(keyCode);
                if (gbaKey != -1) {
                    nativeSendKey(gbaKey, false);
                    return true;
                }
                return super.onKeyUp(keyCode, event);
            }
        };
        gameView.setFocusable(true);
        gameView.setFocusableInTouchMode(true);
        
        LinearLayout.ianthusParams gameParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f);
        rootLayout.addView(gameView, gameParams);

        setContentView(rootLayout);
        
        Toast.makeText(this, "高级战争2 重编译版已就绪 (API 14)", Toast.LENGTH_SHORT).show();
    }

    private void loadMappings() {
        for (int i = 0; i < gbaKeyNames.length; i++) {
            int defaultCode = defaultKeyCodes[i];
            int mappedCode = prefs.getInt("key_" + gbaKeyNames[i], defaultCode);
            keyMapping.put(mappedCode, i);
        }
    }

    private void saveMapping(String gbaKey, int androidKeyCode) {
        prefs.edit().putInt("key_" + gbaKey, androidKeyCode).apply();
        loadMappings();
    }

    private int getMappedGbaKey(int androidKeyCode) {
        Integer index = keyMapping.get(androidKeyCode);
        return index != null ? index : -1;
    }

    private void showRemapDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("GBA 手柄按键映射工具 (API 14)");
        
        CharSequence[] items = new CharSequence[gbaKeyNames.length];
        for (int i = 0; i < gbaKeyNames.length; i++) {
            items[i] = "GBA [" + gbaKeyNames[i] + "] (当前 Android 键码: " + prefs.getInt("key_" + gbaKeyNames[i], defaultKeyCodes[i]) + ")";
        }

        builder. setItems(items, new android.content.DialogInterface.OnClickListener() {
            @Override
            public void onClick(android.content.DialogInterface dialog, final int which) {
                isMappingMode = true;
                mappingGbaKeyIndex = which;
                
                final AlertDialog waitingDialog = new AlertDialog.Builder(GbaMainActivity.this)
                    .setTitle("请按下蓝牙手柄上的按键")
                    .setMessage("正在为 GBA [" + gbaKeyNames[which] + "] 绑定新按键...\n请在手柄上按下目标按键。")
                    .setCancelable(true)
                    .create();
                
                waitingDialog.show();

                // Intercept next key press
                getWindow().getDecorView().setOnKeyListener(new View.OnKeyListener() {
                    @Override
                    public boolean onKey(View v, int keyCode, KeyEvent event) {
                        if (isMappingMode && event.getAction() == KeyEvent.ACTION_DOWN) {
                            saveMapping(gbaKeyNames[mappingGbaKeyIndex], keyCode);
                            isMappingMode = false;
                            waitingDialog.dismiss();
                            Toast.makeText(GbaMainActivity.this, "绑定成功！GBA " + gbaKeyNames[mappingGbaKeyIndex] + " -> 键码 " + keyCode, Toast.LENGTH_SHORT).show();
                            // Reset key listener
                            getWindow().getDecorView().setOnKeyListener(null);
                            return true;
                        }
                        return false;
                    }
                });
            }
        });
        
        builder.setPositiveButton("恢复默认", new android.content.DialogInterface.OnClickListener() {
            @Override
            public void onClick(android.content.DialogInterface dialog, int which) {
                prefs.edit().clear().apply();
                loadMappings();
                Toast.makeText(GbaMainActivity.this, "已恢复默认按键映射", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("关闭", null);
        builder.show();
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (isMappingMode) {
            return super.dispatchKeyEvent(event);
        }
        int keyCode = event.getKeyCode();
        int gbaKey = getMappedGbaKey(keyCode);
        if (gbaKey != -1) {
            boolean isDown = (event.getAction() == KeyEvent.ACTION_DOWN);
            nativeSendKey(gbaKey, isDown);
            return true;
        }
        return super.dispatchKeyEvent(event);
    }

    @Override
    public boolean dispatchGenericMotionEvent(MotionEvent event) {
        // Handle Bluetooth gamepad joysticks / hat axes (API 12+)
        if ((event.getSource() & InputDevice.SOURCE_JOYSTICK) != 0 &&
            event.getAction() == MotionEvent.ACTION_MOVE) {
            float xaxis = event.getAxisValue(MotionEvent.AXIS_X);
            float yaxis = event.getAxisValue(MotionEvent.AXIS_Y);
            float hatx = event.getAxisValue(MotionEvent.AXIS_HAT_X);
            float haty = event.getAxisValue(MotionEvent.AXIS_HAT_Y);

            // Map D-pad hat or left stick to GBA directions
            nativeSendAxis(xaxis, yaxis, hatx, haty);
            return true;
        }
        return super.dispatchGenericMotionEvent(event);
    }

    // Native bridge methods to recompiled C runtime
    private native void nativeSendKey(int gbaKey, boolean isDown);
    private native void nativeSendAxis(float x, float y, float hatX, float hatY);
}
