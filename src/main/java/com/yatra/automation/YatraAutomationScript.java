package com.yatra.automation;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class YatraAutomationScript {

	public static void main(String[] args) throws InterruptedException {

		ChromeOptions option = new ChromeOptions();
		option.addArguments("--start-maximized");
		option.addArguments("--disable-notifications");
		WebDriver driver = new ChromeDriver(option);
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
		driver.get("https://www.yatra.com/");

		// Handle popup
		By crossButton = By.xpath("//img[@alt='cross' and @loading=\"lazy\"]");
		WebElement cb = wait.until(ExpectedConditions.visibilityOfElementLocated(crossButton));
		cb.click();

		clickOnDepartureDate(wait);

		WebElement currentMonthsList = selectMonthFromCalender(wait, 0);
		WebElement nextMonthsList = selectMonthFromCalender(wait, 1);
		Thread.sleep(2000);
		String LowestPriceForCurrentMonth = getLowestPrice(currentMonthsList);
		String LowestPriceForNextMonth = getLowestPrice(nextMonthsList);

		compareTwoMonthPrice(LowestPriceForCurrentMonth, LowestPriceForNextMonth);

	}

	private static void clickOnDepartureDate(WebDriverWait wait) {
		By departureLocator = By.xpath("//div[@aria-label=\"Departure Date inputbox\" and @role=\"button\"]");
		WebElement departureElement = wait.until(ExpectedConditions.elementToBeClickable(departureLocator));
		departureElement.click();
	}

	private static void compareTwoMonthPrice(String currentMonthPrice, String nextMonthPrice) {

		int currentMonthRsIndex = currentMonthPrice.indexOf("Rs");
		int nextMonthRsIndex = nextMonthPrice.indexOf("Rs");

		String currentPrice = currentMonthPrice.substring(currentMonthRsIndex + 2);
		String nextPrice = nextMonthPrice.substring(nextMonthRsIndex + 2);

		int current = Integer.parseInt(currentPrice);
		int next = Integer.parseInt(nextPrice);

		if (current < next) {
			System.out.println("The Lowest price for the month is Rs." + current + "-/");
		} else if (current == next) {
			System.out.println("Price is same for both the months! choose whatever you prefer!");
		} else {
			System.out.println("The Lowest price for the month is Rs." + next + "-/");
		}
	}

	private static String getLowestPrice(WebElement monthWebElement) {
		By priceLocator = By.xpath(".//span[contains(@class,\"custom-day-content\")]");
		int lowestPrice = Integer.MAX_VALUE;
		WebElement priceElement = null;
		List<WebElement> currentPriceList = monthWebElement.findElements(priceLocator);
		for (WebElement price : currentPriceList) {
			// System.out.println(price.getText());
			String priceString = price.getText();
			if (priceString.length() > 1) {
				priceString = priceString.replace("₹", "").replace(",", "");
				int priceInt = Integer.parseInt(priceString);
				if (priceInt < lowestPrice) {
					lowestPrice = priceInt;
					priceElement = price;
				}
			}
		}
		WebElement dateElement = priceElement.findElement(By.xpath(".//../.."));// navigate to grand parent of price
																				// element
		String result = dateElement.getAttribute("aria-label") + "--- Price is Rs" + lowestPrice;
		return result;
	}

	private static WebElement selectMonthFromCalender(WebDriverWait wait, int index) {
		By calenderMonthsLocator = By.xpath("//div[@class='react-datepicker__month-container']");
		List<WebElement> calenderMonthsList = wait
				.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(calenderMonthsLocator));
		System.out.println(calenderMonthsList.size());
		WebElement monthCalenderElement = calenderMonthsList.get(index);
		return monthCalenderElement;
	}
}
