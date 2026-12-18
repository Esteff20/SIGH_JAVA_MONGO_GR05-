package edu.ec.monster.LOGIN_JAVA_MONGO_GR05;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

@SpringBootApplication
public class LoginJavaMongoGr05Application extends SpringBootServletInitializer {

	// Punto de entrada cuando Payara despliega el WAR
	@Override
	protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
		return builder.sources(LoginJavaMongoGr05Application.class);
	}

	// Punto de entrada con Tomcat embebido: mvn spring-boot:run
	public static void main(String[] args) {
		SpringApplication.run(LoginJavaMongoGr05Application.class, args);
	}

}
