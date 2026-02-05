package com.hooks;

import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.util.Properties;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.io.FileHandler;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

public class Hooks {

	// WebDriver reference (browser control)
	public WebDriver driver;

	// Properties object to read data from property file (browser, url etc.)
	public Properties prop;

	@Before
	public void setup() {

		// Get browser name from properties file
		String browserName = prop.getProperty("browser");

		// Launch browser based on browser name
		if (browserName.equalsIgnoreCase("chrome")) {
			driver = new ChromeDriver();

		} else if (browserName.equalsIgnoreCase("firefox")) {
			driver = new FirefoxDriver();

		} else if (browserName.equalsIgnoreCase("edge")) {
			driver = new EdgeDriver();
		}

		driver.get(prop.getProperty("url"));
		driver.manage().window().maximize();
		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(12));
	}

	@After
	public void tearDown(Scenario status) {

		// Check if scenario is failed
		if (status.isFailed()) {

			// Take screenshot on failure
			TakesScreenshot ts = (TakesScreenshot) driver;
			File src = ts.getScreenshotAs(OutputType.FILE);

			try {
				// Save screenshot in Screenshots folder with scenario name
				FileHandler.copy(src, new File(System.getProperty("user.dir") + "/Screenshots/"
						+ status.getName().replace(" ", "_") + ".png"));
			} catch (IOException e) {
				e.printStackTrace();
			}
		}

		// Close the browser after scenario execution
		driver.quit();
	}
}
