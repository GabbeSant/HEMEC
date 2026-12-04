package com.example.mvphemec.config;

import javax.sql.DataSource;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("demo")
public class DadosDemonstracao implements ApplicationRunner {
    private final DataSource dataSource;

    public DadosDemonstracao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments argumentos) {
        // A unidade inicial não é editável pela API. Toda a carga participa da mesma transação.
        var jdbc = new JdbcTemplate(dataSource);
        if (jdbc.queryForObject("select count(*) from unidade", Long.class) == 0) {
            var carga = new ResourceDatabasePopulator(new ClassPathResource("dev/seed.sql"));
            carga.setSqlScriptEncoding("UTF-8");
            carga.execute(dataSource);
        }
    }
}
