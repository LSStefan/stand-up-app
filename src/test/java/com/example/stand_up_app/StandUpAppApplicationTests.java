package com.example.stand_up_app;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(BazaDeTestConfig.class)
class StandUpAppApplicationTests {

	@Test
	void contextLoads() {
	}

}
