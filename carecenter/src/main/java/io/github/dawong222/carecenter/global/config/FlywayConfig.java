package io.github.dawong222.carecenter.global.config;

import org.flywaydb.core.Flyway;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.BeanDefinitionRegistryPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.jpa.AbstractEntityManagerFactoryBean;

import javax.sql.DataSource;
import java.util.Arrays;

@Configuration
public class FlywayConfig {

    // Spring Boot 4.x에서 Flyway autoconfiguration이 자동 실행되지 않는 문제를 우회하는 명시적 설정
    @Bean(initMethod = "migrate")
    public Flyway flyway(
            DataSource dataSource,
            @Value("${spring.flyway.baseline-on-migrate:false}") boolean baselineOnMigrate,
            @Value("${spring.flyway.baseline-version:1}") String baselineVersion) {
        return Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:db/migration")
                .baselineOnMigrate(baselineOnMigrate)
                .baselineVersion(baselineVersion)
                .load();
    }

    // EntityManagerFactory가 Flyway 마이그레이션 완료 후 초기화되도록 의존성 보장
    @Bean
    static BeanDefinitionRegistryPostProcessor entityManagerFactoryFlywayDependency() {
        return new BeanDefinitionRegistryPostProcessor() {
            @Override
            public void postProcessBeanDefinitionRegistry(BeanDefinitionRegistry registry) {}

            @Override
            public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) {
                String[] emfNames = beanFactory.getBeanNamesForType(
                        AbstractEntityManagerFactoryBean.class, true, false);
                for (String name : emfNames) {
                    // FactoryBean 타입 조회 시 "&name" 형태로 반환되므로 레지스트리 조회 전 & 제거
                    String registryName = name.startsWith("&") ? name.substring(1) : name;
                    BeanDefinition bd = ((BeanDefinitionRegistry) beanFactory).getBeanDefinition(registryName);
                    String[] existing = bd.getDependsOn();
                    if (existing == null) {
                        bd.setDependsOn("flyway");
                    } else {
                        String[] updated = Arrays.copyOf(existing, existing.length + 1);
                        updated[existing.length] = "flyway";
                        bd.setDependsOn(updated);
                    }
                }
            }
        };
    }
}
