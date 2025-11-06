package org.example.github;

import org.apache.lucene.analysis.Tokenizer;
import org.apache.lucene.analysis.tokenattributes.CharTermAttribute;
import org.apache.lucene.analysis.tokenattributes.OffsetAttribute;

import java.io.IOException;

public final class CharacterTokenizer extends Tokenizer {
    private final CharTermAttribute charTermAttr = addAttribute(CharTermAttribute.class);
    private final OffsetAttribute offsetAttr = addAttribute(OffsetAttribute.class);

    private int offset = 0;

    @Override
    public boolean incrementToken() throws IOException {
        clearAttributes();
        int c = input.read();
        if (c == -1) return false;

        charTermAttr.append((char) c);
        charTermAttr.setLength(1);
        offsetAttr.setOffset(offset, offset + 1);
        offset++;
        return true;
    }

    @Override
    public void reset() throws IOException {
        super.reset();
        offset = 0;
    }
}
