package test;

import org.json.simple.parser.ParseException;
import services.RoasterService;
import java.io.IOException;

public class RosterTest extends  TestConfig{
    public static void main(String[] args) throws IOException, ParseException, InterruptedException {
        RoasterService roasterService = new RoasterService();
       roasterService.createProject("Bengaluru");
    }
}
