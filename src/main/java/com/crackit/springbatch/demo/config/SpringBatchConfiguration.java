//package com.crackit.springbatch.demo.config;
//
//import com.crackit.springbatch.demo.dto.EmployeeDto;
//import com.crackit.springbatch.demo.entity.Employee;
//import com.crackit.springbatch.demo.repository.EmployeeRepository;
//import lombok.RequiredArgsConstructor;
//import org.springframework.batch.core.Job;
//import org.springframework.batch.core.Step;
//import org.springframework.batch.core.configuration.annotation.StepScope;
//import org.springframework.batch.core.job.builder.JobBuilder;
//import org.springframework.batch.core.launch.support.RunIdIncrementer;
//import org.springframework.batch.core.repository.JobRepository;
//import org.springframework.batch.core.step.builder.StepBuilder;
//import org.springframework.batch.item.ItemProcessor;
//import org.springframework.batch.item.file.FlatFileItemReader;
//import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.core.io.FileSystemResource;
//import org.springframework.transaction.PlatformTransactionManager;
//
//import javax.sql.DataSource;
//
//@Configuration
//@RequiredArgsConstructor
//public class SpringBatchConfiguration {
//
//    private JobRepository jobRepository;
//    private PlatformTransactionManager platformTransactionManager;
//    private DataSource dataSource;
//
//    @Bean
//    @StepScope
//    public FlatFileItemReader<EmployeeDto> reader(
//            @Value("#{jobParameters['inputFilePath']}")
//            FileSystemResource fileSystemResource) {
//        return new FlatFileItemReaderBuilder<EmployeeDto>()
//                .name("employeeItemReader")
//                .linesToSkip(1)
//                .resource(fileSystemResource)
//                .delimited()
//                .names("employeeId","fullName", "jobTitle","department"
//                        ,"businessUnit","gender","ethnicity","age")
//                .targetType(EmployeeDto.class)
//                .build();
//    }
//
//    @Bean
//    public ItemProcessor<EmployeeDto, Employee> itemProcessor() {
//        return new EmployeeProcessor();
//    }
//
//    @Bean
//    public EmployeeWriter employeeWriter(final EmployeeRepository employeeRepository) {
//        return new EmployeeWriter(employeeRepository);
//    }
//
//    @Bean
//    public Step importEmployeeStep(final JobRepository repository,
//                                   final PlatformTransactionManager platformTransactionManager,
//                                   final EmployeeRepository employeeRepository) {
//        return new StepBuilder("importEmpoyeesStep", repository)
//                .<EmployeeDto, Employee>chunk(100, platformTransactionManager)
//                .reader(reader(null))
//                .processor(itemProcessor())
//                .writer(employeeWriter(employeeRepository))
//                .build();
//    }
//
//    @Bean
//    public Job importEmployeesJob(final JobRepository repository,
//                                  final PlatformTransactionManager transactionManager,
//                                  final EmployeeRepository employeeRepository) {
//        return new JobBuilder("job" , repository)
//                .incrementer(new RunIdIncrementer())
//                .start(importEmployeeStep(repository, transactionManager, employeeRepository))
//                .build();
//    }
//
//}


