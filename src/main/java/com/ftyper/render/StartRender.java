package com.ftyper.render;

import java.time.Instant;

import com.ftyper.App;
import com.ftyper.App.Phase;
import dev.tamboui.buffer.Buffer;
import dev.tamboui.layout.Rect;
import dev.tamboui.style.Color;
import dev.tamboui.style.Style;
import dev.tamboui.text.Text;
import dev.tamboui.tui.TuiRunner;
import dev.tamboui.tui.event.KeyEvent;
import dev.tamboui.tui.event.MouseEvent;
import dev.tamboui.widgets.block.Block;
import dev.tamboui.widgets.block.Borders;
import dev.tamboui.widgets.paragraph.Paragraph;

/**
 * StartRender
 */
public class StartRender implements IRender{

  public Rect startButtonRect = new Rect(0, 0, 0, 0);
  private static final String BUTTON_TEXT = "[ START ]";
  private App app;

  public StartRender(App app){
    this.app = app;
  }

  public boolean handleKey(KeyEvent key, TuiRunner runner) {
    
    if ( key.isConfirm()) {
      app.timer = Instant.now().getEpochSecond();
      app.phase = Phase.BOX;
      return true;
    }
    
    return false;
  }

  public boolean handleMouse(MouseEvent mouse, TuiRunner runner) {

    int mx = mouse.x();
    int my = mouse.y();
    if ( mouse.isClick() && App.contains(startButtonRect, mx, my)) {
        app.timer = Instant.now().getEpochSecond();
        app.phase = Phase.BOX;
        return true;
    }
    return false;
  }

  public void render(Rect area, Buffer buffer) {

      int btnWidth = 18;
      int btnHeight = 3;
      int btnX = area.x() + Math.max(0, (area.width() - btnWidth) / 2);
      int btnY = area.y() + Math.max(0, (area.height() - btnHeight) / 2);

      startButtonRect = new Rect(btnX, btnY, btnWidth, btnHeight);

      Color borderColor = Color.CYAN;
      Block buttonBox = Block.builder()
          .borders(Borders.ALL)
          .borderStyle(Style.EMPTY.fg(borderColor))
          .build();
      buttonBox.render(startButtonRect, buffer);

      Rect inner = buttonBox.inner(startButtonRect);
      if (inner.width() > 0 && inner.height() > 0) {
          String displayedText = BUTTON_TEXT;
          Style textStyle = Style.EMPTY.bold().fg(Color.GREEN);

          int padLeft = Math.max(0, (inner.width() - displayedText.length()) / 2);
          int padTop = Math.max(0, (inner.height() - 1) / 2);
          Rect labelRect = new Rect(
              inner.x() + padLeft,
              inner.y() + padTop,
              Math.min(displayedText.length(), inner.width()),
              1
          );

          Paragraph label = Paragraph.builder()
              .text(Text.from(displayedText))
              .style(textStyle)
              .build();
          label.render(labelRect, buffer);
      }

      String hint = "Click START or press Enter (Ctrl+C to quit)";
      int hintX = area.x() + Math.max(0, (area.width() - hint.length()) / 2);
      int hintY = Math.min(area.y() + area.height() - 1, btnY + btnHeight + 1);
      if (hintY >= area.y() && hintX >= area.x()) {
          buffer.setString(hintX, hintY, hint, Style.EMPTY.fg(Color.DARK_GRAY));
      }

  }


  
}
