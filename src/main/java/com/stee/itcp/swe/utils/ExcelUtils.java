package com.stee.itcp.swe.utils;

import org.apache.poi.ss.usermodel.Cell;

public final class ExcelUtils {

    public static Object getCellValue(Cell cell) {
        if (cell == null) return null;
        switch (cell.getCellType()) {
            case NUMERIC:
                return cell.getNumericCellValue();
            case STRING:
                return cell.getRichStringCellValue().getString();
            case BLANK:
                return null;
            case BOOLEAN:
                return cell.getBooleanCellValue() + "";
            default:
                throw new IllegalArgumentException("");
        }
    }

}
