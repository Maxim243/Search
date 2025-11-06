package org.example.github;

import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.TokenStream;
import org.apache.lucene.analysis.tokenattributes.CharTermAttribute;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.document.TextField;
import org.apache.lucene.index.*;
import org.apache.lucene.queryparser.classic.ParseException;
import org.apache.lucene.search.*;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.RAMDirectory;

import java.io.IOException;
import java.util.*;

public class GitHubTask {

    public static void main(String[] args) throws IOException, ParseException {
        Analyzer analyzer = new PathAnalyzer();

        Directory directory = createInMemoryDocument(analyzer);

        search(analyzer, "lqd///gif", "path", directory);
    }

    private static Directory createInMemoryDocument(Analyzer analyzer) throws IOException {
        Directory directory = new RAMDirectory();
        IndexWriterConfig config = new IndexWriterConfig(analyzer);

        IndexWriter writer = new IndexWriter(directory, config);

        List<String> paths = List.of("lucene/queryparser/docs/xml/img/plus.gif",
                "lqdocsplgi",
                "lucene/queryparser/docs/xml/img/join.gif",
                "lucene/queryparser/docs/xml/img/minusbottom.gif");


        paths.forEach(path -> {
            Document doc = new Document();
            doc.add(new TextField("path", path, Field.Store.YES));
            try {
                writer.addDocument(doc);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });

        writer.close();

        return directory;
    }

    private static void search(Analyzer analyzer, String userQuery, String field, Directory directory) throws IOException, ParseException {
        IndexReader reader = DirectoryReader.open(directory);
        IndexSearcher searcher = new IndexSearcher(reader);

        List<String> analyzedUserTokens = analyzeTokens(analyzer, userQuery, field);

        Query finalQuery = buildQuery(analyzedUserTokens, field);

        TopDocs topDocs = searcher.search(finalQuery, 10);

        ScoreDoc scoreDoc = topDocs.scoreDocs[0];

        try {
            System.out.println(searcher.doc(scoreDoc.doc).get(field));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        reader.close();
        directory.close();
    }


    private static Query buildQuery(List<String> analyzedUserTokens, String field) {
        BooleanQuery.Builder builder = new BooleanQuery.Builder();

        analyzedUserTokens.forEach(token -> {

            if (token.equals("/") || token.equals(".")) {
                builder.add(new TermQuery(new Term(field, token)),
                        BooleanClause.Occur.SHOULD);
            } else {
                builder.add(new TermQuery(new Term(field, token)),
                        BooleanClause.Occur.MUST);
            }
        });

        return builder.build();
    }

    private static List<String> analyzeTokens(Analyzer analyzer, String userQuery, String field) {
        List<String> tokens = new ArrayList<>();
        try (TokenStream ts = analyzer.tokenStream(field, userQuery)) {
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
}
