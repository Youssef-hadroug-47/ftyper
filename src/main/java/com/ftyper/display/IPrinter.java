package com.ftyper.display;

import java.util.List;


public interface IPrinter {

  List<String> format(List<String> text, int width);
}
