package com.ftyper.render;


import java.util.ArrayList;
import java.util.List;

import com.ftyper.App;
import com.ftyper.Cursor;
import com.ftyper.test.TypingTracker;

import dev.tamboui.buffer.Buffer;
import dev.tamboui.layout.Rect;
import dev.tamboui.style.Color;
import dev.tamboui.style.Style;
import dev.tamboui.terminal.Frame;
import dev.tamboui.text.Line;
import dev.tamboui.text.Span;
import dev.tamboui.text.Text;
import dev.tamboui.tui.TuiRunner;
import dev.tamboui.tui.event.KeyEvent;
import dev.tamboui.tui.event.MouseEvent;
import dev.tamboui.widgets.block.Block;
import dev.tamboui.widgets.block.Borders;
import dev.tamboui.widgets.paragraph.Paragraph;
/**
 * TypingRender
 */
public class TypingRender implements  IRender{

    private int boxWidth;
    private int boxHeight;
    private Frame frame;
    private App app;
    private Cursor cursor;

    public TypingRender(App app) {
      this.app = app;
      this.cursor = Cursor.getInstance();
      this.boxWidth = 50;
    }

    public boolean handleKey(KeyEvent key, TuiRunner runner) {
      int codePoint = key.codePoint();

      if (key.hasCtrl() && Character.toChars(codePoint)[0] == 'r') {
        this.app.setTimer(0L);
        return this.app.loadTest();
      } else if (Character.isLetter(codePoint) || Character.isSpaceChar(codePoint) || !Character.isISOControl(codePoint)) {
        return this.app.tracker.typeChar(Character.toChars(codePoint)[0]);
      } else if (key.isDeleteBackward()) {
        return this.app.tracker.backspace();
      }
      return false;
    }

    public boolean handleMouse(MouseEvent mouse, TuiRunner runner) {
      return false;
    }


    public void render(Rect area, Buffer buffer) {
        boxWidth = Math.min(54, Math.max(28, area.width() - 6));
        boxHeight = Math.min(13, Math.max(9, area.height() - 4));

        int boxX = area.x() + Math.max(0, (area.width() - boxWidth) / 2);
        int boxY = area.y() + Math.max(0, (area.height() - boxHeight) / 2);
        Rect boxArea = new Rect(boxX, boxY, boxWidth, boxHeight);

        Block box = Block.builder()
            .title("Typing test")
            .borders(Borders.ALL)
            .borderStyle(Style.EMPTY.fg(Color.BLUE))
            .build();
        box.render(boxArea, buffer);

        Rect inner = box.inner(boxArea);
        if (inner.width() <= 0 || inner.height() <= 0) {
            return;
        }

        if (this.app.timer != 0) {
          Long seconds = this.app.timeNowSec()-this.app.timer;
          String timerText = String.valueOf(seconds) + "s";
          if (boxY > area.y() && boxWidth >= timerText.length()) {
              buffer.setString(boxX + boxWidth - timerText.length(), boxY - 1, timerText, Style.EMPTY.fg(Color.CYAN).bold());
          }
        }

        Paragraph content = Paragraph.builder()
            .text(buildStyledText(this.app.formattedText, this.app.tracker.getStatuses()))
            .build();
        content.render(inner, buffer);

        cursor.cursorX = Math.max(0, Math.min(inner.width() - 1, cursor.cursorX));
        cursor.cursorY = Math.max(0, Math.min(inner.height() - 1, cursor.cursorY));

        int screenCursorX = inner.x() + cursor.cursorX;
        int screenCursorY = inner.y() + cursor.cursorY;
      
        frame.setCursorPosition(screenCursorX, screenCursorY);

        String status = String.format("press Ctrl+r to reload text");
        int statusX = area.x() + Math.max(0, (area.width() - status.length()) / 2);
        int statusY = Math.min(area.y() + area.height() - 1, boxY + boxHeight);
        buffer.setString(statusX, statusY, status, Style.EMPTY.fg(Color.GRAY));
    }

    private Text buildStyledText(List<String> lines, TypingTracker.CharStatus[][] statuses) {
        List<Line> styledLines = new ArrayList<>(lines.size());

        for (int r = 0; r < lines.size(); r++) {
            String rowText = lines.get(r);
            List<Span> spans = new ArrayList<>(rowText.length());

            for (int c = 0; c < rowText.length(); c++) {
                String ch = String.valueOf(rowText.charAt(c));
                TypingTracker.CharStatus status = statuses[r][c];

                Style cellStyle = switch (status) {
                    case CORRECT -> Style.EMPTY.fg(Color.GREEN).bold();
                    case INCORRECT -> Style.EMPTY.fg(Color.RED).bold();
                    case UNTOUCHED -> Style.EMPTY.fg(Color.DARK_GRAY);
                };

                spans.add(Span.styled(ch, cellStyle));
            }

            styledLines.add(Line.from(spans));
        }

        return Text.from(styledLines);
    }

    public void setFrame (Frame frame) {
      this.frame = frame;
    }

    public int getBoxWidth() {
      return this.boxWidth;
    }

}
