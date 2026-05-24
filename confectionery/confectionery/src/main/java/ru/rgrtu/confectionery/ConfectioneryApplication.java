package ru.rgrtu.confectionery;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.jdbc.DataSourceBuilder;

import javax.sql.DataSource;

@SpringBootApplication
public class ConfectioneryApplication {

	public static void main(String[] args) {
		SpringApplication.run(ConfectioneryApplication.class, args);
	}

	@Bean
	public DataSource getDataSource() {
		return DataSourceBuilder.create()
				.type(org.postgresql.ds.PGSimpleDataSource.class)
				.url("jdbc:postgresql://localhost:5432/confectionery")
				.username("postgres")
				.password("1111")
				.build();
	}

}