//
//package com.crackit.springbatch.demo.config;
//
//import com.crackit.springbatch.demo.dto.EmployeeDto;
//import com.crackit.springbatch.demo.entity.Employee;
//import com.crackit.springbatch.demo.repository.EmployeeRepository;
//import lombok.RequiredArgsConstructor;
//import org.springframework.batch.core.Job;
//import org.springframework.batch.core.Step;
//import org.springframework.batch.core.configuration.annotation.StepScope;
//import org.springframework.batch.core.job.builder.JobBuilder;
//import org.springframework.batch.core.launch.support.RunIdIncrementer;
//import org.springframework.batch.core.repository.JobRepository;
//import org.springframework.batch.core.step.builder.StepBuilder;
//import org.springframework.batch.extensions.excel.mapping.BeanWrapperRowMapper;
//import org.springframework.batch.extensions.excel.RowMapper; // Important: Use Excel RowMapper, not JDBC
//import org.springframework.batch.extensions.excel.poi.PoiItemReader;
//import org.springframework.batch.extensions.excel.support.rowset.RowSet;
//import org.springframework.batch.item.ItemProcessor;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.core.io.FileSystemResource;
//import org.springframework.core.io.InputStreamResource;
//import org.springframework.transaction.PlatformTransactionManager;
//
//import java.io.FileInputStream;
//import java.io.FileNotFoundException;
//
//@Configuration
//@RequiredArgsConstructor
//public class SpringBatchConfiguration {
//
//    // Note: Since you are injecting these in the methods below,
//    // these fields aren't strictly necessary unless used elsewhere.
//    private final JobRepository jobRepository;
//    private final PlatformTransactionManager platformTransactionManager;
//
//    /**
//     * EXCEL ITEM READER
//     * Added @StepScope so we can get the file path from JobParameters
//     * just like you did with the CSV reader.
//     */
////    @Bean
////    @StepScope
////    public PoiItemReader<EmployeeDto> excelReader(
////            @Value("#{jobParameters['inputFilePath']}") String pathToFile) {
////
////        PoiItemReader<EmployeeDto> reader = new PoiItemReader<>();
////
////        // Use FileSystemResource to read the file uploaded/provided via path
////        // (If testing locally with a file in resources, use ClassPathResource instead)
////        reader.setResource(new FileSystemResource(pathToFile));
////
////        reader.setRowMapper(excelRowMapper());
////        reader.setLinesToSkip(1); // Skip header
////
////        return reader;
////    }
//
//
//    @Bean
//    @StepScope
//    public PoiItemReader<EmployeeDto> excelReader(
//            @Value("#{jobParameters['inputFilePath']}") String pathToFile) {
//
//        PoiItemReader<EmployeeDto> reader = new PoiItemReader<>();
//
//        try {
//            // FIX: Use InputStreamResource instead of FileSystemResource.
//            // This prevents Apache POI from locking the file on disk.
//            reader.setResource(new InputStreamResource(new FileInputStream(pathToFile)));
//        } catch (FileNotFoundException e) {
//            throw new RuntimeException("Excel file not found at path: " + pathToFile, e);
//        }
//
//        reader.setRowMapper(excelRowMapper());
//        reader.setLinesToSkip(1);
//
//        return reader;
//    }
//
////    private RowMapper<EmployeeDto> excelRowMapper() {
////        BeanWrapperRowMapper<EmployeeDto> rowMapper = new BeanWrapperRowMapper<>();
////        rowMapper.setTargetType(EmployeeDto.class);
////        return rowMapper;
////    }
//
//    private RowMapper<EmployeeDto> excelRowMapper() {
//        return rowSet -> {
//            // 1. Get the current row as a String array
//            // Index 0 = Column A, Index 1 = Column B, etc.
//            String[] row = rowSet.getCurrentRow();
//
//            // 2. Extract values safely (prevent IndexOutOfBounds if row is empty)
//            // We use a small helper or ternary operators to ensure the column exists
//            String employeeId   = (row.length > 0) ? row[0] : null;
//            String fullName     = (row.length > 1) ? row[1] : null;
//            String jobTitle     = (row.length > 2) ? row[2] : null;
//            String department   = (row.length > 3) ? row[3] : null;
//            String businessUnit = (row.length > 4) ? row[4] : null;
//            String gender       = (row.length > 5) ? row[5] : null;
//            String ethnicity    = (row.length > 6) ? row[6] : null;
//
//            // 3. Handle Integer conversion for Age
//            Integer age = 0;
//            if (row.length > 7) {
//                try {
//                    String ageString = row[7];
//                    if (ageString != null && !ageString.isEmpty()) {
//                        // Parse as Double first to handle Excel numbers like "55.0"
//                        age = (int) Double.parseDouble(ageString);
//                    }
//                } catch (NumberFormatException e) {
//                    age = 0; // Default if invalid
//                }
//            }
//
//            // 4. Return the Record (EmployeeDto is immutable, so we pass values to constructor)
//            return new EmployeeDto(
//                    employeeId,
//                    fullName,
//                    jobTitle,
//                    department,
//                    businessUnit,
//                    gender,
//                    ethnicity,
//                    age
//            );
//        };
//    }
//
//
//
//    @Bean
//    public ItemProcessor<EmployeeDto, Employee> itemProcessor() {
//        return new EmployeeProcessor();
//    }
//
//    @Bean
//    public EmployeeWriter employeeWriter(final EmployeeRepository employeeRepository) {
//        return new EmployeeWriter(employeeRepository);
//    }
//
//    @Bean
//    public Step importEmployeeStep(final JobRepository repository,
//                                   final PlatformTransactionManager platformTransactionManager,
//                                   final EmployeeRepository employeeRepository) {
//        return new StepBuilder("importEmployeesStep", repository)
//                .<EmployeeDto, Employee>chunk(100, platformTransactionManager)
//                // Pass null here; Spring will inject the value at runtime because of @StepScope
//                .reader(excelReader(null))
//                .processor(itemProcessor())
//                .writer(employeeWriter(employeeRepository))
//                .build();
//    }
//
//    @Bean
//    public Job importEmployeesJob(final JobRepository repository,
//                                  final PlatformTransactionManager transactionManager,
//                                  final EmployeeRepository employeeRepository) {
//        return new JobBuilder("job", repository)
//                .incrementer(new RunIdIncrementer())
//                .start(importEmployeeStep(repository, transactionManager, employeeRepository))
//                .build();
//    }
//}
//





