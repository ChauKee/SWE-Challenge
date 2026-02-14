package com.stee.itcp.swe.services;

import com.stee.itcp.swe.models.ServiceResult;

import java.io.InputStream;
import java.util.Set;

public interface ImportUserService {

    /**
     * Load user data from csv file input stream then import into database
     *
     * @param csvFileInputStream input stream of a csv file
     * @param requestorId a registered user authorized to import user data
     * @return Set of usernames of users imported into database
     */
    ServiceResult<Set<String>> importByCsv(InputStream csvFileInputStream, String requestorId);

    /**
     * Load user data from excel file input stream then import into database
     *
     * @param excelFileInputStream input stream of a excel file
     * @param requestorId a registered user authorized to import user data
     * @return Set of usernames of users imported into database
     */
    ServiceResult<Set<String>> importByExcel(InputStream excelFileInputStream, String requestorId);

}
