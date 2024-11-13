package test;

import org.json.simple.parser.ParseException;
import org.testng.annotations.Test;
import services.RoasterService;
import java.io.IOException;

public class RosterTest extends  TestConfig{
    @Test
    public void test() throws IOException, ParseException, InterruptedException {
        RoasterService roasterService = new RoasterService();
          roasterService.createProject("Bengaluru");
    }
}
