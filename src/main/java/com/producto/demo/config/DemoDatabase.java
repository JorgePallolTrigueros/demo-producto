package com.producto.demo.config;

import org.springframework.context.annotation.*;
import org.springframework.jdbc.datasource.embedded.*;

@Configuration
@Profile("demo & !externo")
class DemoDatabase {
    @Bean(destroyMethod = "shutdown")
    EmbeddedDatabase dataSource() {
        return new EmbeddedDatabaseBuilder().generateUniqueName(true).setType(EmbeddedDatabaseType.H2).build();
    }
}
