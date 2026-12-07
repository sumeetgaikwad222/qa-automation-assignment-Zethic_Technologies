package com.qa.listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.qa.base.BaseClass;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.testng.IConfigurationListener;
import org.testng.IExecutionListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class TestListener implements IExecutionListener, ITestListener, IConfigurationListener {
    private static final Logger LOG = LogManager.getLogger(TestListener.class);
    private final ExtentReports report = new ExtentReports();
    private final Path reportDir = Path.of("target", "extent");

    @Override
    public void onExecutionStart() {
        report.attachReporter(new ExtentSparkReporter(reportDir.resolve("index.html").toString()));
    }

    @Override
    public void onExecutionFinish() {
        report.flush();
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        entry(result).pass("Passed");
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        entry(result).skip("Skipped. See Surefire for configuration and execution details.");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        recordFailure(result);
    }

    @Override
    public void onConfigurationFailure(ITestResult result) {
        recordFailure(result);
    }

    private ExtentTest entry(ITestResult result) {
        String name = result.getTestClass().getRealClass().getSimpleName() + "." + result.getName();
        Object[] parameters = result.getParameters();
        if (parameters.length > 0 && parameters[0] instanceof String scenario) {
            name += " [" + scenario + "]";
        }
        LOG.info("{} status={}", name, result.getStatus());
        return report.createTest(name);
    }

    private void recordFailure(ITestResult result) {
        ExtentTest test = entry(result);
        // Avoid logging parameters, response bodies or request headers from arbitrary exceptions.
        test.fail(result.getThrowable().getClass().getSimpleName() + ". See Surefire for details.");
        if (result.getInstance() instanceof BaseClass) {
            try {
                TakesScreenshot browser = (TakesScreenshot) BaseClass.getDriver();
                Path file = reportDir.resolve("screenshots")
                        .resolve(result.getName() + "-" + UUID.randomUUID() + ".png");
                Files.createDirectories(file.getParent());
                Files.write(file, browser.getScreenshotAs(OutputType.BYTES));
                test.addScreenCaptureFromPath(reportDir.relativize(file).toString().replace('\\', '/'));
            } catch (IOException | RuntimeException exception) {
                LOG.warn("Screenshot capture failed for {}", result.getName());
            }
        }
    }
}
