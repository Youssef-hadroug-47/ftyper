package com.ftyper.log;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;

import dev.tamboui.tui.event.KeyEvent;

public class Logger {
    private static final Path KEY_LOG_PATH = Path.of(System.getProperty("user.home"), "key-debug.log");

    public static  void logKey(KeyEvent key) {
      int cp = key.codePoint();
      String printableChar = (cp > 0 && !Character.isISOControl(cp))
          ? new String(Character.toChars(cp))
          : "<ctrl/0x" + Integer.toHexString(cp) + ">";
      String line = String.format(
          "%s | raw=%s | code=%s | char='%s' (int=%d) | ctrl=%s alt=%s%n",
          Instant.now(),
          key,
          key.code(),
          printableChar,
          cp,
          key.codePoint(),
          key.hasCtrl(),
          key.hasAlt()
      );

      try {
          Files.writeString(
              KEY_LOG_PATH,
              line,
              StandardCharsets.UTF_8,
              StandardOpenOption.CREATE,
              StandardOpenOption.APPEND
          );
      } catch (IOException ignored) {
          // Ignore debug logging errors so TUI execution is unaffected
      }
    }

    public static void logString(String s) throws IOException{
          Files.writeString(
              KEY_LOG_PATH,
              s,
              StandardCharsets.UTF_8,
              StandardOpenOption.CREATE,
              StandardOpenOption.APPEND
          );
    }

}
