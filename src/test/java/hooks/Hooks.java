package hooks;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import utils.MockServer;

public class Hooks {

    @Before
    public void startServer() {
        MockServer.startMockServer();
    }

    @After
    public void stopServer() {
        MockServer.stopMockServer();
    }
}
