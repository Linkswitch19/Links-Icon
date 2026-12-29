package it.arcana.sakura.chibi;

final class Luna {
  static final String ID="ic_amazon_luna";
  static final String PACKAGE="org.chromium.webapk.a3f8730c36ff65b23_v2";
  static boolean matches(String pkg,String label){
    return PACKAGE.equals(pkg)||(pkg.startsWith("org.chromium.webapk.")&&"Amazon Luna".equalsIgnoreCase(label.trim()));
  }
}
