package com.ftyper.textGenerator;

import java.util.List;

public class HardCoded implements IProvider{

  public List<String> generate(int n) {

    String input = "ago stomach stayed foot though normal apart right only okay taking way especially questions conversation frowned started dark stuff pair whispered against changed round softly however fine thank many piece black thinking explained part took conversation ran";

    return List.of(input.split(" "));
  }
  
}
