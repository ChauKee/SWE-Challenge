package com.stee.itcp.swe.batch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.StepExecutionListener;

public class LoadUserStepListener implements StepExecutionListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(LoadUserStepListener.class);

    @Override
    public void beforeStep(StepExecution stepExecution) {
        LOGGER.info("Step {} starts", stepExecution.getStepName());
    }

    @Override
    public ExitStatus afterStep(StepExecution stepExecution) {
        LOGGER.info("Step {} completed", stepExecution.getStepName());
        return null;
    }

}
