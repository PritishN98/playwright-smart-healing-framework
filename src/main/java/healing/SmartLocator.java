package healing;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.TimeoutError;
import java.util.ArrayList;
import java.util.List;

public class SmartLocator {
    private final Page page;
    private final String logicalName;
    private final String primarySelector;
    private final List<String> fallbackSelectors;
    private final List<String> healingEvents = new ArrayList<>();

    public SmartLocator(Page page, String logicalName, String primarySelector, List<String> fallbackSelectors) {
        this.page = page;
        this.logicalName = logicalName;
        this.primarySelector = primarySelector;
        this.fallbackSelectors = fallbackSelectors;
    }

    public Locator resolve(double primaryTimeoutMs) {
        Locator primary = page.locator(primarySelector).first();
        try {
            primary.waitFor(new Locator.WaitForOptions().setTimeout(primaryTimeoutMs));
            return primary;
        } catch (TimeoutError ignored) {
            for (String candidate : fallbackSelectors) {
                Locator fallback = page.locator(candidate).first();
                try {
                    fallback.waitFor(new Locator.WaitForOptions().setTimeout(1500));
                    healingEvents.add(logicalName + ": healed '" + primarySelector + "' -> '" + candidate + "'");
                    return fallback;
                } catch (TimeoutError ignoredCandidate) {
                    // Try next ranked fallback selector
                }
            }
        }
        throw new RuntimeException("Unable to resolve element '" + logicalName + "' with primary or fallback selectors.");
    }

    public List<String> getHealingEvents() {
        return List.copyOf(healingEvents);
    }
}
