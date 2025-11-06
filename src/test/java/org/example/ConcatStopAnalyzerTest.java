package org.example;

import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.CharArraySet;
import org.apache.lucene.analysis.TokenStream;
import org.apache.lucene.analysis.tokenattributes.CharTermAttribute;
import org.example.concat.ConcatStopAnalyzer;
import org.junit.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class ConcatStopAnalyzerTest {

    @Test
    public void concatStopAnalyzerTest() throws IOException {
        CharArraySet charArraySet = new CharArraySet(List.of("a", "an", "the", "to", "be", "or", "not", "is", "that"),
                true);

        Analyzer analyzer = new ConcatStopAnalyzer(charArraySet, " ");

        String text = "to be or not to be that is the question";
        String expected = "question";
        String actualToken = "";

        try (TokenStream ts = analyzer.tokenStream("field", text)) {
            CharTermAttribute attr = ts.addAttribute(CharTermAttribute.class);
            ts.reset();
            while (ts.incrementToken()) {
                actualToken = attr.toString();
                System.out.println(attr);
            }
            ts.end();
        }

        assertEquals(expected, actualToken);
    }
}
