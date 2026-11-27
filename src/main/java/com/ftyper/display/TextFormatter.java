package com.ftyper.display;

import java.util.ArrayList;
import java.util.List;

import com.ftyper.log.Logger;

public class TextFormatter implements  IPrinter {


  public List<String> print(List<String> text, int width) {
    List<String> out = new ArrayList<>();
    String line = "";
    int col = 0;
    try {
    Logger.logString("===========================================================================\n");
    } catch (Exception e) {}
    for (String t: text) {
      int len = t.length();
      try {
      Logger.logString(
          "word: " + t + ", length: " + String.valueOf(t.length()) + ", Remaining space: " + String.valueOf(width - col) + "\n");
      } catch (Exception e) {}

      if (col != 0 && width - col >= len + 1) {
         line += " " + t;
         col += len + 1;
      }
      else {
        if (col != 0 ) out.add(line);
        
        while (len >= width) {
          out.add(t.substring(0, width));
          line = "";
          len -= width;
          col = len > 0 ? len : len + width ;
        }
        if (len <= width) {
          line = t;
          col = len;
        }
      }

    }
    if (line != "")
      out.add(line);
    return out;
  }


}
