package com.doseone.lab;
import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.util.Base64;
import java.io.*;
import java.net.*;
import java.security.*;
import javax.net.ssl.HttpsURLConnection;
final class UpdateClient {
 final Activity a; final Handler h=new Handler(Looper.getMainLooper()); boolean busy; UpdateManifest pending;
 UpdateClient(Activity a){this.a=a;}
 boolean alive(){return !a.isFinishing()&&!a.isDestroyed();}
 void message(String text){if(alive())new AlertDialog.Builder(a).setTitle("DOSE ONE 업데이트").setMessage(text).setPositiveButton("확인",null).show();}
 HttpsURLConnection connect(String url)throws Exception{HttpsURLConnection c=(HttpsURLConnection)UpdateManifest.https(url).toURL().openConnection();c.setConnectTimeout(10000);c.setReadTimeout(15000);c.setInstanceFollowRedirects(false);if(c.getResponseCode()!=200){c.disconnect();throw new IOException("HTTP status");}return c;}
 byte[] get(String url,int max)throws Exception{HttpsURLConnection c=connect(url);try(InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1){if(out.size()+n>max)throw new IOException("size");out.write(buf,0,n);}return out.toByteArray();}finally{c.disconnect();}}
 void check(){if(busy)return;if(UpdateConfig.MANIFEST_URL.isEmpty()||UpdateConfig.PUBLIC_KEY.isEmpty()){message("배포 서버가 아직 설정되지 않았습니다. 현재 버전은 그대로 사용할 수 있습니다.");return;}
 busy=true;new Thread(()->{try{byte[] body=get(UpdateConfig.MANIFEST_URL,8192);byte[] sig=get(UpdateConfig.MANIFEST_URL+".sig",1024);UpdateManifest m=UpdateManifest.verify(body,sig,Base64.decode(UpdateConfig.PUBLIC_KEY,Base64.DEFAULT),UpdateConfig.CURRENT,UpdateConfig.MANIFEST_URL);h.post(()->{busy=false;if(!alive())return;if(!m.newer(UpdateConfig.CURRENT)){message("현재 버전이 최신이거나 제공된 버전이 이전 버전입니다.");return;}new AlertDialog.Builder(a).setTitle("새 버전 "+m.name).setMessage("검증된 업데이트를 다운로드할까요? 실제 모터 제어는 잠금 상태입니다.").setNegativeButton("나중에",null).setPositiveButton("다운로드",(d,w)->download(m)).show();});}catch(Exception e){h.post(()->{busy=false;message("업데이트 확인 실패. 인터넷 또는 배포 서명을 확인하세요. 기존 앱은 유지됩니다.");});}}).start();}
 void download(UpdateManifest m){if(busy)return;busy=true;new Thread(()->{File temp=new File(a.getCacheDir(),"dose_update.tmp");try{MessageDigest digest=MessageDigest.getInstance("SHA-256");HttpsURLConnection c=connect(m.url);try(InputStream in=c.getInputStream();FileOutputStream out=new FileOutputStream(temp)){byte[] buf=new byte[16384];int n;long size=0;while((n=in.read(buf))!=-1){size+=n;if(size>100L*1024*1024)throw new IOException("size");digest.update(buf,0,n);out.write(buf,0,n);}}finally{c.disconnect();}if(!UpdateManifest.hex(digest.digest()).equals(m.sha256))throw new SecurityException("hash");File apk=new File(a.getCacheDir(),"dose_update.apk");if(!temp.renameTo(apk))throw new IOException("rename");android.content.pm.PackageInfo info=a.getPackageManager().getPackageArchiveInfo(apk.getPath(),0);if(info==null||!a.getPackageName().equals(info.packageName)||info.versionCode!=m.version){apk.delete();throw new SecurityException("package/version");}h.post(()->{busy=false;pending=m;if(alive())new AlertDialog.Builder(a).setTitle("다운로드 검증 완료").setMessage("Android 설치 화면에서 직접 승인하세요. 기존 앱과 동일한 서명이어야 설치됩니다.").setNegativeButton("나중에",null).setPositiveButton("설치",(d,w)->install()).show();});}catch(Exception e){temp.delete();h.post(()->{busy=false;message("다운로드 또는 파일 검증 실패. 기존 앱은 유지됩니다.");});}}).start();}
 void install(){try{if(pending==null)return;if(Build.VERSION.SDK_INT>=26&&!a.getPackageManager().canRequestPackageInstalls()){message("Android 설정에서 이 앱의 설치 허용이 필요합니다. 허용 후 업데이트 확인을 다시 실행하세요.");return;}Intent i=new Intent(Intent.ACTION_VIEW);i.setDataAndType(Uri.parse("content://com.doseone.lab.update/verified.apk"),"application/vnd.android.package-archive");i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);a.startActivity(i);}catch(Exception e){message("Android 설치 화면을 열지 못했습니다.");}}
}
