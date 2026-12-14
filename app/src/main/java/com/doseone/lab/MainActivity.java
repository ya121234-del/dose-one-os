package com.doseone.lab;
import android.Manifest;
import android.app.Activity;
import android.bluetooth.*;
import android.bluetooth.le.*;
import android.content.pm.PackageManager;
import android.os.*;
import android.webkit.*;
import android.view.WindowManager;
import android.view.View;
import android.content.Intent;
import android.provider.Settings;
import java.util.*;
import java.nio.charset.StandardCharsets;
import org.json.JSONObject;

public class MainActivity extends Activity {
    static final UUID SERVICE=UUID.fromString("a3f70001-9451-4f3b-a870-1d055e000001");
    static final UUID STATUS=UUID.fromString("a3f70002-9451-4f3b-a870-1d055e000001");
    final Handler h=new Handler(Looper.getMainLooper());
    UpdateClient updater; WebView web; BluetoothAdapter adapter; BluetoothLeScanner scanner; BluetoothGatt gatt;
    BluetoothGattCharacteristic characteristic; boolean active, scanning, asked;
    String state="기기 연결 안 됨";
    @Override public void onCreate(Bundle b){super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        immersive(); updater=new UpdateClient(this); web=new WebView(this); web.setWebChromeClient(new WebChromeClient()); web.getSettings().setUseWideViewPort(true); web.getSettings().setLoadWithOverviewMode(false); web.getSettings().setJavaScriptEnabled(true); web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setAllowFileAccess(false); web.getSettings().setAllowContentAccess(false);
        web.setWebViewClient(new WebViewClient(){@Override public void onPageFinished(WebView v,String url){show(state);}
            @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return true;}});
        web.addJavascriptInterface(new Object(){@JavascriptInterface public void checkUpdate(){h.post(()->updater.check());}
        @JavascriptInterface public void homeSettings(){h.post(()->openSetting(Settings.ACTION_HOME_SETTINGS));}
        @JavascriptInterface public void wifiSettings(){h.post(()->openSetting(Settings.ACTION_WIFI_SETTINGS));}
        @JavascriptInterface public void bluetoothSettings(){h.post(()->openSetting(Settings.ACTION_BLUETOOTH_SETTINGS));}
        @JavascriptInterface public void retryLink(){h.post(()->{asked=false;reset();begin();});}
        @JavascriptInterface public void systemSettings(){h.post(()->openSetting(Settings.ACTION_SETTINGS));}},"DoseUpdate"); setContentView(web); web.loadUrl("file:///android_asset/index.html");
        BluetoothManager m=(BluetoothManager)getSystemService(BLUETOOTH_SERVICE); adapter=m==null?null:m.getAdapter();
    }
    private void immersive(){
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
    }
    @Override public void onWindowFocusChanged(boolean focus){super.onWindowFocusChanged(focus);if(focus)immersive();}
    private void openSetting(String action){try{startActivity(new Intent(action));}catch(android.content.ActivityNotFoundException e){startActivity(new Intent(Settings.ACTION_SETTINGS));}}
    void show(String s){state=s; if(web!=null)web.evaluateJavascript("window.doseLink && window.doseLink("+JSONObject.quote(s)+")",null);}
    String[] permissions(){return Build.VERSION.SDK_INT>=31?new String[]{Manifest.permission.BLUETOOTH_SCAN,Manifest.permission.BLUETOOTH_CONNECT}:new String[]{Manifest.permission.ACCESS_FINE_LOCATION};}
    boolean allowed(){for(String p:permissions())if(checkSelfPermission(p)!=PackageManager.PERMISSION_GRANTED)return false;return true;}
    @Override protected void onResume(){super.onResume();immersive();active=true;begin();}
    @Override protected void onPause(){active=false;reset();state="기기 연결 안 됨";super.onPause();}
    @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(active)begin();}
    void begin(){if(!active||gatt!=null||scanning)return;
        if(!allowed()){show("블루투스 권한 필요");if(!asked){asked=true;requestPermissions(permissions(),1);}return;}
        try{if(adapter==null){show("BLE 미지원");return;}if(!adapter.isEnabled()){show("블루투스를 켜 주세요");retry();return;}
            scanner=adapter.getBluetoothLeScanner();if(scanner==null){retry();return;}
            scanning=true;show("시험 기기 검색 중");
            scanner.startScan(Collections.singletonList(new ScanFilter.Builder().setServiceUuid(new ParcelUuid(SERVICE)).build()),new ScanSettings.Builder().setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY).build(),scan);
            h.postDelayed(timeout,10000);
        }catch(RuntimeException e){fail("검색 오류");}}
    final Runnable timeout=()->fail("시험 기기 응답 없음");
    final Runnable again=()->begin();
    final Runnable poll=()->{try{if(active&&gatt!=null&&characteristic!=null){if(!gatt.readCharacteristic(characteristic)){fail("상태 읽기 실패");return;}h.postDelayed(timeout,5000);}}catch(RuntimeException e){fail("상태 읽기 오류");}};
    void retry(){h.removeCallbacks(again);if(active)h.postDelayed(again,5000);}
    void stopScan(){if(scanning){scanning=false;try{if(scanner!=null)scanner.stopScan(scan);}catch(RuntimeException ignored){}}}
    void reset(){h.removeCallbacksAndMessages(null);stopScan();BluetoothGatt old=gatt;gatt=null;characteristic=null;if(old!=null)try{old.close();}catch(RuntimeException ignored){}}
    void fail(String msg){reset();show(msg);retry();}
    final ScanCallback scan=new ScanCallback(){@Override public void onScanResult(int type,ScanResult r){h.post(()->{if(!active||!scanning)return;stopScan();h.removeCallbacks(timeout);show("시험 기기 접속 중");try{gatt=r.getDevice().connectGatt(MainActivity.this,false,callback,BluetoothDevice.TRANSPORT_LE);if(gatt==null){fail("접속 실패");return;}h.postDelayed(timeout,10000);}catch(RuntimeException e){fail("접속 오류");}});}
        @Override public void onScanFailed(int error){h.post(()->{if(active&&scanning)fail("BLE 검색 실패");});}};
    final BluetoothGattCallback callback=new BluetoothGattCallback(){
        @Override public void onConnectionStateChange(BluetoothGatt g,int status,int newState){h.post(()->{if(!active||g!=gatt)return;if(status!=BluetoothGatt.GATT_SUCCESS||newState!=BluetoothProfile.STATE_CONNECTED){fail("연결 끊김 · 재검색 대기");return;}try{if(!g.discoverServices())fail("서비스 검색 실패");}catch(RuntimeException e){fail("서비스 오류");}});}
        @Override public void onServicesDiscovered(BluetoothGatt g,int status){h.post(()->{if(!active||g!=gatt)return;h.removeCallbacks(timeout);BluetoothGattService s=g.getService(SERVICE);characteristic=s==null?null:s.getCharacteristic(STATUS);if(status!=BluetoothGatt.GATT_SUCCESS||characteristic==null){fail("시험 프로토콜 불일치");return;}poll.run();});}
        @Override public void onCharacteristicRead(BluetoothGatt g,BluetoothGattCharacteristic c,int status){byte[] value=c.getValue();String v=value==null?"":new String(value,StandardCharsets.UTF_8);h.post(()->{if(!active||g!=gatt||!STATUS.equals(c.getUuid()))return;h.removeCallbacks(timeout);if(status!=BluetoothGatt.GATT_SUCCESS||!"DOSE-LAB-03".equals(v)){fail("시험 응답 불일치");return;}show("BLE 시험 연결 · 제어 잠금");h.postDelayed(poll,3000);});}
    };
}
