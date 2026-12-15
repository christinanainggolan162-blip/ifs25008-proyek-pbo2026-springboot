package org.delcom.u11s25008springbootcampuscomplaint.config;

import jakarta.servlet.Filter;
import org.delcom.u11s25008springbootcampuscomplaint.adapter.ai.InMemoryAiService;
import org.delcom.u11s25008springbootcampuscomplaint.adapter.ai.OpenAiAiService;
import org.delcom.u11s25008springbootcampuscomplaint.adapter.repository.SchemaInitializer;
import org.delcom.u11s25008springbootcampuscomplaint.adapter.storage.FileStorage;
import org.delcom.u11s25008springbootcampuscomplaint.domain.PasswordHasher;
import org.delcom.u11s25008springbootcampuscomplaint.domain.ai.IAiService;
import org.delcom.u11s25008springbootcampuscomplaint.domain.repository.IComplaintRepository;
import org.delcom.u11s25008springbootcampuscomplaint.domain.repository.IReplyRepository;
import org.delcom.u11s25008springbootcampuscomplaint.domain.repository.IStatusHistoryRepository;
import org.delcom.u11s25008springbootcampuscomplaint.domain.repository.IUserRepository;
import org.delcom.u11s25008springbootcampuscomplaint.framework.web.UploadFilter;
import org.delcom.u11s25008springbootcampuscomplaint.usecase.AiAssistantUseCase;
import org.delcom.u11s25008springbootcampuscomplaint.usecase.AuthUseCase;
import org.delcom.u11s25008springbootcampuscomplaint.usecase.ComplaintUseCase;
import org.delcom.u11s25008springbootcampuscomplaint.usecase.UserUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AppConfigTest {

    private final AppConfig config = new AppConfig();

    private JdbcTemplate jdbc() {
        return new JdbcTemplate(new DriverManagerDataSource(
                "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1", "sa", ""));
    }

    @Test
    void semuaBeanTerakit() throws Exception {
        JdbcTemplate jdbc = jdbc();
        PasswordHasher hasher = config.passwordHasher();
        assertTrue(hasher.matches("x", hasher.hash("x")));
        SchemaInitializer schema = config.schemaInitializer(jdbc);
        IUserRepository users = config.userRepository(jdbc);
        IComplaintRepository complaints = config.complaintRepository(jdbc);
        IStatusHistoryRepository histories = config.statusHistoryRepository(jdbc);
        IReplyRepository replies = config.replyRepository(jdbc);
        FileStorage storage = config.fileStorage("target/test-uploads");
        Filter filter = config.uploadFilter(storage);
        assertInstanceOf(UploadFilter.class, filter);
        assertNotNull(config.complaintPresenter());

        AuthUseCase auth = config.authUseCase(users, hasher);
        UserUseCase userUseCase = config.userUseCase(users, hasher);
        ComplaintUseCase complaintUseCase = config.complaintUseCase(complaints, histories, replies, users);
        AiAssistantUseCase ai = config.aiAssistantUseCase(new InMemoryAiService());
        assertNotNull(userUseCase);
        assertNotNull(ai);

        config.startupRunner(schema, auth, complaintUseCase, "admin", "Rahasia123").run(null);
        assertEquals(5, complaints.findAll().size());
        assertTrue(users.findByUsername("admin").orElseThrow().isAdmin());
        config.startupRunner(schema, auth, complaintUseCase, "admin", "Rahasia123").run(null);
        assertEquals(5, complaints.findAll().size());
        assertEquals(1, users.findAll().size());
    }

    @Test
    void runnerTanpaAkunRootTidakMengisiContoh() throws Exception {
        JdbcTemplate jdbc = jdbc();
        IUserRepository users = config.userRepository(jdbc);
        PasswordHasher hasher = config.passwordHasher();
        ComplaintUseCase cu = config.complaintUseCase(config.complaintRepository(jdbc),
                config.statusHistoryRepository(jdbc), config.replyRepository(jdbc), users);
        config.startupRunner(config.schemaInitializer(jdbc), config.authUseCase(users, hasher), cu, "", "").run(null);
        assertTrue(users.findAll().isEmpty());
    }

    @Test
    void pemilihanLayananAi() throws Exception {
        IAiService demo = config.aiService("http://x", "", "m");
        assertInstanceOf(InMemoryAiService.class, demo);
        IAiService nyata = config.aiService("http://x", "kunci", "m");
        assertInstanceOf(OpenAiAiService.class, nyata);
    }
}
