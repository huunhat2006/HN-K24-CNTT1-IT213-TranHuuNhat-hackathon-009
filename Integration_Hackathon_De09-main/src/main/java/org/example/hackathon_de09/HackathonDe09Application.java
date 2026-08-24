package org.example.hackathon_de09;

import org.example.hackathon_de09.service.DatabaseInitializeService;
import org.example.hackathon_de09.service.RAGService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootApplication
public class HackathonDe09Application implements CommandLineRunner {
    @Autowired
    private DatabaseInitializeService databaseInitializeService;

    @Autowired
    private RAGService ragService;

    public static void main(String[] args) {
        SpringApplication.run(HackathonDe09Application.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        databaseInitializeService.initializeDatabase();
        
        try {
            System.out.println("Kiểm tra và khởi tạo dữ liệu vector_store cho SmartWarehouse...");
            String result = ragService.ingestDefaultWarehousePdf();
            System.out.println(result);
        } catch (Exception e) {
            System.err.println("Lỗi khi nạp dữ liệu vector store: " + e.getMessage());
        }
    }
}
