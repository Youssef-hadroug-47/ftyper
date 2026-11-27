package com.ftyper.textGenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

import net.datafaker.Faker;

public class TextProvider implements  IProvider{
  
  public List<String> generate(int n){
    Faker faker = new Faker(Locale.ENGLISH);
    List<String> words = new ArrayList<>();
    Random rand = new Random();
    int type;

    for (int i=0; i<n ;i++) {
      type = rand.nextInt(4);
      switch (type) {
        case 0:
          words.add(faker.word().noun());
          break;
        case 1:
          words.add(faker.word().adverb());
          break;
        case 2:
          words.add(faker.word().adjective());
          break;
        case 3:
          words.add(faker.word().verb());
      }
    }
    return words;
  }
  
}
