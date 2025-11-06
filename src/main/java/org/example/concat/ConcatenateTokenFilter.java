package org.example.concat;

import org.apache.lucene.analysis.TokenFilter;
import org.apache.lucene.analysis.TokenStream;
import org.apache.lucene.analysis.tokenattributes.CharTermAttribute;

import java.io.IOException;

public final class ConcatenateTokenFilter extends TokenFilter {

    private final CharTermAttribute termAttr = addAttribute(CharTermAttribute.class);
    private final String delimiter;
    private boolean done = false;

    public ConcatenateTokenFilter(TokenStream input, String delimiter) {
        super(input);
        this.delimiter = delimiter;
    }

    @Override
    public boolean incrementToken() throws IOException {
        if (done) return false;

        StringBuilder sb = new StringBuilder();
        termAttr.setEmpty();

        while (input.incrementToken()) {
            if (sb.length() > 0) {
                sb.append(delimiter);
            }
            sb.append(termAttr.toString());
        }

        termAttr.setEmpty().append(sb.toString());
        done = true;
        return true;
    }

    @Override
    public void reset() throws IOException {
        super.reset();
        done = false;
    }
}
