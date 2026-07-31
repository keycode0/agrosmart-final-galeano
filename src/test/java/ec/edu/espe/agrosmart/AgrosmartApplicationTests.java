package ec.edu.espe.agrosmart;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
    "spring.docker.compose.skip.in-tests=false",
    "spring.profiles.active=prod"
})
@org.springframework.test.context.ActiveProfiles("prod")
class AgrosmartApplicationTests {

	@Test
	void contextLoads() {
	}

}
