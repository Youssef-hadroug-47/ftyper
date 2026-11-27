package com.ftyper;

public class Cursor {
    public int cursorX;
    public int cursorY;
    private static Cursor instance;

    private Cursor() {
      cursorX = cursorY = 0;
    }

    public static Cursor getInstance() {
      if (instance == null) {
        instance = new Cursor();
      }
      return instance;
    }

}
