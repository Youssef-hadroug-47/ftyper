package com.ftyper;

import java.util.List;

import com.ftyper.display.IPrinter;
import com.ftyper.display.TextFormatter;
import com.ftyper.render.ResultRender;
import com.ftyper.render.StartRender;
import com.ftyper.render.TypingRender;
import com.ftyper.test.TypingTracker;
import com.ftyper.textGenerator.IProvider;
import com.ftyper.textGenerator.TextProvider;

import dev.tamboui.layout.Rect;
import dev.tamboui.tui.TuiRunner;
import dev.tamboui.tui.event.KeyEvent;
import dev.tamboui.tui.event.MouseEvent;

public class App {

    public enum Phase {
        START,
        BOX,
        RESULT
    }

    public Phase phase = Phase.START;

    public Cursor cursor = Cursor.getInstance();

    private StartRender startRender = new StartRender(this);
    private TypingRender typingRender = new TypingRender(this);
    private ResultRender resultRender = new ResultRender(this);

    private IProvider provider = new TextProvider();
    private List<String> text;
    private IPrinter printer = new TextFormatter();
    public List<String> formattedText;

    public TypingTracker tracker;
    
    public long timer = 0L;

    private static final int DEFAULT_TEST_LEN = 15;
    private static final int TEST_WORDS_COUNT = 100;
    public static int testLen;
    

    public static void main(String[] args) throws Exception {

        if (args.length == 2) {
          if (args[0].equals("-n") || args[0].equals("--len")){
            try {
              App.testLen = Integer.valueOf(args[1]);
              if (App.testLen > 60 || App.testLen < 0) throw new NumberFormatException();
            } catch (NumberFormatException e) {
              System.out.println("Invalid argument: an integer between 15 and 60 is expected");
              return;
            }
          } else {
            System.out.println("Invalid argument");
            return ;
          }
        } else if (args.length == 1) {
            System.out.println("Invalid argument");
            return ;
        } else 
          App.testLen = DEFAULT_TEST_LEN;
        

        App app = new App();
        app.run();
    }

    public void run() throws Exception {
        try (TuiRunner tui = TuiRunner.builder().mouseCapture(true).build().runner();) {
            tui.run(
                (event, runner) -> {
                    if (event instanceof KeyEvent key) {
                        return handleKey(key, runner);
                    }
                    if (event instanceof MouseEvent mouse) {
                        return handleMouse(mouse, runner);
                    }
                    if (this.phase == Phase.BOX){
                        if (isFinished())
                          this.phase = Phase.RESULT;
                        return isTestStarted();
                    }
                    return false;
                },
                frame -> {

                  Rect area = frame.area();
                  var buffer = frame.buffer();

                  switch (this.phase) {
                      case START  ->  startRender.render(area, buffer);
                      case BOX    ->  {typingRender.setFrame(frame); typingRender.render(area, buffer);}
                      case RESULT ->  resultRender.render(area, buffer);
                  }
                }
            );
        }
    }



    private boolean handleKey(KeyEvent key, TuiRunner runner) {

        if (key.isCtrlC()) {
            runner.quit();
            return true;
        }

        switch(this.phase) {
          case START :{
            return startRender.handleKey(key, runner) && loadTest();
          }
          case BOX : {
            return typingRender.handleKey(key, runner);
          }
          case RESULT : {
            return resultRender.handleKey(key, runner);
          }
        }
        return false;
    }

    private boolean handleMouse(MouseEvent mouse, TuiRunner runner) {

        if (this.phase == Phase.START) {
          return startRender.handleMouse(mouse, runner) && loadTest();
        } else if (this.phase == Phase.BOX) {
          return typingRender.handleMouse(mouse, runner);
        } else if (this.phase == Phase.RESULT) {
          return resultRender.handleMouse(mouse, runner);
        }
        return false;
    }



    public static boolean contains(Rect rect, int x, int y) {
        return x >= rect.x()
            && x < rect.x() + rect.width()
            && y >= rect.y()
            && y < rect.y() + rect.height();
    }

    public Long timeNowSec() {
      return Math.round(System.nanoTime() * Math.pow(10, -9));
    }

    public boolean isFinished() {
      return timer != 0 && (timeNowSec()-timer >= testLen || tracker.isFinished());
    }

    public void setTimer(Long second) {
      this.timer = second;
    }

    public void setPhase(Phase phase) {
      this.phase = phase;
    }

    public boolean loadTest() {
      this.text = provider.generate(TEST_WORDS_COUNT);
      this.formattedText = printer.format(text, typingRender.getBoxWidth()-2);
      this.tracker = new TypingTracker(this, formattedText);
      cursor.cursorX = cursor.cursorY = 0;
      this.setTimer(0L);;
      return true;
    }

    public boolean isTestStarted() {
      return timer != 0;
    }

    public boolean startTest() {
      this.timer = timeNowSec();
      return true;
    }


}
