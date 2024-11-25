package test;

import org.testng.annotations.Test;
import services.RoasterService;

public class RosterTest extends  TestConfig{
    @Test
    public void test() throws  InterruptedException {
        RoasterService roasterService = new RoasterService();
          roasterService.createProject("Bengaluru");
    }
}
