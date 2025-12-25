package com.example.xmlprocessor.service;

import com.example.xmlprocessor.model.Book;
import com.example.xmlprocessor.model.UploadLog;
import com.example.xmlprocessor.model.ValidationError;
import com.example.xmlprocessor.repository.BookRepository;
import com.example.xmlprocessor.repository.UploadLogRepository;
import com.example.xmlprocessor.repository.ValidationErrorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.DefaultHandler;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.Source;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class XmlProcessingService {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private UploadLogRepository uploadLogRepository;

    @Autowired
    private ValidationErrorRepository validationErrorRepository;

    public String processXml(InputStream xmlStream, String fileName, long fileSize, String userIp) {
        // Сохраняем содержимое InputStream для многократного использования
        byte[] xmlContent;
        try {
            xmlContent = xmlStream.readAllBytes();
        } catch (IOException e) {
            return "Ошибка чтения XML файла: " + e.getMessage();
        }

        UploadLog uploadLog = new UploadLog();
        uploadLog.setFilename(fileName);
        uploadLog.setFileSize(fileSize);
        uploadLog.setStatus("PROCESSING");
        uploadLog.setUserIp(userIp);
        uploadLog.setCreatedAt(LocalDateTime.now());
        uploadLog.setUpdatedAt(LocalDateTime.now());

        uploadLog = uploadLogRepository.save(uploadLog);

        long startTime = System.currentTimeMillis(); // Начало замера времени

        try {
            // Валидация XML по XSD
            validateXml(new ByteArrayInputStream(xmlContent), uploadLog);

            // Парсинг XML
            List<Book> books = parseXml(new ByteArrayInputStream(xmlContent), uploadLog);

            // Сохранение книг
            for (Book book : books) {
                book.setUploadLog(uploadLog);
                bookRepository.save(book);
            }

            long endTime = System.currentTimeMillis(); // Конец замера времени
            int processingTime = (int) (endTime - startTime);

            uploadLog.setStatus("SUCCESS");
            uploadLog.setRecordsProcessed(books.size());
            uploadLog.setProcessingTime(processingTime); // Установка времени обработки
            uploadLog.setUpdatedAt(LocalDateTime.now());
            uploadLogRepository.save(uploadLog);

            return "Успешно сохранено " + books.size() + " книг.";
        } catch (Exception e) {
            long endTime = System.currentTimeMillis(); // Конец замера времени
            int processingTime = (int) (endTime - startTime);

            uploadLog.setStatus("ERROR");
            uploadLog.setErrorMessage(e.getMessage());
            uploadLog.setProcessingTime(processingTime); // Установка времени обработки даже при ошибке
            uploadLog.setUpdatedAt(LocalDateTime.now());
            uploadLogRepository.save(uploadLog);

            return "Ошибка: " + e.getMessage();
        }
    }

    private void validateXml(InputStream xmlStream, UploadLog uploadLog) throws Exception {
        SchemaFactory factory = SchemaFactory.newInstance("http://www.w3.org/2001/XMLSchema");

        // Получаем URL схемы
        URL schemaUrl = getClass().getClassLoader().getResource("schema.xsd");
        if (schemaUrl == null) {
            throw new IOException("Схема schema.xsd не найдена в classpath");
        }

        Schema schema = factory.newSchema(schemaUrl);
        Validator validator = schema.newValidator();

        validator.setErrorHandler(new DefaultHandler() {
            @Override
            public void error(SAXParseException e) throws SAXException {
                saveValidationError(uploadLog, "XML Validation Error", e.getMessage(), e.getLineNumber(), e.getColumnNumber());
                throw e; // Пробрасываем исключение для прерывания валидации
            }

            @Override
            public void fatalError(SAXParseException e) throws SAXException {
                saveValidationError(uploadLog, "XML Validation Fatal Error", e.getMessage(), e.getLineNumber(), e.getColumnNumber());
                throw e; // Пробрасываем исключение для прерывания валидации
            }

            @Override
            public void warning(SAXParseException e) {
                saveValidationError(uploadLog, "XML Validation Warning", e.getMessage(), e.getLineNumber(), e.getColumnNumber());
            }
        });

        try {
            validator.validate(new StreamSource(xmlStream));
        } catch (SAXException e) {
            throw new Exception("Ошибка валидации XML: " + e.getMessage(), e);
        } catch (IOException e) {
            throw new Exception("Ошибка чтения XML для валидации: " + e.getMessage(), e);
        }
    }

    private List<Book> parseXml(InputStream xmlStream, UploadLog uploadLog) throws Exception {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(xmlStream);

            List<Book> books = new ArrayList<>();

            var nodeList = doc.getElementsByTagNameNS("http://mephi3.ru", "book");
            for (int i = 0; i < nodeList.getLength(); i++) {
                var bookNode = nodeList.item(i);

                if (bookNode.getNodeType() == org.w3c.dom.Node.ELEMENT_NODE) {
                    Element bookElement = (Element) bookNode;

                    var nameNodeList = bookElement.getElementsByTagNameNS("http://mephi3.ru", "name");
                    var authorNodeList = bookElement.getElementsByTagNameNS("http://mephi3.ru", "author");
                    var publishDateNodeList = bookElement.getElementsByTagNameNS("http://mephi3.ru", "publishDate");
                    var isbnNodeList = bookElement.getElementsByTagNameNS("http://mephi3.ru", "isbn"); // Добавлено

                    if (nameNodeList.getLength() > 0 && authorNodeList.getLength() > 0 && publishDateNodeList.getLength() > 0) {
                        Book book = new Book();
                        book.setName(nameNodeList.item(0).getTextContent());
                        book.setAuthor(authorNodeList.item(0).getTextContent());
                        book.setPublishDate(LocalDate.parse(publishDateNodeList.item(0).getTextContent()));

                        // Парсинг ISBN (если есть)
                        if (isbnNodeList.getLength() > 0) {
                            book.setIsbn(isbnNodeList.item(0).getTextContent());
                        }

                        books.add(book);
                    }
                }
            }

            return books;
        } catch (ParserConfigurationException | SAXException | IOException e) {
            throw new Exception("Ошибка парсинга XML: " + e.getMessage(), e);
        }
    }

    private void saveValidationError(UploadLog uploadLog, String errorType, String errorMessage, int lineNumber, int columnNumber) {
        ValidationError error = new ValidationError();
        error.setUploadLog(uploadLog);
        error.setErrorType(errorType);
        error.setErrorMessage(errorMessage);
        error.setLineNumber(lineNumber);
        error.setColumnNumber(columnNumber);
        error.setCreatedAt(LocalDateTime.now());
        validationErrorRepository.save(error);
    }
}