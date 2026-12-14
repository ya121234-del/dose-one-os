package com.doseone.lab;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.X509EncodedKeySpec;
public final class UpdateManifest {
 public final int version; public final String name, url, sha256;
 private UpdateManifest(int v,String n,String u,String h){version=v;name=n;url=u;sha256=h;}
 public static URI https(String s) throws Exception {
  URI u=new URI(s); if(!"https".equalsIgnoreCase(u.getScheme())||u.getHost()==null||u.getUserInfo()!=null||u.getFragment()!=null)throw new SecurityException("HTTPS required"); return u;
 }
 public static UpdateManifest verify(byte[] body,byte[] signature,byte[] publicKey,int current,String origin) throws Exception {
  if(body.length>8192||signature.length>1024)throw new SecurityException("oversize");
  Signature v=Signature.getInstance("SHA256withRSA"); v.initVerify(KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(publicKey)));v.update(body);if(!v.verify(signature))throw new SecurityException("signature");
  String[] a=new String(body,StandardCharsets.UTF_8).split("\n",-1);
  if(a.length!=6||!a[0].equals("DOSE-UPDATE-1")||!a[1].equals("com.doseone.lab")||!a[5].matches("[0-9a-f]{64}"))throw new SecurityException("format");
  int code=Integer.parseInt(a[2]);if(code<=0||!a[3].matches("[A-Za-z0-9. _-]{1,40}"))throw new SecurityException("version");
  // Line 4 contains the HTTPS APK URL; line 5 SHA256.
  URI dest=https(a[4]), src=https(origin); if(!src.getHost().equalsIgnoreCase(dest.getHost())||src.getPort()!=dest.getPort())throw new SecurityException("origin");
  return new UpdateManifest(code,a[3],a[4],a[5]);
 }
 public boolean newer(int current){return version>current;}
 public static String hex(byte[] b){StringBuilder s=new StringBuilder(); for(byte x:b)s.append(String.format(java.util.Locale.ROOT,"%02x",x&255));return s.toString();}
}
