package org.example.concat;

import org.apache.lucene.analysis.*;
import org.apache.lucene.analysis.core.WhitespaceTokenizer;

public class ConcatStopAnalyzer extends Analyzer {
    private final CharArraySet stopWords;
    private final String delimiter;

    public ConcatStopAnalyzer(CharArraySet stopWords, String delimiter) {
        this.stopWords = stopWords;
        this.delimiter = delimiter;
    }

    @Override
    protected TokenStreamComponents createComponents(String fieldName) {
        Tokenizer tokenizer = new WhitespaceTokenizer();
        TokenStream filter = new StopFilter(tokenizer, stopWords);
        filter = new ConcatenateTokenFilter(filter, delimiter);

        return new TokenStreamComponents(tokenizer, filter);
    }
}
