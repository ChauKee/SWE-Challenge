package com.stee.itcp.swe.batch;

import com.stee.itcp.swe.utils.ExcelUtils;
import com.stee.itcp.swe.utils.ResourceUtils;
import org.apache.commons.io.IOUtils;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.support.AbstractItemCountingItemStreamItemReader;

import java.io.InputStream;
import java.util.Optional;
import java.util.UUID;


public class UserExcelFileReader extends AbstractItemCountingItemStreamItemReader<UserData> {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserExcelFileReader.class);

    private String excelFilePath;

    private InputStream excelInputStream;
    private Workbook excelWorkbook;
    private Sheet excelSheet;


    public UserExcelFileReader(String excelFilePath) {
        this.excelFilePath = excelFilePath;
        setExecutionContextName(UUID.randomUUID().toString().substring(0, 6));
    }

    @Override
    protected UserData doRead() throws Exception {
        Row row = excelSheet.getRow(getCurrentItemCount());
        if (row == null) return null;
        String username = Optional.ofNullable(ExcelUtils.getCellValue(row.getCell(0)))
                .map(name -> name.toString().trim()).orElse(null);
        String password = Optional.ofNullable( ExcelUtils.getCellValue(row.getCell(1)))
                .map(name -> name.toString().trim()).orElse(null);

        return new UserData(username, password);
    }

    @Override
    protected void doOpen() throws Exception {
        excelInputStream = ResourceUtils.loadFile(excelFilePath);
        excelWorkbook = new XSSFWorkbook(excelInputStream);
        excelSheet = excelWorkbook.getSheetAt(0);
    }

    @Override
    protected void doClose() throws Exception {
        IOUtils.closeQuietly(excelWorkbook);
        IOUtils.closeQuietly(excelInputStream);
    }

}