package com.crackit.springbatch.demo.config;

import com.crackit.springbatch.demo.dto.EmployeeDto;
import com.crackit.springbatch.demo.entity.Employee;
import jakarta.persistence.EntityManagerFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.database.JpaPagingItemReader;
import org.springframework.batch.item.database.builder.JpaPagingItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
@RequiredArgsConstructor
public class SpringBatchConfiguration {

    // -------------------------------------------------------------------------
    // SECTION 2: EXPORT JOB (DATABASE -> EXCEL)
    // -------------------------------------------------------------------------

    // 1. READER: Reads Employee Entities from Database using JPA
    @Bean
    public JpaPagingItemReader<Employee> dbReader(EntityManagerFactory entityManagerFactory) {
        return new JpaPagingItemReaderBuilder<Employee>()
                .name("dbReader")
                .entityManagerFactory(entityManagerFactory)
                .queryString("SELECT e FROM Employee e") // Make sure 'Employee' matches your Entity class name

                .pageSize(100)
                .build();
    }

    // 2. PROCESSOR: Converts Entity (Employee) -> Record (EmployeeDto)
    @Bean
    public ItemProcessor<Employee, EmployeeDto> dbProcessor() {
        return employee -> new EmployeeDto(
                employee.getEmployeeId(),
                employee.getFullName(),
                employee.getJobTitle(),
                employee.getDepartment(),
                employee.getBusinessUnit(),
                employee.getGender(),
                employee.getEthnicity(),
                employee.getAge()
        );
    }

    // 3. WRITER: Uses your custom EmployeeExcelWriter
    // @StepScope is crucial here to accept the dynamic 'outputFilePath'
    @Bean
    @StepScope
    public EmployeeExcelWriter excelWriter(@Value("#{jobParameters['outputFilePath']}") String outputPath) {
        return new EmployeeExcelWriter(outputPath);
    }

    // 4. STEP: Combines Reader, Processor, and Writer
    @Bean
    public Step exportStep(JobRepository jobRepository,
                           PlatformTransactionManager transactionManager,
                           EntityManagerFactory emf) {
        return new StepBuilder("exportStep", jobRepository)
                .<Employee, EmployeeDto>chunk(100, transactionManager)
                .reader(dbReader(emf))
                .processor(dbProcessor())
                .writer(excelWriter(null)) // 'null' is just a placeholder; Spring injects the real value at runtime
                .build();
    }

    // 5. JOB: The main entry point to run the export
    @Bean
    public Job exportJob(JobRepository jobRepository, Step exportStep) {
        return new JobBuilder("exportJob", jobRepository)
                .incrementer(new RunIdIncrementer())
                .start(exportStep)
                .build();
    }
}