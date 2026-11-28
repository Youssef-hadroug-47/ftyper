package com.ftyper.test;

import java.util.List;

import com.ftyper.App;
import com.ftyper.Cursor;
import com.ftyper.log.Logger;

public class TypingTracker {

    public enum CharStatus {
        UNTOUCHED,
        CORRECT,
        INCORRECT
    }

    private final List<String> lines;
    private final CharStatus[][] statuses;
    private final Cursor cursor = Cursor.getInstance();
    private boolean started = false;
    private App app;

    public TypingTracker(App app, List<String> lines) {
        this.app = app;
        this.lines = lines;
        this.statuses = new CharStatus[lines.size()][];

        for (int r = 0; r < lines.size(); r++) {
            int len = lines.get(r).length();
            this.statuses[r] = new CharStatus[len];
            for (int c = 0; c < len; c++) {
                this.statuses[r][c] = CharStatus.UNTOUCHED;
            }
        }
    }

    /**
     * Evaluates a typed character against the expected character at (cursor.cursorY, cursor.cursorX),
     * records its status, and advances the typing cursor if not at the end.
     */
    public boolean typeChar(char typed) {
        try {
          // Logger.logString("started: " + String.valueOf(started) + "\n");
        } catch (Exception e) {
          // TODO: handle exception
        }

        if (!started) {
          this.app.startTest();
          started = true;
        }

        if (isFinished()) {
            return false;
        }

        String currentLine = lines.get(cursor.cursorY);
        char expected = currentLine.charAt(cursor.cursorX);
        
        statuses[cursor.cursorY][cursor.cursorX] =
            (typed == expected) ? CharStatus.CORRECT : CharStatus.INCORRECT;

        advanceCursor();
        return true;
    }

    /**
     * Moves the cursor back one character and resets that slot back to UNTOUCHED.
     */
    public boolean backspace() {
        if (cursor.cursorY == 0 && cursor.cursorX == 0) {
            return false;
        }

        if (cursor.cursorX > 0) {
            cursor.cursorX--;
        } else {
            // Move to the last character of the previous non-empty line
            int prevLine = cursor.cursorY - 1;
            while (prevLine >= 0 && lines.get(prevLine).isEmpty()) {
                prevLine--;
            }
            if (prevLine < 0) {
                return false;
            }
            cursor.cursorY = prevLine;
            cursor.cursorX = Math.max(0, lines.get(cursor.cursorY).length() - 1);
        }

        statuses[cursor.cursorY][cursor.cursorX] = CharStatus.UNTOUCHED;
        return true;
    }

    private void advanceCursor() {
        // Skip any empty lines just in case
        while (cursor.cursorY < lines.size() && lines.get(cursor.cursorY).isEmpty()) {
            cursor.cursorY++;
            cursor.cursorX = 0;
        }
        if (cursor.cursorY >= lines.size()) {
            return;
        }

        if (cursor.cursorX + 1 < lines.get(cursor.cursorY).length()) {
            cursor.cursorX++;
        } else {
            // Move to start of next non-empty line
            int nextLine = cursor.cursorY + 1;
            while (nextLine < lines.size() && lines.get(nextLine).isEmpty()) {
                nextLine++;
            }
            if (nextLine < lines.size()) {
                cursor.cursorY = nextLine;
                cursor.cursorX = 0;
            } else {
                // Reached end of all lines; clamp at last position
                cursor.cursorX = lines.get(cursor.cursorY).length();
            }
        }
    }

    public CharStatus getStatus(int line, int col) {
        return statuses[line][col];
    }

    public CharStatus[][] getStatuses() {
      return this.statuses;
    }

    public List<String> getLines() {
        return lines;
    }

    public boolean isFinished() {
        if (lines.isEmpty()) {
            return true;
        }
        int lastLine = lines.size() - 1;
        return cursor.cursorY == lastLine && cursor.cursorX >= lines.get(lastLine).length();
    }
}
