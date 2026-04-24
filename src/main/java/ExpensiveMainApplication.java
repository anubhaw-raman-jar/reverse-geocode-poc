import helpers.MainHelper;
import services.ReverseGeocodeService;
import services.impl.ExpensiveReverseGeocodeServiceImpl;

public class ExpensiveMainApplication {
    static void main(String[] args) {
        ReverseGeocodeService expensiveReverseGeocodeService;
        try {
            expensiveReverseGeocodeService = new ExpensiveReverseGeocodeServiceImpl();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        MainHelper.runTestCases(expensiveReverseGeocodeService);
    }
}
