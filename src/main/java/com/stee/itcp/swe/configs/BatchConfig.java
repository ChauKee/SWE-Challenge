package com.stee.itcp.swe.configs;

import com.stee.itcp.swe.batch.*;
import com.stee.itcp.swe.entities.User;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.database.BeanPropertyItemSqlParameterSourceProvider;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.item.support.CompositeItemProcessor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

@Configuration
public class BatchConfig {


    @Bean
    public UserExcelFileReader loadUserExcelReader(@Value("${batch-job.load-user.excel.filepath}") String excelFilePath) {
        return new UserExcelFileReader(excelFilePath);
    }

    @Bean
    public UserCsvFileReader loadUserCsvReader(@Value("${batch-job.load-user.csv.filepath}") String csvFilePath) {
        return new UserCsvFileReader(csvFilePath);
    }

    @Bean
    public JdbcBatchItemWriter<User> loadUserWriter(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<User>()
                .itemSqlParameterSourceProvider(new BeanPropertyItemSqlParameterSourceProvider<>())
                .sql("""
                        INSERT INTO worker (id,name,password,authorities,created_date,created_by) VALUES (:id, :name, :password,:authorities,:createdDate,:createdBy)
                        """)
                .dataSource(dataSource)
                .build();
    }

   @Bean
    public Job loadUserJob(JobRepository jobRepository, LoadUserJobListener loadUserJobListener,
                           Step loadUserStep1, Step loadUserStep2) {
        return new JobBuilder("Load User Job", jobRepository)
                .incrementer(new RunIdIncrementer())
                .listener(loadUserJobListener)
                .flow(loadUserStep1)
                .next(loadUserStep2)
                .end()
                .build();
    }

    @Bean
    public Step loadUserStep1(JobRepository jobRepository, PlatformTransactionManager transactionManager,
                              UserExcelFileReader loadUserExcelReader, CompositeItemProcessor<UserData, User> loadUserProcessor,
                              JdbcBatchItemWriter<User> loadUserWriter, LoadUserStepListener loadUserStepListener) {
        return new StepBuilder("Step 1 - Load users from excel", jobRepository)
                .<UserData, User>chunk(10, transactionManager)
                .reader(loadUserExcelReader)
                .processor(loadUserProcessor)
                .writer(loadUserWriter)
                .listener(loadUserStepListener)
                .build();
    }

    @Bean
    public Step loadUserStep2(JobRepository jobRepository, PlatformTransactionManager transactionManager,
                              UserCsvFileReader loadUserCsvReader, CompositeItemProcessor<UserData, User> loadUserProcessor,
                              JdbcBatchItemWriter<User> loadUserWriter, LoadUserStepListener loadUserStepListener) {
        return new StepBuilder("Step 2 - Load users from csv", jobRepository)
                .<UserData, User>chunk(10, transactionManager)
                .reader(loadUserCsvReader)
                .processor(loadUserProcessor)
                .writer(loadUserWriter)
                .listener(loadUserStepListener)
                .build();
    }


    @Bean
    @StepScope
    public CompositeItemProcessor<UserData, User> loadUserProcessor(JdbcTemplate jdbcTemplate) {
        return new CompositeItemProcessor<>(new UserDataValidationProcessor(jdbcTemplate), new UserEntityConversionProcessor());
    }

    @Bean
    public LoadUserJobListener loadUserJobListener() {
        return new LoadUserJobListener();
    }

    @Bean
    @StepScope
    public LoadUserStepListener loadUserStepListener() {
        return new LoadUserStepListener();
    }

}
