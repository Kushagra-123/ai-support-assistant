package com.kushagra.ai_support_assistant.service;

import com.kushagra.ai_support_assistant.model.DocumentLoadResponse;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.parser.apache.pdfbox.ApachePdfBoxDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Service;

/**
 * Ingests PDFs into the vector store by extracting text, creating chunks,
 * generating embeddings, and storing them for semantic retrieval.
 */
@Service
public class DocumentService {

    private static final Logger log =
            LoggerFactory.getLogger(DocumentService.class);

    private final EmbeddingModel embeddingModel;
    private final EmbeddingStore embeddingStore;
    private final ResourcePatternResolver resourcePatternResolver;

    // Injects the embedding model, vector store, and resource resolver required for document ingestion.
    public DocumentService(
            EmbeddingModel embeddingModel,
            EmbeddingStore embeddingStore,
            ResourcePatternResolver resourcePatternResolver) {

        this.embeddingModel = embeddingModel;
        this.embeddingStore = embeddingStore;
        this.resourcePatternResolver = resourcePatternResolver;
    }

    // Finds all PDFs in the documents directory and indexes each PDF into the vector store.
    public DocumentLoadResponse loadDocuments() {

        // Records the start time to measure how long document ingestion takes.
        long startedAt = System.nanoTime();

        try {

            // Finds all PDF files available under src/main/resources/documents.
            Resource[] pdfs =
                    resourcePatternResolver.getResources(
                            "classpath*:documents/*.pdf"
                    );

            int chunks = 0;

            // Processes each PDF and keeps track of the total number of chunks created.
            for (Resource pdf : pdfs) {
                chunks += indexPdf(pdf);
            }

            // Logs the number of PDFs, chunks, and total processing time.
            log.info(
                    "Loaded {} PDFs into {} chunks in {} ms",
                    pdfs.length,
                    chunks,
                    elapsedMillis(startedAt)
            );

            // Returns a summary of the document ingestion operation.
            return new DocumentLoadResponse(
                    pdfs.length,
                    chunks,
                    "Documents loaded successfully"
            );

        } catch (IOException exception) {

            // Converts file-related errors into an application-level exception.
            throw new IllegalStateException(
                    "Unable to read the documents directory",
                    exception
            );
        }
    }

    // Processes a single PDF by extracting text, splitting it into chunks, generating embeddings, and storing them.
    private int indexPdf(Resource pdf) throws IOException {

        // Creates a temporary file because PDFBox requires a filesystem Path.
        Path temporaryPdf =
                java.nio.file.Files.createTempFile(
                        "support-document-",
                        ".pdf"
                );

        try (var input = pdf.getInputStream()) {

            // Copies the classpath PDF into the temporary file.
            java.nio.file.Files.copy(
                    input,
                    temporaryPdf,
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING
            );

            // Extracts the text from the PDF using Apache PDFBox.
            Document document =
                    FileSystemDocumentLoader.loadDocument(
                            temporaryPdf,
                            new ApachePdfBoxDocumentParser()
                    );

            // Splits the document into 500-character chunks with 50-character overlap.
            List<TextSegment> segments =
                    DocumentSplitters.recursive(500, 50)
                            .split(document);

            // Converts each text chunk into a numerical embedding vector.
            List<Embedding> embeddings =
                    embeddingModel.embedAll(segments).content();

            // Stores the embeddings along with their corresponding text chunks in the vector store.
            embeddingStore.addAll(embeddings, segments);

            // Logs how many chunks were created from the PDF.
            log.info(
                    "Indexed PDF '{}' as {} chunks",
                    pdf.getFilename(),
                    segments.size()
            );

            // Returns the number of chunks created for this PDF.
            return segments.size();

        } finally {

            // Deletes the temporary PDF after processing to avoid leaving unnecessary files.
            java.nio.file.Files.deleteIfExists(temporaryPdf);
        }
    }

    // Calculates the elapsed processing time in milliseconds.
    private Object elapsedMillis(long startedAt) {
        return (System.nanoTime() - startedAt) / 1_000_000;
    }
}
