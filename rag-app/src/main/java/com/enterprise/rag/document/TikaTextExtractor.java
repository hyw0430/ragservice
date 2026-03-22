package com.enterprise.rag.document;

import org.apache.tika.exception.TikaException;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.metadata.TikaCoreProperties;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.parser.Parser;
import org.apache.tika.sax.BodyContentHandler;
import org.xml.sax.SAXException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 使用 Apache Tika 抽取文本：PDF、Office（Word/Excel/PPT）、HTML、纯文本、CSV 等；
 * 图片依赖像素/元数据时可能无文本，需另行接入 OCR。
 */
public final class TikaTextExtractor {

    private static final Parser PARSER = new AutoDetectParser();
    private static final int MAX_CHARS = 12_000_000;

    private TikaTextExtractor() {
    }

    public static String extract(Path path) throws IOException, TikaException, SAXException {
        BodyContentHandler handler = new BodyContentHandler(MAX_CHARS);
        Metadata metadata = new Metadata();
        metadata.set(TikaCoreProperties.RESOURCE_NAME_KEY, path.getFileName().toString());
        ParseContext ctx = new ParseContext();
        try (InputStream in = Files.newInputStream(path)) {
            PARSER.parse(in, handler, metadata, ctx);
        }
        String text = handler.toString();
        if (text == null || text.isBlank()) {
            String mime = metadata.get(Metadata.CONTENT_TYPE);
            if (mime != null && mime.startsWith("image/")) {
                throw new IllegalArgumentException(
                        "图片未识别到可索引文本。纯扫描件可部署 Tesseract OCR 并在依赖中加入 tika-parser-ocr；"
                                + "或先转为含文本的 PDF/文档再入库。");
            }
            throw new IllegalArgumentException("未从文件中提取到文本（空文件或当前解析器无法抽取）: " + path.getFileName());
        }
        return text.trim();
    }
}
