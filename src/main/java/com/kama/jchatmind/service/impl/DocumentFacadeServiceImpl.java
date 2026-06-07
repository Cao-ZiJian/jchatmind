package com.kama.jchatmind.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.kama.jchatmind.converter.DocumentConverter;
import com.kama.jchatmind.exception.BizException;
import com.kama.jchatmind.mapper.ChunkBgeM3Mapper;
import com.kama.jchatmind.mapper.DocumentMapper;
import com.kama.jchatmind.model.dto.DocumentDTO;
import com.kama.jchatmind.model.entity.ChunkBgeM3;
import com.kama.jchatmind.model.entity.Document;
import com.kama.jchatmind.model.request.CreateDocumentRequest;
import com.kama.jchatmind.model.request.UpdateDocumentRequest;
import com.kama.jchatmind.model.response.CreateDocumentResponse;
import com.kama.jchatmind.model.response.GetDocumentsResponse;
import com.kama.jchatmind.model.vo.DocumentVO;
import com.kama.jchatmind.service.DocumentFacadeService;
import com.kama.jchatmind.service.DocumentStorageService;
import com.kama.jchatmind.service.MarkdownParserService;
import com.kama.jchatmind.service.RagService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class DocumentFacadeServiceImpl implements DocumentFacadeService {

    private final DocumentMapper documentMapper;
    private final DocumentConverter documentConverter;
    private final DocumentStorageService documentStorageService;
    private final MarkdownParserService markdownParserService;
    private final RagService ragService;
    private final ChunkBgeM3Mapper chunkBgeM3Mapper;

    @Override
    public GetDocumentsResponse getDocuments() {
        List<Document> documents = documentMapper.selectAll();
        List<DocumentVO> result = new ArrayList<>();
        for (Document document : documents) {
            try {
                result.add(documentConverter.toVO(document));
            } catch (JsonProcessingException e) {
                throw new BizException("Failed to parse document metadata: " + e.getMessage());
            }
        }
        return GetDocumentsResponse.builder()
                .documents(result.toArray(new DocumentVO[0]))
                .build();
    }

    @Override
    public GetDocumentsResponse getDocumentsByKbId(String kbId) {
        List<Document> documents = documentMapper.selectByKbId(kbId);
        List<DocumentVO> result = new ArrayList<>();
        for (Document document : documents) {
            try {
                result.add(documentConverter.toVO(document));
            } catch (JsonProcessingException e) {
                throw new BizException("Failed to parse document metadata: " + e.getMessage());
            }
        }
        return GetDocumentsResponse.builder()
                .documents(result.toArray(new DocumentVO[0]))
                .build();
    }

    @Override
    public CreateDocumentResponse createDocument(CreateDocumentRequest request) {
        try {
            DocumentDTO documentDTO = documentConverter.toDTO(request);
            Document document = documentConverter.toEntity(documentDTO);

            LocalDateTime now = LocalDateTime.now();
            document.setCreatedAt(now);
            document.setUpdatedAt(now);

            int result = documentMapper.insert(document);
            if (result <= 0) {
                throw new BizException("Failed to create document");
            }

            return CreateDocumentResponse.builder()
                    .documentId(document.getId())
                    .build();
        } catch (JsonProcessingException e) {
            throw new BizException("Failed to serialize document metadata: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CreateDocumentResponse uploadDocument(String kbId, MultipartFile file) {
        validateUploadFile(file);

        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
        String filetype = getFileType(originalFilename);
        if (!isMarkdown(filetype)) {
            throw new BizException("Only Markdown documents are supported: md, markdown");
        }

        String savedFilePath = null;
        try {
            long fileSize = file.getSize();
            DocumentDTO documentDTO = DocumentDTO.builder()
                    .kbId(kbId)
                    .filename(originalFilename)
                    .filetype(filetype)
                    .size(fileSize)
                    .build();

            Document document = documentConverter.toEntity(documentDTO);
            LocalDateTime now = LocalDateTime.now();
            document.setCreatedAt(now);
            document.setUpdatedAt(now);

            int result = documentMapper.insert(document);
            if (result <= 0) {
                throw new BizException("Failed to create document record");
            }

            String documentId = document.getId();
            savedFilePath = documentStorageService.saveFile(kbId, documentId, file);

            DocumentDTO.MetaData metadata = new DocumentDTO.MetaData();
            metadata.setFilePath(savedFilePath);
            documentDTO.setMetadata(metadata);
            documentDTO.setId(documentId);
            documentDTO.setCreatedAt(now);
            documentDTO.setUpdatedAt(now);

            Document updatedDocument = documentConverter.toEntity(documentDTO);
            updatedDocument.setId(documentId);
            updatedDocument.setCreatedAt(now);
            updatedDocument.setUpdatedAt(LocalDateTime.now());

            int updateResult = documentMapper.updateById(updatedDocument);
            if (updateResult <= 0) {
                throw new BizException("Failed to update document metadata");
            }

            processMarkdownDocument(kbId, documentId, savedFilePath);
            log.info("Document uploaded: kbId={}, documentId={}, filename={}", kbId, documentId, originalFilename);

            return CreateDocumentResponse.builder()
                    .documentId(documentId)
                    .build();
        } catch (IOException e) {
            compensateSavedFile(savedFilePath);
            throw new BizException("Failed to save document file: " + e.getMessage());
        } catch (Exception e) {
            compensateSavedFile(savedFilePath);
            throw new BizException("Failed to upload document: " + e.getMessage());
        }
    }

    @Override
    public void deleteDocument(String documentId) {
        Document document = documentMapper.selectById(documentId);
        if (document == null) {
            throw new BizException("Document does not exist: " + documentId);
        }

        try {
            DocumentDTO documentDTO = documentConverter.toDTO(document);
            if (documentDTO.getMetadata() != null && documentDTO.getMetadata().getFilePath() != null) {
                documentStorageService.deleteFile(documentDTO.getMetadata().getFilePath());
            }
        } catch (Exception e) {
            log.warn("Document file deletion failed, continue deleting record: documentId={}", documentId, e);
        }

        int result = documentMapper.deleteById(documentId);
        if (result <= 0) {
            throw new BizException("Failed to delete document");
        }
    }

    private void processMarkdownDocument(String kbId, String documentId, String filePath) {
        log.info("Start processing Markdown document: kbId={}, documentId={}, filePath={}", kbId, documentId, filePath);

        Path path = documentStorageService.getFilePath(filePath);
        try (InputStream inputStream = Files.newInputStream(path)) {
            List<MarkdownParserService.MarkdownSection> sections = markdownParserService.parseMarkdown(inputStream);
            log.debug("Markdown sections parsed: {}", sections.size());

            if (sections.isEmpty()) {
                log.warn("Markdown document has no parseable sections: documentId={}", documentId);
                return;
            }

            LocalDateTime now = LocalDateTime.now();
            int chunkCount = 0;

            for (MarkdownParserService.MarkdownSection section : sections) {
                String title = section.getTitle();
                String content = section.getContent();

                if (!StringUtils.hasText(title)) {
                    continue;
                }

                float[] embedding = ragService.embed(title);
                ChunkBgeM3 chunk = ChunkBgeM3.builder()
                        .kbId(kbId)
                        .docId(documentId)
                        .content(content != null ? content : "")
                        .metadata(null)
                        .embedding(embedding)
                        .createdAt(now)
                        .updatedAt(now)
                        .build();

                int result = chunkBgeM3Mapper.insert(chunk);
                if (result > 0) {
                    chunkCount++;
                    log.debug("Document chunk created: title={}, chunkId={}", title, chunk.getId());
                } else {
                    throw new BizException("Failed to create document chunk: " + title);
                }
            }
            log.info("Markdown document processed: documentId={}, chunks={}", documentId, chunkCount);
        } catch (IOException e) {
            throw new BizException("Failed to read Markdown document: " + e.getMessage());
        }
    }

    private void validateUploadFile(MultipartFile file) {
        if (file == null || file.isEmpty() || file.getSize() == 0) {
            throw new BizException("Uploaded file must not be empty");
        }
        if (!StringUtils.hasText(file.getOriginalFilename())) {
            throw new BizException("Uploaded filename must not be empty");
        }
    }

    private void compensateSavedFile(String savedFilePath) {
        if (!StringUtils.hasText(savedFilePath)) {
            return;
        }
        try {
            documentStorageService.deleteFile(savedFilePath);
        } catch (IOException deleteError) {
            log.warn("Failed to delete saved file during rollback compensation: path={}", savedFilePath, deleteError);
        }
    }

    private boolean isMarkdown(String filetype) {
        return "md".equalsIgnoreCase(filetype) || "markdown".equalsIgnoreCase(filetype);
    }

    private String getFileType(String filename) {
        if (!StringUtils.hasText(filename) || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
    }

    @Override
    public void updateDocument(String documentId, UpdateDocumentRequest request) {
        try {
            Document existingDocument = documentMapper.selectById(documentId);
            if (existingDocument == null) {
                throw new BizException("Document does not exist: " + documentId);
            }

            DocumentDTO documentDTO = documentConverter.toDTO(existingDocument);
            documentConverter.updateDTOFromRequest(documentDTO, request);
            Document updatedDocument = documentConverter.toEntity(documentDTO);

            updatedDocument.setId(existingDocument.getId());
            updatedDocument.setKbId(existingDocument.getKbId());
            updatedDocument.setCreatedAt(existingDocument.getCreatedAt());
            updatedDocument.setUpdatedAt(LocalDateTime.now());

            int result = documentMapper.updateById(updatedDocument);
            if (result <= 0) {
                throw new BizException("Failed to update document");
            }
        } catch (JsonProcessingException e) {
            throw new BizException("Failed to serialize document metadata: " + e.getMessage());
        }
    }
}
