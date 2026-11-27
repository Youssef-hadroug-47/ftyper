package com.ftyper.render;


import java.util.List;

import com.ftyper.App;
import com.ftyper.App.Phase;
import com.ftyper.test.TypingTracker;

import dev.tamboui.buffer.Buffer;
import dev.tamboui.layout.Rect;
import dev.tamboui.style.Color;
import dev.tamboui.style.Style;
import dev.tamboui.text.Line;
import dev.tamboui.text.Span;
import dev.tamboui.text.Text;
import dev.tamboui.tui.TuiRunner;
import dev.tamboui.tui.event.KeyEvent;
import dev.tamboui.tui.event.MouseEvent;
import dev.tamboui.widgets.block.Block;
import dev.tamboui.widgets.block.Borders;
import dev.tamboui.widgets.paragraph.Paragraph;

public class ResultRender implements IRender{

    private Rect exitButtonRect = new Rect(0, 0, 0, 0);
    private Rect reStartButtonRect = new Rect(0, 0, 0, 0);
    private App app;
    private boolean exit = false;

    public ResultRender(App app) {
      this.app = app;
    }

    public boolean handleKey(KeyEvent key, TuiRunner runner) {
      if (key.isConfirm()) {
        if (exit){
          runner.quit();
        } else {
          this.app.phase = Phase.BOX;
          this.app.restartTest();
        }
        return true;
      }
      if (key.isRight() || key.isLeft()) {
        exit = !exit;
        return true;
      }
      return false;
    }

    public boolean handleMouse(MouseEvent mouse, TuiRunner runner) {

      int mx = mouse.x();
      int my = mouse.y();
      if (!mouse.isClick()) {
          return false;
      }
      if (App.contains(reStartButtonRect, mx, my)) {
          this.app.phase = Phase.BOX;
          this.app.restartTest();
          return true;
      }
      if (App.contains(exitButtonRect, mx, my)) {
          runner.quit();
          return true;
      }
      return false;

    }
  
    public void render(Rect area, Buffer buffer) {
        int boxWidth = Math.min(54, Math.max(28, area.width() - 6));
        int boxHeight = Math.min(13, Math.max(9, area.height() - 4));

        int boxX = area.x() + Math.max(0, (area.width() - boxWidth) / 2);
        int boxY = area.y() + Math.max(0, (area.height() - boxHeight) / 2);
        Rect boxArea = new Rect(boxX, boxY, boxWidth, boxHeight);

        Block resultBox = Block.builder()
            .title(" Results ")
            .borders(Borders.ALL)
            .borderStyle(Style.EMPTY.fg(Color.CYAN))
            .build();
        resultBox.render(boxArea, buffer);

        Rect inner = resultBox.inner(boxArea);
        if (inner.width() <= 0 || inner.height() <= 0) {
            return;
        }

        computeResult computer = new computeResult(this.app.tracker);

        double wpm = computer.computeWpm();
        double accuracy = computer.computeAccuracy();

        List<Line> lines = List.of(
            Line.from(List.of(
                Span.styled("Speed (WPM): ", Style.EMPTY.fg(Color.GRAY)),
                Span.styled(String.format("%.1f WPM", wpm), Style.EMPTY.fg(Color.GREEN).bold())
            )),
            Line.from(List.of(
                Span.styled("Accuracy:    ", Style.EMPTY.fg(Color.GRAY)),
                Span.styled(String.format("%.1f%%", accuracy), Style.EMPTY.fg(Color.YELLOW).bold())
            )),
            Line.from(List.of(
                Span.styled(
                    String.format("Correct: %d  |  Incorrect: %d", computer.correctChars, computer.incorrectChars),
                    Style.EMPTY.fg(Color.DARK_GRAY)
                )
            ))
        );

        int statsHeight = Math.min(lines.size(), Math.max(1, inner.height() - 4));
        Rect statsRect = new Rect(inner.x() + 2, inner.y() + 1, Math.max(1, inner.width() - 4), statsHeight);
        Paragraph statsParagraph = Paragraph.builder()
            .text(Text.from(lines))
            .build();
        statsParagraph.render(statsRect, buffer);

        int btnWidth = 13;
        int btnHeight = 3;
        int gap = 4;
        int totalButtonsWidth = (btnWidth * 2) + gap;

        int buttonsStartX = inner.x() + Math.max(0, (inner.width() - totalButtonsWidth) / 2);
        int buttonsY = Math.min(inner.y() + inner.height() - btnHeight, statsRect.y() + statsHeight + 1);

        reStartButtonRect = new Rect(buttonsStartX, buttonsY, btnWidth, btnHeight);
        exitButtonRect = new Rect(buttonsStartX + btnWidth + gap, buttonsY, btnWidth, btnHeight);

        renderActionButton(buffer, reStartButtonRect, "[RESTART]",
            Style.EMPTY.fg(Color.GREEN),
            !exit ? Style.EMPTY.fg(Color.rgb(80,250,123)).bg(Color.rgb(20,65,36)) : Style.EMPTY.fg(Color.rgb(130,138,150)));
        renderActionButton(buffer, exitButtonRect, "[ EXIT ]",
            Style.EMPTY.fg(Color.RED),
            exit ? Style.EMPTY.fg(Color.rgb(255, 85, 85)).bg(Color.rgb(75,22,28)) : Style.EMPTY.fg(Color.rgb(130,138,150)));
    }



    private void renderActionButton(
        Buffer buffer,
        Rect btnRect,
        String labelText,
        Style border,
        Style text
    ) {
        if (btnRect.width() <= 0 || btnRect.height() <= 0) {
            return;
        }

        Block btnBox = Block.builder()
            .borders(Borders.ALL)
            .borderStyle(border)
            .build();
        btnBox.render(btnRect, buffer);

        Rect btnInner = btnBox.inner(btnRect);
        if (btnInner.width() > 0 && btnInner.height() > 0) {
            int textX = btnInner.x() + Math.max(0, (btnInner.width() - labelText.length()) / 2);
            int textY = btnInner.y() + Math.max(0, (btnInner.height() - 1) / 2);
            Paragraph label = Paragraph.builder()
                .text(Text.from(labelText))
                .style(text)
                .build();
            label.render(new Rect(textX, textY, Math.min(labelText.length(), btnInner.width()), 1), buffer);
        }
    }

    private class computeResult {
      private int correctChars;
      private int incorrectChars;

      public computeResult(TypingTracker tracker){
        List<String> lines = tracker.getLines();
        TypingTracker.CharStatus[][] statuses = tracker.getStatuses();
        boolean breaker = false;
        for (int i=0; i<statuses.length; i++){
          if (breaker) break;
          for (int j=0; j<statuses.length; j++) {
            if (lines.get(i).charAt(j) == ' ')
              continue;
            if (statuses[i][j] == TypingTracker.CharStatus.CORRECT)
              this.correctChars++;
            else if (statuses[i][j] == TypingTracker.CharStatus.INCORRECT)
              this.incorrectChars++;
            else if (statuses[i][j] == TypingTracker.CharStatus.UNTOUCHED)
              breaker = true;
          }
        }

      }
      public double computeAccuracy() {
        int attemptedChars = correctChars + incorrectChars;
        if (attemptedChars== 0) return 0.0;
        return 100*correctChars/(attemptedChars);
      }
      public double computeWpm() {
        return (correctChars)/5.00;
      }
    }
 
}
