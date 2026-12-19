package android.webkit;
public class PermissionRequest { public int denied,granted; public void deny(){denied++;} public void grant(String[] r){granted++;} }
