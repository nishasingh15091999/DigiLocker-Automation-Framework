package utils;

import com.github.tomakehurst.wiremock.WireMockServer;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

public class MockServer {

    private static WireMockServer wireMockServer;

    public static void startMockServer() {
        wireMockServer = new WireMockServer(8080);
        wireMockServer.start();

        configureFor("localhost", 8080);

        stubFor(post(urlEqualTo("/digilocker/init"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withStatus(200)
                        .withBody("{\"status\":\"INITIATED\",\"dgl_link\":\"/mock/dgl\"}")));

        stubFor(post(urlEqualTo("/digilocker/verify"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withStatus(200)
                        .withBody("{\"status\":\"verified\"}")));
    }

    public static void stopMockServer() {
        if (wireMockServer != null) {
            wireMockServer.stop();
        }
    }
}
