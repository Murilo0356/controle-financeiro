package com.ifpr.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"spring.config.import=optional:classpath:application-secrets.properties",
		"spring.datasource.url=jdbc:h2:mem:finsdesk_test;DB_CLOSE_DELAY=-1",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
		"spring.jpa.hibernate.ddl-auto=create-drop",
		"jwt.secret=teste-seguro-com-mais-de-32-caracteres-1234",
		"spring.mail.host=localhost"
})
class BackendApplicationTests {

	@Test
	void contextLoads() {
	}

}
