package org.example.proximity;

import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.TokenStream;
import org.apache.lucene.analysis.core.WhitespaceAnalyzer;
import org.apache.lucene.analysis.tokenattributes.CharTermAttribute;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.document.TextField;
import org.apache.lucene.index.*;
import org.apache.lucene.search.*;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.RAMDirectory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class ProximitySearchTask {

    public static void main(String[] args) throws IOException {
        Analyzer analyzer = new WhitespaceAnalyzer();
        Directory directory = createInMemoryDocument(analyzer);
        search(analyzer, directory, "to", "content", 10);
    }


    private static Directory createInMemoryDocument(Analyzer analyzer) throws IOException {
        Directory directory = new RAMDirectory();
        IndexWriterConfig config = new IndexWriterConfig(analyzer);
        IndexWriter writer = new IndexWriter(directory, config);

        Map<String, String> files = Map.of(
                "file1", "to be or not to be that is the question",
                "file2", "make a long story short",
                "file3", "see eye to eye");


        files.forEach((key, value) -> {
            Document doc = new Document();
            doc.add(new TextField("fileName", key, Field.Store.YES));
            doc.add(new TextField("content", value, Field.Store.YES));
            try {
                writer.addDocument(doc);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });


        writer.close();

        return directory;
    }

    private static List<String> analyzeAndGetTokens(Analyzer analyzer, String field, String text) {
        List<String> tokens = new ArrayList<>();
        try (TokenStream ts = analyzer.tokenStream(field, text)) {
            ts.reset();
            CharTermAttribute attr = ts.addAttribute(CharTermAttribute.class);
            while (ts.incrementToken()) {
                tokens.add(attr.toString());
            }
            ts.end();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return tokens;
    }

    private static PhraseQuery buildPhraseQuery(List<String> tokens, String field, int slop) {
        PhraseQuery.Builder builder = new PhraseQuery.Builder();
        builder.setSlop(slop);

        tokens.forEach((token) -> builder.add(new Term(field, token)));
        return builder.build();
    }

    private static PrefixQuery buildPrefixQuery(List<String> tokens, String field) {
        String lastToken = tokens.get(tokens.size() - 1);

        return new PrefixQuery(new Term(field, lastToken));
    }

    private static BooleanQuery buildFinalQuery(PhraseQuery phraseQuery, PrefixQuery prefixQuery) {
        BooleanQuery.Builder builder = new BooleanQuery.Builder();
        builder.add(phraseQuery, BooleanClause.Occur.SHOULD);
        builder.add(prefixQuery, BooleanClause.Occur.SHOULD);

        return builder.build();
    }

    public static void search(Analyzer analyzer, Directory directory, String userQuery, String field, Integer slop)
            throws IOException {
        IndexReader reader = DirectoryReader.open(directory);
        IndexSearcher searcher = new IndexSearcher(reader);

        List<String> analyzedTokens = analyzeAndGetTokens(analyzer, field, userQuery);
        PhraseQuery phraseQuery = buildPhraseQuery(analyzedTokens, field, slop);
        PrefixQuery prefixQuery = buildPrefixQuery(analyzedTokens, field);

        BooleanQuery finalQuery = buildFinalQuery(phraseQuery, prefixQuery);

        TopDocs topDoc = searcher.search(finalQuery, 20);

        Arrays.asList(topDoc.scoreDocs).forEach((scoreDoc) -> {
            try {
                System.out.println(searcher.doc(scoreDoc.doc).get(field));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }
}
