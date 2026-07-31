package ec.edu.espe.agrosmart.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
    "spring.docker.compose.skip.in-tests=false",
    "spring.profiles.active=prod"
})
@org.springframework.test.context.ActiveProfiles("prod")
class PublicidadServiceIntegrationTest {

    @Autowired
    private PublicidadService publicidadService;

    @Test
    void testGenerarPublicidadConexiónOpenAI() {
        String producto = "Banano Cavendish Premium";
        String audiencia = "supermercados mayoristas";

        StepVerifier.create(publicidadService.generarPublicidad(producto, audiencia))
                .assertNext(slogan -> {
                    System.out.println("==================================================");
                    System.out.println("SLOGAN GENERADO POR LA IA: " + slogan);
                    System.out.println("==================================================");
                    assertThat(slogan).isNotBlank();
                    assertThat(slogan).doesNotContain("null");
                })
                .verifyComplete();
    }
}
