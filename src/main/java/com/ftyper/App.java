package com.ftyper;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import com.ftyper.display.IPrinter;
import com.ftyper.display.TextFormatter;
import com.ftyper.render.ResultRender;
import com.ftyper.render.StartRender;
import com.ftyper.test.TypingTracker;
import com.ftyper.textGenerator.IProvider;
import com.ftyper.textGenerator.TextProvider;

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

public class App {

    public enum Phase {
        START,
        BOX,
        RESULT
    }

    public Phase phase = Phase.START;

    public Cursor cursor = Cursor.getInstance();


    private int boxWidth = 50;
    private int boxHeight = 12;

    private StartRender startRender = new StartRender(this); 
    private ResultRender resultRender = new ResultRender(this);

    private IProvider provider = new TextProvider();
    private List<String> text = provider.generate(100);
    
    private IPrinter printer = new TextFormatter();
    private List<String> inputBuffer = printer.print(text, boxWidth-3);

    public TypingTracker tracker = new TypingTracker(inputBuffer);
    
    public long timer;
    

    public static void main(String[] args) throws Exception {

        App app = new App();
        app.run();
    }

    public void run() throws Exception {
        try (TuiRunner tui = TuiRunner.create()) {
            tui.run(
                (event, runner) -> {
                    if (event instanceof KeyEvent key) {
                        return handleKey(key, runner);
                    }
                    if (event instanceof MouseEvent mouse) {
                        return handleMouse(mouse, runner);
                    }
                    if (this.phase == Phase.BOX){
                      if (Instant.now().getEpochSecond()-timer >= 60) 
                        this.phase = Phase.RESULT;
                      return true;
                    }
                    return false;
                },
                frame -> {

                  Rect area = frame.area();
                  var buffer = frame.buffer();

                  switch (this.phase) {
                      case START -> startRender.render(area, buffer);
                      case BOX -> {
                        renderCenteredBox(frame, area, buffer);
                      }
                      case RESULT -> resultRender.render(area, buffer);
                  }
                }
            );
        }
    }



    private boolean handleKey(KeyEvent key, TuiRunner runner) {
        int codePoint = key.codePoint();
        // Logger.logKey(key);

        if (key.isCtrlC()) {
            runner.quit();
            return true;
        }

        switch(this.phase) {
          case START :{
            timer = Instant.now().getEpochSecond();
            return startRender.handleKey(key, runner);
          }
          case BOX : {

            if (key.hasCtrl() && Character.toChars(codePoint)[0] == 'r') {
              return restartTest();
            } else if (Character.isLetter(codePoint) || Character.isSpaceChar(codePoint) || !Character.isISOControl(codePoint)) {
              return tracker.typeChar(Character.toChars(codePoint)[0]);
            } else if (key.isDeleteBackward()) {
              return tracker.backspace();
            }
            return false;
          }
          case RESULT : {
            return resultRender.handleKey(key, runner);
          }
        }
        return false;
    }

    private boolean handleMouse(MouseEvent mouse, TuiRunner runner) {
        int mx = mouse.x();
        int my = mouse.y();

        if (this.phase == Phase.START) {
          startRender.handleMouse(mouse, runner);
        } else if (this.phase == Phase.BOX && mouse.isClick()) {
            cursor.cursorX = mx;
            cursor.cursorY = my;
            return true;
        } else if (this.phase == Phase.RESULT) {
          return resultRender.handleMouse(mouse, runner);
        }
        return false;
    }


    private void renderCenteredBox(Frame frame, Rect area, Buffer buffer) {

        int boxX = area.x() + Math.max(0, (area.width() - boxWidth) / 2);
        int boxY = area.y() + Math.max(0, (area.height() - boxHeight) / 2);
        Rect boxArea = new Rect(boxX, boxY, boxWidth, boxHeight);

        Block box = Block.builder()
            .title("Workspace Box")
            .borders(Borders.ALL)
            .borderStyle(Style.EMPTY.fg(Color.BLUE))
            .build();
        box.render(boxArea, buffer);

        Rect inner = box.inner(boxArea);
        if (inner.width() <= 0 || inner.height() <= 0) {
            return;
        }

        Long seconds = Instant.now().getEpochSecond()-timer;
        String timerText = String.valueOf(seconds) + "s";
        if (boxY > area.y() && boxWidth >= timerText.length()) {
            buffer.setString(boxX + boxWidth - timerText.length(), boxY - 1, timerText, Style.EMPTY.fg(Color.CYAN).bold());
        }

        Paragraph content = Paragraph.builder()
            .text(buildStyledText(inputBuffer, tracker.getStatuses()))
            .build();
        content.render(inner, buffer);

        cursor.cursorX = Math.max(0, Math.min(inner.width() - 1, cursor.cursorX));
        cursor.cursorY = Math.max(0, Math.min(inner.height() - 1, cursor.cursorY));

        int screenCursorX = inner.x() + cursor.cursorX;
        int screenCursorY = inner.y() + cursor.cursorY;
      
        frame.setCursorPosition(screenCursorX, screenCursorY);

        String status = String.format("Box Cursor: (%d, %d) inside %dx%d",
            cursor.cursorX, cursor.cursorY, inner.width(), inner.height());
        int statusY = Math.min(area.y() + area.height() - 1, boxY + boxHeight);
        buffer.setString(boxX, statusY, status, Style.EMPTY.fg(Color.GRAY));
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
    public static boolean contains(Rect rect, int x, int y) {
        return x >= rect.x()
            && x < rect.x() + rect.width()
            && y >= rect.y()
            && y < rect.y() + rect.height();
    }

    public boolean restartTest() {
      this.text = provider.generate(100);
      this.inputBuffer = printer.print(text, boxWidth-3);
      this.tracker = new TypingTracker(inputBuffer);
      cursor.cursorX = cursor.cursorY = 0;
      this.timer = Instant.now().getEpochSecond();
      return true;
    }


}
