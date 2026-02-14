package com.stee.itcp.swe.batch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;

public class LoadUserJobListener implements JobExecutionListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(LoadUserJobListener.class);

    @Override
    public void beforeJob(JobExecution jobExecution) {
        LOGGER.info("Job {} starts", jobExecution.getJobInstance().getJobName());
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        LOGGER.info("Job {} completed", jobExecution.getJobInstance().getJobName());
    }

}
