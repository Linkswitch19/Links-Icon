package it.arcana.sakura.chibi;

final class PackUpdate {
  static boolean needed(long app,long pack){
    return pack>0 && app>pack;
  }
  static boolean completed(long before,long after){
    return before>=0 && after>before;
  }
}
