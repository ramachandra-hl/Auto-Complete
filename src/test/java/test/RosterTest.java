package test;

import configurator.BaseClass;
import org.testng.annotations.Test;
import services.RoasterService;

public class RosterTest extends BaseClass {
    @Test
    public void test() throws  InterruptedException {
        RoasterService roasterService = new RoasterService();
          roasterService.createProject("Bengaluru");
    }
}
