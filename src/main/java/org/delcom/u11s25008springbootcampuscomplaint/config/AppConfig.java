package org.delcom.u11s25008springbootcampuscomplaint.config;

import jakarta.servlet.Filter;
import org.delcom.u11s25008springbootcampuscomplaint.adapter.ai.InMemoryAiService;
import org.delcom.u11s25008springbootcampuscomplaint.adapter.ai.JdkTransport;
import org.delcom.u11s25008springbootcampuscomplaint.adapter.ai.OpenAiAiService;
import org.delcom.u11s25008springbootcampuscomplaint.adapter.presenter.ComplaintPresenter;
import org.delcom.u11s25008springbootcampuscomplaint.adapter.repository.JdbcComplaintRepository;
import org.delcom.u11s25008springbootcampuscomplaint.adapter.repository.JdbcReplyRepository;
import org.delcom.u11s25008springbootcampuscomplaint.adapter.repository.JdbcStatusHistoryRepository;
import org.delcom.u11s25008springbootcampuscomplaint.adapter.repository.JdbcUserRepository;
import org.delcom.u11s25008springbootcampuscomplaint.adapter.repository.SchemaInitializer;
import org.delcom.u11s25008springbootcampuscomplaint.adapter.security.BCryptPasswordHasher;
import org.delcom.u11s25008springbootcampuscomplaint.adapter.storage.FileStorage;
import org.delcom.u11s25008springbootcampuscomplaint.domain.PasswordHasher;
import org.delcom.u11s25008springbootcampuscomplaint.domain.ai.IAiService;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.User;
import org.delcom.u11s25008springbootcampuscomplaint.domain.repository.IComplaintRepository;
import org.delcom.u11s25008springbootcampuscomplaint.domain.repository.IReplyRepository;
import org.delcom.u11s25008springbootcampuscomplaint.domain.repository.IStatusHistoryRepository;
import org.delcom.u11s25008springbootcampuscomplaint.domain.repository.IUserRepository;
import org.delcom.u11s25008springbootcampuscomplaint.framework.web.UploadFilter;
import org.delcom.u11s25008springbootcampuscomplaint.usecase.AiAssistantUseCase;
import org.delcom.u11s25008springbootcampuscomplaint.usecase.AuthUseCase;
import org.delcom.u11s25008springbootcampuscomplaint.usecase.ComplaintUseCase;
import org.delcom.u11s25008springbootcampuscomplaint.usecase.UserUseCase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import java.nio.file.Path;

/** Composition root: semua dependency antar-layer dirakit di sini. */
@Configuration
public class AppConfig {

    @Bean
    public PasswordHasher passwordHasher() {
        return new BCryptPasswordHasher();
    }

    @Bean
    public SchemaInitializer schemaInitializer(JdbcTemplate jdbc) {
        return new SchemaInitializer(jdbc);
    }

    @Bean
    public IUserRepository userRepository(JdbcTemplate jdbc) {
        return new JdbcUserRepository(jdbc);
    }

    @Bean
    public IComplaintRepository complaintRepository(JdbcTemplate jdbc) {
        return new JdbcComplaintRepository(jdbc);
    }

    @Bean
    public IStatusHistoryRepository statusHistoryRepository(JdbcTemplate jdbc) {
        return new JdbcStatusHistoryRepository(jdbc);
    }

    @Bean
    public IReplyRepository replyRepository(JdbcTemplate jdbc) {
        return new JdbcReplyRepository(jdbc);
    }

    @Bean
    public FileStorage fileStorage(@Value("${app.upload-dir}") String uploadDir) {
        return new FileStorage(Path.of(uploadDir));
    }

    /** Menyajikan /uploads/** secara publik; Spring Boot otomatis mendaftarkan bean Filter. */
    @Bean
    public Filter uploadFilter(FileStorage storage) {
        return new UploadFilter(storage);
    }

    /** OPENAI_KEY kosong -> mode demo (InMemoryAiService); terisi -> API OpenAI-compatible. */
    @Bean
    public IAiService aiService(@Value("${app.ai.endpoint}") String endpoint,
                                @Value("${app.ai.key}") String key,
                                @Value("${app.ai.model}") String model) {
        if (key.isBlank()) {
            return new InMemoryAiService();
        }
        return new OpenAiAiService(new JdkTransport(), endpoint, key, model);
    }

    @Bean
    public AuthUseCase authUseCase(IUserRepository users, PasswordHasher hasher) {
        return new AuthUseCase(users, hasher);
    }

    @Bean
    public UserUseCase userUseCase(IUserRepository users, PasswordHasher hasher) {
        return new UserUseCase(users, hasher);
    }

    @Bean
    public ComplaintUseCase complaintUseCase(IComplaintRepository complaints, IStatusHistoryRepository histories,
                                             IReplyRepository replies, IUserRepository users) {
        return new ComplaintUseCase(complaints, histories, replies, users);
    }

    @Bean
    public AiAssistantUseCase aiAssistantUseCase(IAiService ai) {
        return new AiAssistantUseCase(ai);
    }

    @Bean
    public ComplaintPresenter complaintPresenter() {
        return new ComplaintPresenter();
    }

    /** Saat start: buat tabel, seed akun admin (ROOT_*), lalu contoh data bila masih kosong. */
    @Bean
    public ApplicationRunner startupRunner(SchemaInitializer schema, AuthUseCase auth, ComplaintUseCase complaints,
                                           @Value("${app.root-username}") String rootUser,
                                           @Value("${app.root-password}") String rootPass) {
        return args -> {
            schema.init();
            User admin = auth.seedAdmin(rootUser, rootPass);
            if (admin != null) {
                complaints.seedSamples(admin);
            }
        };
    }
}
