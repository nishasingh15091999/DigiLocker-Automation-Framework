package Base;

import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import utils.MockServer;

public class BaseTest {

    @BeforeClass
    public void setup() {
        MockServer.startMockServer();
    }

    @AfterClass
    public void tearDown() {
        MockServer.stopMockServer();
    }
}
