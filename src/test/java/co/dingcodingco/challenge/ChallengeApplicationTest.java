package co.dingcodingco.challenge;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@Import(ChallengeApplicationTest.ProxyCapabilityConfiguration.class)
class ChallengeApplicationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ProxyProbe proxyProbe;

    @Autowired
    private ProbeEvents probeEvents;

    @Test
    void healthEndpointRunsThroughTheRealWebContext() throws Exception {
        mockMvc.perform(get("/health"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("ok"));
    }

    @Test
    void h2AndJdbcTemplateAreReadyForTransactionExperiments() {
        Integer value = jdbcTemplate.queryForObject("select 1", Integer.class);
        Integer userTable = jdbcTemplate.queryForObject(
            "select count(*) from information_schema.tables where table_name = 'CHALLENGE_USER'",
            Integer.class
        );
        Integer todoTable = jdbcTemplate.queryForObject(
            "select count(*) from information_schema.tables where table_name = 'TODO'",
            Integer.class
        );

        assertThat(value).isEqualTo(1);
        assertThat(userTable).isEqualTo(1);
        assertThat(todoTable).isEqualTo(1);
    }

    @Test
    void testOnlyAspectCreatesAnObservableSpringProxy() {
        probeEvents.clear();

        assertThat(AopUtils.isAopProxy(proxyProbe)).isTrue();
        assertThat(AopUtils.getTargetClass(proxyProbe)).isEqualTo(ProxyProbe.class);
        assertThat(proxyProbe.call()).isEqualTo("ok");
        assertThat(probeEvents.snapshot()).containsExactly("advice-before", "target", "advice-after");
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class ProxyCapabilityConfiguration {
        @Bean
        ProbeEvents probeEvents() {
            return new ProbeEvents();
        }

        @Bean
        ProxyProbe proxyProbe(ProbeEvents events) {
            return new ProxyProbe(events);
        }

        @Bean
        ProbeAspect probeAspect(ProbeEvents events) {
            return new ProbeAspect(events);
        }
    }

    static class ProxyProbe {
        private final ProbeEvents events;

        ProxyProbe(ProbeEvents events) {
            this.events = events;
        }

        public String call() {
            events.add("target");
            return "ok";
        }
    }

    static class ProbeEvents {
        private final List<String> events = new ArrayList<>();

        void add(String event) {
            events.add(event);
        }

        void clear() {
            events.clear();
        }

        List<String> snapshot() {
            return List.copyOf(events);
        }
    }

    @Aspect
    static class ProbeAspect {
        private final ProbeEvents events;

        ProbeAspect(ProbeEvents events) {
            this.events = events;
        }

        @Around("bean(proxyProbe)")
        Object recordCall(ProceedingJoinPoint joinPoint) throws Throwable {
            events.add("advice-before");
            try {
                return joinPoint.proceed();
            } finally {
                events.add("advice-after");
            }
        }
    }
}
