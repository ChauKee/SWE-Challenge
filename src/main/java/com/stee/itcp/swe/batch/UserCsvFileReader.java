package com.stee.itcp.swe.batch;

import com.stee.itcp.swe.utils.ResourceUtils;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.support.AbstractItemCountingItemStreamItemReader;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.Optional;
import java.util.UUID;

public class UserCsvFileReader extends AbstractItemCountingItemStreamItemReader<UserData> {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserCsvFileReader.class);

    private static final String HEADER_USERNAME = "Username";
    private static final String HEADER_PASSWORD = "Password";

    private final String csvFilePath;

    private InputStream csvInputStream;
    private CSVParser csvParser;
    private Iterator<CSVRecord> recordIterator;

    public UserCsvFileReader(String csvFilePath) {
        this.csvFilePath = csvFilePath;
        setExecutionContextName(UUID.randomUUID().toString().substring(0, 6));
    }

    @Override
    protected UserData doRead() throws Exception {
        if (!recordIterator.hasNext()) return null;

        CSVRecord csvRecord = recordIterator.next();

        String username = Optional.ofNullable(csvRecord.get(HEADER_USERNAME))
                .map(String::trim).orElse(null);
        String password = Optional.ofNullable(csvRecord.get(HEADER_PASSWORD))
                .map(String::trim).orElse(null);

        return new UserData(username, password);
    }

    @Override
    protected void doOpen() throws Exception {
        CSVFormat csvFormat = CSVFormat.DEFAULT.builder()
                .setHeader(HEADER_USERNAME, HEADER_PASSWORD)
                .setSkipHeaderRecord(true)
                .build();
        csvInputStream = ResourceUtils.loadFile(csvFilePath);
        csvParser = CSVParser.parse(csvInputStream, StandardCharsets.UTF_8, csvFormat);
        recordIterator = csvParser.iterator();
    }

    @Override
    protected void doClose() throws Exception {
        IOUtils.closeQuietly(csvParser);
        IOUtils.closeQuietly(csvInputStream);
    }

}
