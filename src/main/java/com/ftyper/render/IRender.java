package com.ftyper.render;

import dev.tamboui.buffer.Buffer;
import dev.tamboui.layout.Rect;
import dev.tamboui.tui.TuiRunner;
import dev.tamboui.tui.event.KeyEvent;
import dev.tamboui.tui.event.MouseEvent;

/**
 * IRender
 */
public interface IRender {
  
  public boolean handleKey(KeyEvent key, TuiRunner runner);
  public boolean handleMouse(MouseEvent key, TuiRunner runner);
  public void render(Rect area, Buffer buffer);
 
}
