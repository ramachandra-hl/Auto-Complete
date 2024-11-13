package test;

import configurator.UIBaseClass;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.Test;
import pageObject.IndexPage;
import services.UrlService;


public class InitializeSpaceCraft extends UIBaseClass {
    private static final Logger logger = LoggerFactory.getLogger(InitializeSpaceCraft.class);

    @Test
    public void intialize() throws InterruptedException {
        String url = new UrlService().getUrlSpaceCraft();
        webDriver.get(url);

        IndexPage indexPage = new IndexPage();
        Thread.sleep(10000);
        indexPage.skipButtonClick();
    }


}


